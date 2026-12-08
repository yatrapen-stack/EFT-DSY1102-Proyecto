package cl.gym.repository;

import cl.gym.dao.PersistenciaException;
import cl.gym.model.Cliente;
import java.util.List;

public interface ClienteRepository {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}