package cl.gym.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // =====================================================================
    // Ajusta estos datos a tu instalación de MySQL.
    //   Formato de URL: jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    // =====================================================================
    private static final String URL = "jdbc:mysql://localhost:3306/gimnasio";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /** Entrega una conexión abierta. Quien la utiliza debe cerrarla. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
