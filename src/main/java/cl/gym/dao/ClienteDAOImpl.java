package cl.gym.dao;

import cl.gym.conexion.ConexionBD;
import cl.gym.model.Cliente;
import cl.gym.model.ClienteDefinicion;
import cl.gym.model.ClienteMantencion;
import cl.gym.model.ClienteVolumen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC (MySQL). Todos los clientes se guardan en una sola tabla
 * y la columna id_objetivo indica de qué subclase es cada fila.
 * Al registrar o actualizar, también se guardan las calorías diarias calculadas.
 */
public class ClienteDAOImpl implements ClienteDAO {

    private static final int OBJETIVO_DEFINICION = 1;
    private static final int OBJETIVO_MANTENCION = 2;
    private static final int OBJETIVO_VOLUMEN = 3;

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_objetivo, nombre, edad, sexo, altura_cm, peso_kg, dias_entrenamiento
                FROM cliente
                ORDER BY id
                """;

        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idObjetivo = rs.getInt("id_objetivo");
                String nombre = rs.getString("nombre");
                int edad = rs.getInt("edad");
                String sexo = rs.getString("sexo");
                double altura = rs.getDouble("altura_cm");
                double peso = rs.getDouble("peso_kg");
                int dias = rs.getInt("dias_entrenamiento");

                Cliente cliente;
                if (idObjetivo == OBJETIVO_DEFINICION) {
                    cliente = new ClienteDefinicion(nombre, edad, sexo, altura, peso, dias);
                } else if (idObjetivo == OBJETIVO_VOLUMEN) {
                    cliente = new ClienteVolumen(nombre, edad, sexo, altura, peso, dias);
                } else {
                    cliente = new ClienteMantencion(nombre, edad, sexo, altura, peso, dias);
                }
                cliente.setId(rs.getInt("id"));
                lista.add(cliente);
            }
            return lista;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = """
                INSERT INTO cliente (id_objetivo, nombre, edad, sexo, altura_cm, peso_kg,
                                     dias_entrenamiento, calorias_min, calorias_max)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, cliente);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del cliente.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = """
                UPDATE cliente
                SET id_objetivo = ?, nombre = ?, edad = ?, sexo = ?, altura_cm = ?, peso_kg = ?,
                    dias_entrenamiento = ?, calorias_min = ?, calorias_max = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            asignarParametros(ps, cliente);
            ps.setInt(10, cliente.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El cliente ya no existe en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el cliente.", e);
        }
    }

    /** Carga los 9 primeros parámetros, comunes a INSERT y UPDATE (incluye las calorías calculadas). */
    private void asignarParametros(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setInt(1, obtenerIdObjetivo(cliente));
        ps.setString(2, cliente.getNombre());
        ps.setInt(3, cliente.getEdad());
        ps.setString(4, cliente.getSexo());
        ps.setDouble(5, cliente.getAltura());
        ps.setDouble(6, cliente.getPeso());
        ps.setInt(7, cliente.getDiasEntrenamiento());
        ps.setInt(8, cliente.calcularCaloriasMinimas());
        ps.setInt(9, cliente.calcularCaloriasMaximas());
    }

    private int obtenerIdObjetivo(Cliente cliente) {
        if (cliente instanceof ClienteDefinicion) {
            return OBJETIVO_DEFINICION;
        } else if (cliente instanceof ClienteVolumen) {
            return OBJETIVO_VOLUMEN;
        }
        return OBJETIVO_MANTENCION;
    }
}
