package cl.duoc.fabricacionestome.model;

public class Producto {
    private int id;
    private String nombre;
    private double kgPorUnidad;
    private int precioUnitario;

    public Producto(int id, String nombre, double kgPorUnidad, int precioUnitario) {
        this.id = id;
        setNombre(nombre);
        setKgPorUnidad(kgPorUnidad);
        setPrecioUnitario(precioUnitario);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public double getKgPorUnidad() {
        return kgPorUnidad;
    }

    public void setKgPorUnidad(double kgPorUnidad) {
        if (kgPorUnidad <= 0) {
            throw new IllegalArgumentException("Los kilos por unidad deben ser mayores que cero.");
        }
        this.kgPorUnidad = kgPorUnidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(int precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
