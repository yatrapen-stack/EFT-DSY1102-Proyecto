package cl.gym.repository;

import cl.gym.dao.MembresiaDAO;
import cl.gym.dao.MembresiaDAOImpl;
import cl.gym.dao.PersistenciaException;
import cl.gym.model.Membresia;
import java.util.List;

public class MembresiaRepositoryImpl implements MembresiaRepository {

    private final MembresiaDAO membresiaDAO;

    public MembresiaRepositoryImpl() {
        this.membresiaDAO = new MembresiaDAOImpl();
    }

    @Override
    public List<Membresia> obtenerTodos() throws PersistenciaException {
        return membresiaDAO.obtenerTodos();
    }

    @Override
    public List<Membresia> obtenerPorCliente(int idCliente) throws PersistenciaException {
        return membresiaDAO.obtenerPorCliente(idCliente);
    }

    @Override
    public void insertar(Membresia membresia) throws PersistenciaException {
        membresiaDAO.insertar(membresia);
    }

    @Override
    public void actualizarEstado(Membresia membresia) throws PersistenciaException {
        membresiaDAO.actualizarEstado(membresia);
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        membresiaDAO.eliminar(id);
    }
}