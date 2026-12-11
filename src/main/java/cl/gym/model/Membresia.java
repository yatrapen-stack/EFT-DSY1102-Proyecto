package cl.gym.model;

import java.time.LocalDate;

/**
 * Membresía de un cliente del gimnasio. Cada membresía dura un mes y nace en estado Pendiente.
 * El identificador (id) vale 0 mientras la membresía no ha sido almacenada.
 */
public abstract class Membresia {

    /** Máximo de membresías (de cualquier estado) que puede tener un cliente. */
    public static final int MAXIMO_POR_CLIENTE = 12;

    private int id;
    private Cliente cliente;
    private LocalDate fechaInicio;
    private LocalDate fechaTermino;
    private EstadoMembresia estado;

    protected Membresia(Cliente cliente, LocalDate fechaInicio, LocalDate fechaTermino, EstadoMembresia estado) {
        setCliente(cliente);
        setFechas(fechaInicio, fechaTermino);
        setEstado(estado);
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

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null || cliente.getId() <= 0) {
            throw new IllegalArgumentException("La membresía debe pertenecer a un cliente registrado.");
        }
        this.cliente = cliente;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechas(LocalDate fechaInicio, LocalDate fechaTermino) {
        if (fechaInicio == null || fechaTermino == null) {
            throw new IllegalArgumentException("Las fechas de la membresía no pueden estar vacías.");
        }
        if (!fechaTermino.isAfter(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de término debe ser posterior a la de inicio.");
        }
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
    }

    public EstadoMembresia getEstado() {
        return estado;
    }

    public void setEstado(EstadoMembresia estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la membresía no puede estar vacío.");
        }
        this.estado = estado;
    }


    //Pasa al estado siguiente: Pendiente -> Activa -> Vencida.
    public void avanzarEstado(

    ) {
        this.estado = estado.siguiente();
    }

    //true si un cliente que entrena esa cantidad de días por semana cabe en esta membresía.
    public boolean permiteDias(int diasPorSemana) {
        return diasPorSemana <= getDiasPermitidos();
    }

    //tipo de membresía: "Básica" o "Premium".
    public abstract String getTipo();

    //días por semana que la membresía permite asistir al gimnasio.
    public abstract int getDiasPermitidos();

    //valor mensual en pesos.
    public abstract int getValor();
}
