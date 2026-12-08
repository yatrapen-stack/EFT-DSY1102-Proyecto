package cl.gym.repository;

import cl.gym.dao.PersistenciaException;
import cl.gym.model.Membresia;
import java.util.List;

public interface MembresiaRepository {
    List<Membresia> obtenerTodos() throws PersistenciaException;
    List<Membresia> obtenerPorCliente(int idCliente) throws PersistenciaException;
    void insertar(Membresia membresia) throws PersistenciaException;
    void actualizarEstado(Membresia membresia) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}