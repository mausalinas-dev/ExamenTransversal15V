package cl.duoc.fabricacionestome.model;

import java.util.ArrayList;
import java.util.List;

public class StockProducto {
    private Producto producto;
    private int producido;
    private int vendido;

    public StockProducto(Producto producto) {
        this.producto = producto;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getProducido() {
        return producido;
    }

    public int getVendido() {
        return vendido;
    }

    public int getDisponible() {
        return producido - vendido;
    }

    public double getKilosEnBodega() {
        return getDisponible() * producto.getKgPorUnidad();
    }

    public static List<StockProducto> calcular(List<Producto> productos, List<Produccion> producciones, List<Venta> ventas) {
        List<StockProducto> stock = new ArrayList<>();
        for (Producto producto : productos) {
            StockProducto fila = new StockProducto(producto);
            for (Produccion p : producciones) {
                if (p.getProducto().getId() == producto.getId()) {
                    fila.producido += p.getCantidad();
                }
            }
            for (Venta v : ventas) {
                if (v.getProducto().getId() == producto.getId()) {
                    fila.vendido += v.getCantidad();
                }
            }
            stock.add(fila);
        }
        return stock;
    }

    public static int disponiblePara(Producto producto, List<StockProducto> stock) {
        for (StockProducto fila : stock) {
            if (fila.getProducto().getId() == producto.getId()) {
                return fila.getDisponible();
            }
        }
        return 0;
    }
}
