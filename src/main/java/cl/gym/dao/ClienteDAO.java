package cl.gym.dao;

import cl.gym.model.Cliente;
import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
