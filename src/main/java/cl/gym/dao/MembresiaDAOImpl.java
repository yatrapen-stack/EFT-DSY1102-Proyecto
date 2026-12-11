package cl.gym.dao;

import cl.gym.conexion.ConexionBD;
import cl.gym.model.Cliente;
import cl.gym.model.EstadoMembresia;
import cl.gym.model.Membresia;
import cl.gym.model.MembresiaBasica;
import cl.gym.model.MembresiaPremium;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación JDBC (MySQL) de las membresías. La columna id_tipo indica de qué subclase es cada fila
 * (1 = Básica, 2 = Premium) y id_estado el estado (1 = Pendiente, 2 = Activa, 3 = Vencida).
 */
public class MembresiaDAOImpl implements MembresiaDAO {

    private static final int TIPO_BASICA = 1;
    private static final int TIPO_PREMIUM = 2;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    private static final String SELECT = """
            SELECT id, id_cliente, id_tipo, id_estado, fecha_inicio, fecha_termino
            FROM membresia
            """;


    @Override
    public List<Membresia> obtenerTodos() throws PersistenciaException {
        Map<Integer, Cliente> clientes = cargarClientes();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {

            return leer(rs, clientes);

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de membresías desde la base de datos.", e);
        }
    }

    @Override
    public List<Membresia> obtenerPorCliente(int idCliente) throws PersistenciaException {
        Map<Integer, Cliente> clientes = cargarClientes();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE id_cliente = ? ORDER BY id")) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return leer(rs, clientes);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener las membresías del cliente.", e);
        }
    }

    @Override
    public void insertar(Membresia membresia) throws PersistenciaException {
        String sql = """
                INSERT INTO membresia (id_cliente, id_tipo, id_estado, fecha_inicio, fecha_termino, valor)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, membresia.getCliente().getId());
            ps.setInt(2, obtenerIdTipo(membresia));
            ps.setInt(3, membresia.getEstado().getId());
            ps.setDate(4, Date.valueOf(membresia.getFechaInicio()));
            ps.setDate(5, Date.valueOf(membresia.getFechaTermino()));
            ps.setInt(6, membresia.getValor());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    membresia.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado de la membresía.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la membresía en la base de datos.", e);
        }
    }

    @Override
    public void actualizarEstado(Membresia membresia) throws PersistenciaException {
        String sql = "UPDATE membresia SET id_estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, membresia.getEstado().getId());
            ps.setInt(2, membresia.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La membresía ya no existe en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el estado de la membresía.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM membresia WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la membresía.", e);
        }
    }

    private Map<Integer, Cliente> cargarClientes() throws PersistenciaException {
        Map<Integer, Cliente> mapa = new HashMap<>();
        for (Cliente c : clienteDAO.obtenerTodos()) {
            mapa.put(c.getId(), c);
        }
        return mapa;
    }

    private List<Membresia> leer(ResultSet rs, Map<Integer, Cliente> clientes) throws SQLException {
        List<Membresia> lista = new ArrayList<>();
        while (rs.next()) {
            Cliente cliente = clientes.get(rs.getInt("id_cliente"));
            LocalDate inicio = rs.getDate("fecha_inicio").toLocalDate();
            LocalDate termino = rs.getDate("fecha_termino").toLocalDate();
            EstadoMembresia estado = EstadoMembresia.desdeId(rs.getInt("id_estado"));

            Membresia membresia;
            if (rs.getInt("id_tipo") == TIPO_PREMIUM) {
                membresia = new MembresiaPremium(cliente, inicio, termino, estado);
            } else {
                membresia = new MembresiaBasica(cliente, inicio, termino, estado);
            }
            membresia.setId(rs.getInt("id"));
            lista.add(membresia);
        }
        return lista;
    }

    private int obtenerIdTipo(Membresia membresia) {
        return membresia instanceof MembresiaPremium ? TIPO_PREMIUM : TIPO_BASICA;
    }
}

