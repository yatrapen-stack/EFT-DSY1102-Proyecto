package cl.gym.dao;

import cl.gym.model.Membresia;
import java.util.List;

/**
 * Operaciones de almacenamiento de las membresías.
 */
public interface MembresiaDAO {

    List<Membresia> obtenerTodos() throws PersistenciaException;

    List<Membresia> obtenerPorCliente(int idCliente) throws PersistenciaException;

    void insertar(Membresia membresia) throws PersistenciaException;

    /** Guarda el nuevo estado de la membresía con ese id. */
    void actualizarEstado(Membresia membresia) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}

