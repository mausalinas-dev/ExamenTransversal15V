package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public class Produccion {
    private int id;
    private Producto producto;
    private LocalDate fecha;
    private int cantidad;
    private double kilosMerma;

    public Produccion(Producto producto, LocalDate fecha, int cantidad) {
        this(producto, fecha, cantidad, 0);
    }

    public Produccion(Producto producto, LocalDate fecha, int cantidad, double kilosMerma) {
        setProducto(producto);
        setFecha(fecha);
        setCantidad(cantidad);
        setKilosMerma(kilosMerma);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Selecciona el producto.");
        }
        this.producto = producto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona la fecha de producción.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de producción no puede ser futura.");
        }
        this.fecha = fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad producida debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public double getKilosMerma() {
        return kilosMerma;
    }

    public void setKilosMerma(double kilosMerma) {
        if (kilosMerma < 0) {
            throw new IllegalArgumentException("Los kilos de merma no pueden ser negativos.");
        }
        this.kilosMerma = kilosMerma;
    }

    public boolean tieneMerma() {
        return kilosMerma > 0;
    }

    public double getKgPorProducto() {
        return producto.getKgPorUnidad();
    }

    public double calcularKilosUtilizados() {
        return cantidad * producto.getKgPorUnidad() + kilosMerma;
    }
}
