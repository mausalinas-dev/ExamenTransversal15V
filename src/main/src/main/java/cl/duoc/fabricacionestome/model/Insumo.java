package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public abstract class Insumo {
    private int id;
    private LocalDate fechaIngreso;
    private String descripcion;
    private int cantidad;

    protected Insumo(LocalDate fechaIngreso, String descripcion, int cantidad) {
        setFechaIngreso(fechaIngreso);
        setDescripcion(descripcion);
        setCantidad(cantidad);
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

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("Selecciona la fecha de ingreso.");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso no puede ser futura.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("Selecciona el tipo de " + getTipo().toLowerCase() + ".");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public abstract String getTipo();

    public abstract String describirCantidad();
}
