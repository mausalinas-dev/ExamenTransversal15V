package cl.duoc.fabricacionestome.model;

public class Cliente {
    private String rut;
    private String nombre;

    public Cliente(String rut, String nombre) {
        setRut(rut);
        setNombre(nombre);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }
        if (!rut.contains("-")) {
            throw new IllegalArgumentException("El RUT debe llevar guion y dígito verificador (ej: 12345678-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }
}
