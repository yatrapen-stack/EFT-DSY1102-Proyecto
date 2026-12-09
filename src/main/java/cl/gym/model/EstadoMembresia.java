package cl.gym.model;

/**
 * Estados de una membresía, en orden: Pendiente -> Activa -> Vencida.
 * El id coincide con la tabla estado_membresia de la base de datos.
 */
public enum EstadoMembresia {

    PENDIENTE(1, "Pendiente"),
    ACTIVA(2, "Activa"),
    VENCIDA(3, "Vencida");

    private final int id;
    private final String etiqueta;

    EstadoMembresia(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    /** @return el estado que sigue en el orden; la membresía vencida no tiene siguiente. */
    public EstadoMembresia siguiente() {
        if (this == VENCIDA) {
            throw new IllegalStateException("La membresía ya está vencida y no puede avanzar de estado.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoMembresia desdeId(int id) {
        for (EstadoMembresia estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de membresía desconocido: " + id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}



