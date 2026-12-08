package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public class Bobina extends Insumo {
    public static final String TIPO = "Bobina";

    private double kilos;

    public Bobina(LocalDate fechaIngreso, String tipoPapel, int cantidad, double kilos) {
        super(fechaIngreso, tipoPapel, cantidad);
        setKilos(kilos);
    }

    public double getKilos() {
        return kilos;
    }

    public void setKilos(double kilos) {
        if (kilos <= 0) {
            throw new IllegalArgumentException("Los kilos deben ser mayores que cero.");
        }
        this.kilos = kilos;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String describirCantidad() {
        return getCantidad() + " bobinas (" + kilos + " kg)";
    }
}
