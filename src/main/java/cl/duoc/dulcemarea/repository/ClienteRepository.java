package cl.duoc.dulcemarea.repository;

import cl.duoc.dulcemarea.dao.ClienteDAO;
import cl.duoc.dulcemarea.model.Cliente;
import cl.duoc.dulcemarea.model.ReglaNegocioException;

import java.sql.SQLException;
import java.util.List;

/**
 * Repositorio que centraliza las operaciones sobre clientes.
 * Depende únicamente de la interfaz ClienteDAO (inyección de dependencias).
 */
public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        if (clienteDAO == null) {
            throw new IllegalArgumentException("El DAO de cliente no puede ser nulo.");
        }
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> obtenerTodos() throws SQLException {
        return clienteDAO.obtenerTodos();
    }

    public boolean existeRut(String rut) throws SQLException {
        return clienteDAO.existeRut(rut);
    }

    public boolean registrar(Cliente cliente) throws SQLException, ReglaNegocioException {
        if (clienteDAO.existeRut(cliente.getRut())) {
            throw new ReglaNegocioException(
                    "Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        return clienteDAO.insertar(cliente);
    }
}
