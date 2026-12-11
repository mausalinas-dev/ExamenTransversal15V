package cl.duoc.fabricacionestome.controller;

import cl.duoc.fabricacionestome.App;
import cl.duoc.fabricacionestome.dao.PersistenciaException;
import cl.duoc.fabricacionestome.dao.ProduccionDAO;
import cl.duoc.fabricacionestome.dao.ProduccionDAOMySQL;
import cl.duoc.fabricacionestome.dao.ProductoDAO;
import cl.duoc.fabricacionestome.dao.ProductoDAOMySQL;
import cl.duoc.fabricacionestome.model.Produccion;
import cl.duoc.fabricacionestome.model.Producto;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class ProduccionController {
    private final ProduccionDAO dao = new ProduccionDAOMySQL();
    private final ProductoDAO productoDao = new ProductoDAOMySQL();

    @FXML private ComboBox<Producto> cmbTipoProducto;
    @FXML private TextField txtCantidad;
    @FXML private DatePicker dtpFechaProduccion;
    @FXML private CheckBox chkMerma;
    @FXML private AnchorPane pnlMerma;
    @FXML private TextField txtKilos;
    @FXML private Button btnRegistrar;

    @FXML private TableView<Produccion> tblProduccion;
    @FXML private TableColumn<Produccion, String> colFecha;
    @FXML private TableColumn<Produccion, String> colProducto;
    @FXML private TableColumn<Produccion, Integer> colCantidad;
    @FXML private TableColumn<Produccion, Double> colKgPorProducto;
    @FXML private TableColumn<Produccion, Double> colMerma;
    @FXML private TableColumn<Produccion, String> colKgUtilizados;

    @FXML private Label lblMensaje;

    private Produccion enEdicion;

    @FXML
    private void initialize() {
        try {
            cmbTipoProducto.setItems(FXCollections.observableArrayList(productoDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        chkMerma.selectedProperty().addListener((obs, anterior, marcado) -> {
            pnlMerma.setDisable(!marcado);
            if (!marcado) {
                txtKilos.clear();
            }
        });

        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colKgPorProducto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getKgPorProducto()));
        colMerma.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getKilosMerma()));
        colKgUtilizados.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("%.2f", c.getValue().calcularKilosUtilizados())));
        tblProduccion.setPlaceholder(new Label("No hay producción registrada."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipoProducto.setValue(null);
        txtCantidad.clear();
        dtpFechaProduccion.setValue(null);
        chkMerma.setSelected(false);
        txtKilos.clear();
        pnlMerma.setDisable(true);
        btnRegistrar.setText("Registrar");
        tblProduccion.getSelectionModel().clearSelection();
    }

    @FXML
    private void registrarProduccion() {
        Produccion produccion;
        try {
            produccion = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(produccion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Producción de " + produccion.getProducto().getNombre() + " registrada correctamente.");
            } else {
                produccion.setId(enEdicion.getId());
                dao.actualizar(produccion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Producción de " + produccion.getProducto().getNombre() + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void editarProduccion() {
        Produccion seleccionada = tblProduccion.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un registro de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        seleccionarProducto(seleccionada.getProducto().getId());
        txtCantidad.setText(String.valueOf(seleccionada.getCantidad()));
        dtpFechaProduccion.setValue(seleccionada.getFecha());
        chkMerma.setSelected(seleccionada.tieneMerma());
        if (seleccionada.tieneMerma()) {
            txtKilos.setText(String.valueOf(seleccionada.getKilosMerma()));
        }
        btnRegistrar.setText("Guardar cambios");
        mostrarInfo("Editando producción. Modifica los datos y presiona Guardar cambios (o Limpiar para cancelar).");
    }

    @FXML
    private void eliminarProduccion() {
        Produccion seleccionada = tblProduccion.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un registro de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            limpiarFormulario();
            cargarTabla();
            mostrarExito("Registro de producción eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void volverMenu() throws IOException {
        App.cambiarVista("main-view.fxml");
    }

    private void cargarTabla() {
        try {
            tblProduccion.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tblProduccion.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Produccion crearDesdeFormulario() {
        Producto producto = cmbTipoProducto.getValue();
        int cantidad = leerEntero(txtCantidad.getText(), "Cantidad: debe ser un número entero.");
        if (chkMerma.isSelected()) {
            double kilos = leerDecimal(txtKilos.getText(), "Kilos de merma: debe ser un número.");
            if (kilos <= 0) {
                throw new IllegalArgumentException("Si hubo merma, los kilos deben ser mayores que cero.");
            }
            return new Produccion(producto, dtpFechaProduccion.getValue(), cantidad, kilos);
        }
        return new Produccion(producto, dtpFechaProduccion.getValue(), cantidad);
    }

    private void seleccionarProducto(int idProducto) {
        for (Producto p : cmbTipoProducto.getItems()) {
            if (p.getId() == idProducto) {
                cmbTipoProducto.setValue(p);
            }
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
