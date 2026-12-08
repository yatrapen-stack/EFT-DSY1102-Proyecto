package cl.gym.repository;

import cl.gym.dao.ClienteDAO;
import cl.gym.dao.ClienteDAOImpl;
import cl.gym.dao.PersistenciaException;
import cl.gym.model.Cliente;
import java.util.List;

public class ClienteRepositoryImpl implements ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepositoryImpl() {
        this.clienteDAO = new ClienteDAOImpl();
    }

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        clienteDAO.actualizar(cliente);
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        clienteDAO.eliminar(id);
    }
}