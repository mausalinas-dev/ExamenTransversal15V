package cl.duoc.fabricacionestome.controller;

import cl.duoc.fabricacionestome.App;
import cl.duoc.fabricacionestome.dao.PersistenciaException;
import cl.duoc.fabricacionestome.dao.ProduccionDAO;
import cl.duoc.fabricacionestome.dao.ProduccionDAOMySQL;
import cl.duoc.fabricacionestome.dao.ProductoDAO;
import cl.duoc.fabricacionestome.dao.ProductoDAOMySQL;
import cl.duoc.fabricacionestome.dao.VentaDAO;
import cl.duoc.fabricacionestome.dao.VentaDAOMySQL;
import cl.duoc.fabricacionestome.model.StockProducto;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.util.List;

public class StockController {
    private final ProductoDAO productoDao = new ProductoDAOMySQL();
    private final ProduccionDAO produccionDao = new ProduccionDAOMySQL();
    private final VentaDAO ventaDao = new VentaDAOMySQL();

    @FXML private TableView<StockProducto> tblStock;
    @FXML private TableColumn<StockProducto, String> colProducto;
    @FXML private TableColumn<StockProducto, Integer> colProducido;
    @FXML private TableColumn<StockProducto, Integer> colVendido;
    @FXML private TableColumn<StockProducto, Integer> colDisponible;
    @FXML private TableColumn<StockProducto, String> colKilos;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colProducido.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getProducido()));
        colVendido.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVendido()));
        colDisponible.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDisponible()));
        colKilos.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getKilosEnBodega())));
        tblStock.setPlaceholder(new Label("No hay productos para mostrar."));

        actualizarStock();
    }

    @FXML
    private void actualizarStock() {
        try {
            List<StockProducto> stock = StockProducto.calcular(
                    productoDao.obtenerTodos(), produccionDao.obtenerTodos(), ventaDao.obtenerTodos());
            tblStock.setItems(FXCollections.observableArrayList(stock));

            int sinStock = 0;
            for (StockProducto fila : stock) {
                if (fila.getDisponible() <= 0) {
                    sinStock++;
                }
            }
            if (sinStock > 0) {
                mostrarMensaje(sinStock + " producto(s) sin stock disponible.", "#fbeeee", "#e0a3a3", "#8a1f1f");
            } else {
                mostrarMensaje("Todos los productos tienen stock disponible.", "#eef5ec", "#a9cfa1", "#1e4620");
            }
        } catch (PersistenciaException e) {
            tblStock.getItems().clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage(), "#fbeeee", "#e0a3a3", "#8a1f1f");
        }
    }

    @FXML
    private void volverMenu() throws IOException {
        App.cambiarVista("main-view.fxml");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
