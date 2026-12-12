package cl.duoc.dulcemarea.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase centralizada para gestionar la conexión JDBC con MySQL.
 * Concentra los parámetros de configuración y expone métodos para abrir,
 * probar y cerrar conexiones garantizando la liberación de recursos.
 */
public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/dulce_marea?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /**
     * Cierra la conexión recibida de forma segura. Acepta null para usarse en bloques finally.
     */
    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            if (!conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión a la base de datos: " + e.getMessage());
        }
    }

    /**
     * Verifica si la base de datos responde correctamente, cerrando siempre la conexión de prueba.
     */
    public static boolean probarConexion() {
        Connection conexion = null;
        try {
            conexion = getConnection();
            return conexion.isValid(3);
        } catch (SQLException e) {
            return false;
        } finally {
            cerrar(conexion);
        }
    }
}
