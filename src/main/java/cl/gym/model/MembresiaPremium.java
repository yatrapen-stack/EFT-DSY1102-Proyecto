package cl.gym.model;

import java.time.LocalDate;

/**
 * Membresía premium: permite ir al gimnasio los 7 días de la semana.
 */
public class MembresiaPremium extends Membresia {

    public static final String TIPO = "Premium";
    public static final int DIAS_PERMITIDOS = 7;
    public static final int VALOR = 40000;

    public MembresiaPremium(int idCliente, LocalDate fechaInicio, LocalDate fechaTermino, EstadoMembresia estado) {
        super(idCliente, fechaInicio, fechaTermino, estado);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getDiasPermitidos() {
        return DIAS_PERMITIDOS;
    }

    @Override
    public int getValor() {
        return VALOR;
    }
}
