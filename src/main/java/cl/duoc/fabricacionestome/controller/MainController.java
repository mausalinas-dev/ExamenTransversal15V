package cl.duoc.fabricacionestome.controller;

import cl.duoc.fabricacionestome.App;
import javafx.fxml.FXML;

import java.io.IOException;

public class MainController {

    @FXML
    private void abrirProduccion() throws IOException {
        App.cambiarVista("produccion-view.fxml");
    }

    @FXML
    private void abrirVenta() throws IOException {
        App.cambiarVista("venta-view.fxml");
    }

    @FXML
    private void abrirInsumos() throws IOException {
        App.cambiarVista("mp-insumos-view.fxml");
    }

    @FXML
    private void abrirStock() throws IOException {
        App.cambiarVista("stock-view.fxml");
    }
}
