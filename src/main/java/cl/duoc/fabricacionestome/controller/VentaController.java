package cl.duoc.fabricacionestome.controller;

import cl.duoc.fabricacionestome.App;
import cl.duoc.fabricacionestome.dao.PersistenciaException;
import cl.duoc.fabricacionestome.dao.ProduccionDAO;
import cl.duoc.fabricacionestome.dao.ProduccionDAOMySQL;
import cl.duoc.fabricacionestome.dao.ProductoDAO;
import cl.duoc.fabricacionestome.dao.ProductoDAOMySQL;
import cl.duoc.fabricacionestome.dao.VentaDAO;
import cl.duoc.fabricacionestome.dao.VentaDAOMySQL;
import cl.duoc.fabricacionestome.model.Cliente;
import cl.duoc.fabricacionestome.model.Producto;
import cl.duoc.fabricacionestome.model.StockProducto;
import cl.duoc.fabricacionestome.model.Venta;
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

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class VentaController {
    private final VentaDAO dao = new VentaDAOMySQL();
    private final ProductoDAO productoDao = new ProductoDAOMySQL();
    private final ProduccionDAO produccionDao = new ProduccionDAOMySQL();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<Producto> cmbTipoProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtRutCliente;
    @FXML private DatePicker dtpFechaVenta;
    @FXML private ComboBox<String> cmbMedioPago;
    @FXML private CheckBox chkFactura;
    @FXML private Label lblDisponible;
    @FXML private Button btnRegistrarVenta;

    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, String> colFecha;
    @FXML private TableColumn<Venta, String> colProducto;
    @FXML private TableColumn<Venta, Integer> colCantidad;
    @FXML private TableColumn<Venta, String> colCliente;
    @FXML private TableColumn<Venta, String> colValorUnidad;
    @FXML private TableColumn<Venta, String> colValorTotal;
    @FXML private TableColumn<Venta, String> colMedioPago;
    @FXML private TableColumn<Venta, String> colDocumento;

    @FXML private Label lblMensaje;

    private Venta enEdicion;

    @FXML
    private void initialize() {
        try {
            cmbTipoProducto.setItems(FXCollections.observableArrayList(productoDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        cmbMedioPago.getItems().addAll("Efectivo", "Débito", "Crédito", "Transferencia");

        cmbTipoProducto.valueProperty().addListener((obs, anterior, nuevo) -> mostrarDisponible(nuevo));

        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colValorUnidad.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().getValorUnitario())));
        colValorTotal.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularTotal())));
        colMedioPago.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedioPago()));
        colDocumento.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isFactura() ? "Factura" : "Boleta"));
        tblVentas.setPlaceholder(new Label("No hay ventas registradas."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipoProducto.setValue(null);
        txtCantidad.clear();
        txtNombreCliente.clear();
        txtRutCliente.clear();
        dtpFechaVenta.setValue(null);
        cmbMedioPago.setValue(null);
        chkFactura.setSelected(false);
        lblDisponible.setText("Disponible: -");
        btnRegistrarVenta.setText("Registrar");
        tblVentas.getSelectionModel().clearSelection();
    }

    @FXML
    private void registrarVenta() {
        Venta venta;
        try {
            venta = crearDesdeFormulario();
            validarStock(venta);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(venta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Venta registrada correctamente. Total: " + formatearPrecio(venta.calcularTotal()));
            } else {
                venta.setId(enEdicion.getId());
                dao.actualizar(venta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Venta actualizada correctamente. Total: " + formatearPrecio(venta.calcularTotal()));
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void editarVenta() {
        Venta seleccionada = tblVentas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una venta de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        seleccionarProducto(seleccionada.getProducto().getId());
        txtCantidad.setText(String.valueOf(seleccionada.getCantidad()));
        txtNombreCliente.setText(seleccionada.getCliente().getNombre());
        txtRutCliente.setText(seleccionada.getCliente().getRut());
        dtpFechaVenta.setValue(seleccionada.getFecha());
        cmbMedioPago.setValue(seleccionada.getMedioPago());
        chkFactura.setSelected(seleccionada.isFactura());
        btnRegistrarVenta.setText("Guardar cambios");
        mostrarInfo("Editando venta. Modifica los datos y presiona Guardar cambios (o Limpiar para cancelar).");
    }

    @FXML
    private void eliminarVenta() {
        Venta seleccionada = tblVentas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una venta de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            limpiarFormulario();
            cargarTabla();
            mostrarExito("Venta eliminada correctamente.");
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
            tblVentas.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tblVentas.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Venta crearDesdeFormulario() {
        Producto producto = cmbTipoProducto.getValue();
        if (producto == null) {
            throw new IllegalArgumentException("Selecciona el producto.");
        }
        int cantidad = leerEntero(txtCantidad.getText(), "Cantidad: debe ser un número entero.");
        Cliente cliente = new Cliente(txtRutCliente.getText(), txtNombreCliente.getText());

        if (enEdicion != null && enEdicion.getProducto().getId() == producto.getId()) {
            return new Venta(producto, cliente, dtpFechaVenta.getValue(), cantidad,
                    enEdicion.getValorUnitario(), cmbMedioPago.getValue(), chkFactura.isSelected());
        }
        return new Venta(producto, cliente, dtpFechaVenta.getValue(), cantidad,
                cmbMedioPago.getValue(), chkFactura.isSelected());
    }

    private void validarStock(Venta venta) throws PersistenciaException {
        int disponible = calcularDisponible(venta.getProducto());

        if (enEdicion != null && enEdicion.getProducto().getId() == venta.getProducto().getId()) {
            disponible += enEdicion.getCantidad();
        }
        if (venta.getCantidad() > disponible) {
            throw new IllegalArgumentException("Stock insuficiente de " + venta.getProducto().getNombre()
                    + ": hay " + disponible + " unidades disponibles.");
        }
    }

    private int calcularDisponible(Producto producto) throws PersistenciaException {
        List<StockProducto> stock = StockProducto.calcular(
                productoDao.obtenerTodos(), produccionDao.obtenerTodos(), dao.obtenerTodos());
        return StockProducto.disponiblePara(producto, stock);
    }

    private void mostrarDisponible(Producto producto) {
        if (producto == null) {
            lblDisponible.setText("Disponible: -");
            return;
        }
        try {
            lblDisponible.setText("Disponible: " + calcularDisponible(producto) + " unidades · Precio: "
                    + formatearPrecio(producto.getPrecioUnitario()));
        } catch (PersistenciaException e) {
            lblDisponible.setText("Disponible: -");
        }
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

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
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
