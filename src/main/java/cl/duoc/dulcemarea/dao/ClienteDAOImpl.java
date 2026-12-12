package cl.duoc.dulcemarea.dao;

import cl.duoc.dulcemarea.conexion.ConexionBD;
import cl.duoc.dulcemarea.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para MySQL del contrato ClienteDAO.
 * Todas las operaciones usan sentencias preparadas y cierran los recursos automáticamente.
 */
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SQL_OBTENER_TODOS =
            "SELECT id_cliente, rut, nombre_completo, telefono "
            + "FROM cliente ORDER BY nombre_completo ASC";

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    private static final String SQL_EXISTE_RUT =
            "SELECT 1 FROM cliente WHERE rut = ? LIMIT 1";

    @Override
    public List<Cliente> obtenerTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
        }
        return clientes;
    }

    @Override
    public boolean insertar(Cliente cliente) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        cliente.setId(claves.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean existeRut(String rut) throws SQLException {
        String normalizado = Cliente.normalizarRut(rut);
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_EXISTE_RUT)) {

            ps.setString(1, normalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
