package cl.duoc.dulcemarea.dao;

import cl.duoc.dulcemarea.model.Cliente;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Cliente.
 */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws SQLException;

    boolean insertar(Cliente cliente) throws SQLException;

    boolean existeRut(String rut) throws SQLException;
}
