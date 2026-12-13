package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public class Tubete extends Insumo {
    public static final String TIPO = "Tubete";

    public Tubete(LocalDate fechaIngreso, String tipoTubete, int cantidad) {
        super(fechaIngreso, tipoTubete, cantidad);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String describirCantidad() {
        return getCantidad() + " tubetes";
    }
}
