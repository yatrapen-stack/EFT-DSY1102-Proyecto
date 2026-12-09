package cl.gym.model;

import java.time.LocalDate;

/**
 * Membresía básica: permite ir al gimnasio hasta 3 días por semana.
 */
public class MembresiaBasica extends Membresia {

    public static final String TIPO = "Básica";
    public static final int DIAS_PERMITIDOS = 3;
    public static final int VALOR = 25000;

    public MembresiaBasica(int idCliente, LocalDate fechaInicio, LocalDate fechaTermino, EstadoMembresia estado) {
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
