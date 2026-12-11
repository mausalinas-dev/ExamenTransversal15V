package cl.duoc.fabricacionestome.controller;

import cl.duoc.fabricacionestome.App;
import cl.duoc.fabricacionestome.dao.InsumoDAO;
import cl.duoc.fabricacionestome.dao.InsumoDAOMySQL;
import cl.duoc.fabricacionestome.dao.PersistenciaException;
import cl.duoc.fabricacionestome.model.Bobina;
import cl.duoc.fabricacionestome.model.Bolsa;
import cl.duoc.fabricacionestome.model.Insumo;
import cl.duoc.fabricacionestome.model.Tubete;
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

public class InsumosController {
    private static final String BOBINA = Bobina.TIPO;
    private static final String BOLSA = Bolsa.TIPO;
    private static final String TUBETE = Tubete.TIPO;

    private final InsumoDAO dao = new InsumoDAOMySQL();

    @FXML
    private ComboBox<String> cmbTipoProducto;
    @FXML
    private DatePicker dtpFechaIngreso;

    @FXML
    private AnchorPane pnlBobinas;
    @FXML
    private ComboBox<String> cmbTipoPapel;
    @FXML
    private TextField txtCantidadBobinas;
    @FXML
    private TextField txtKilos;

    @FXML
    private AnchorPane pnlBolsas;
    @FXML
    private ComboBox<String> cmbTipoBolsa;
    @FXML
    private TextField txtCantidadBolsas;
    @FXML
    private CheckBox chkSinLogo;

    @FXML
    private AnchorPane pnlTubetes;
    @FXML
    private ComboBox<String> cmbTipoTubete;
    @FXML
    private TextField txtCantidadTubete;

    @FXML
    private Button btnRegistrarInsumo;

    @FXML
    private TableView<Insumo> tblInsumos;
    @FXML
    private TableColumn<Insumo, String> colFecha;
    @FXML
    private TableColumn<Insumo, String> colProducto;
    @FXML
    private TableColumn<Insumo, String> colTipo;
    @FXML
    private TableColumn<Insumo, String> colCantidad;

    @FXML
    private Label lblMensaje;

    private Insumo enEdicion;

    @FXML
    private void initialize() {
        cmbTipoProducto.getItems().addAll(BOBINA, BOLSA, TUBETE);
        cmbTipoPapel.getItems().addAll("Tissue hoja simple", "Tissue hoja doble", "Papel toalla");
        cmbTipoBolsa.getItems().addAll("Polietileno chica", "Polietileno grande", "Papel kraft");
        cmbTipoTubete.getItems().addAll("Tubete papel higiénico", "Tubete toalla", "Tubete jumbo");
        desactivarSecciones();

        cmbTipoProducto.valueProperty().addListener((obs, anterior, nuevo) -> {
            limpiarSecciones();
            activarSeccion(nuevo);
        }
        );

        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaIngreso().toString()));
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().describirCantidad()));
        tblInsumos.setPlaceholder(new Label("No hay insumos registrados."));

        cargarTabla();
    }

    private void activarSeccion(String producto) {
        pnlBobinas.setDisable(!BOBINA.equals(producto));
        pnlBolsas.setDisable(!BOLSA.equals(producto));
        pnlTubetes.setDisable(!TUBETE.equals(producto));
    }

    private void desactivarSecciones() {
        pnlBobinas.setDisable(true);
        pnlBolsas.setDisable(true);
        pnlTubetes.setDisable(true);
    }

    private void limpiarSecciones() {
        cmbTipoPapel.setValue(null);
        txtCantidadBobinas.clear();
        txtKilos.clear();

        cmbTipoBolsa.setValue(null);
        txtCantidadBolsas.clear();
        chkSinLogo.setSelected(false);

        cmbTipoTubete.setValue(null);
        txtCantidadTubete.clear();
    }

    @FXML
    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipoProducto.setDisable(false);
        cmbTipoProducto.setValue(null);
        dtpFechaIngreso.setValue(null);
        limpiarSecciones();
        desactivarSecciones();
        btnRegistrarInsumo.setText("Registrar");
        tblInsumos.getSelectionModel().clearSelection();
    }

    @FXML
    private void registrarInsumo() {
        Insumo insumo;
        try {
            insumo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(insumo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Insumo (" + insumo.getTipo() + ") registrado correctamente.");
            } else {
                insumo.setId(enEdicion.getId());
                dao.actualizar(insumo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Insumo (" + insumo.getTipo() + ") actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void editarInsumo() {
        Insumo seleccionado = tblInsumos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un insumo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;

        cmbTipoProducto.setValue(seleccionado.getTipo());
        cmbTipoProducto.setDisable(true);
        dtpFechaIngreso.setValue(seleccionado.getFechaIngreso());

        if (seleccionado instanceof Bobina bobina) {
            cmbTipoPapel.setValue(bobina.getDescripcion());
            txtCantidadBobinas.setText(String.valueOf(bobina.getCantidad()));
            txtKilos.setText(String.valueOf(bobina.getKilos()));
        } else if (seleccionado instanceof Bolsa bolsa) {
            cmbTipoBolsa.setValue(bolsa.getDescripcion());
            txtCantidadBolsas.setText(String.valueOf(bolsa.getCantidad()));
            chkSinLogo.setSelected(bolsa.isSinLogo());
        } else if (seleccionado instanceof Tubete tubete) {
            cmbTipoTubete.setValue(tubete.getDescripcion());
            txtCantidadTubete.setText(String.valueOf(tubete.getCantidad()));
        }
        btnRegistrarInsumo.setText("Guardar cambios");
        mostrarInfo("Editando insumo (" + seleccionado.getTipo() + ")"
                + ". Modifica los datos y presiona Guardar cambios (o Limpiar para cancelar).");
    }

    @FXML
    private void eliminarInsumo() {
        Insumo seleccionado = tblInsumos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un insumo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            limpiarFormulario();
            cargarTabla();
            mostrarExito("Insumo (" + seleccionado.getTipo() + ") eliminado correctamente.");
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
            tblInsumos.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tblInsumos.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Insumo crearDesdeFormulario() {
        String tipo = cmbTipoProducto.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el producto (Bobina, Bolsa o Tubete).");
        }
        if (BOBINA.equals(tipo)) {
            int cantidad = leerEntero(txtCantidadBobinas.getText(), "Cantidad: debe ser un número entero.");
            double kilos = leerDecimal(txtKilos.getText(), "Kilos: debe ser un número.");
            return new Bobina(dtpFechaIngreso.getValue(), cmbTipoPapel.getValue(), cantidad, kilos);
        }
        if (BOLSA.equals(tipo)) {
            int cantidad = leerEntero(txtCantidadBolsas.getText(), "Cantidad: debe ser un número entero.");
            return new Bolsa(dtpFechaIngreso.getValue(), cmbTipoBolsa.getValue(), cantidad, chkSinLogo.isSelected());
        }
        int cantidad = leerEntero(txtCantidadTubete.getText(), "Cantidad: debe ser un número entero.");
        return new Tubete(dtpFechaIngreso.getValue(), cmbTipoTubete.getValue(), cantidad);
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
