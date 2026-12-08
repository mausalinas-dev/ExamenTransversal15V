package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public class Bolsa extends Insumo implements Personalizable {
    public static final String TIPO = "Bolsa";

    private boolean sinLogo;

    public Bolsa(LocalDate fechaIngreso, String tipoBolsa, int cantidad, boolean sinLogo) {
        super(fechaIngreso, tipoBolsa, cantidad);
        this.sinLogo = sinLogo;
    }

    @Override
    public boolean isSinLogo() {
        return sinLogo;
    }

    @Override
    public void setSinLogo(boolean sinLogo) {
        this.sinLogo = sinLogo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String describirCantidad() {
        if (sinLogo) {
            return getCantidad() + " bolsas sin logo";
        }
        return getCantidad() + " bolsas con logo";
    }
}
