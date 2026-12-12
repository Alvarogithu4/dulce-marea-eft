package cl.duoc.dulcemarea.repository;

import cl.duoc.dulcemarea.dao.PedidoDAO;
import cl.duoc.dulcemarea.model.Cliente;
import cl.duoc.dulcemarea.model.Pedido;
import cl.duoc.dulcemarea.model.ReglaNegocioException;

import java.sql.SQLException;
import java.util.List;

/**
 * Repositorio que centraliza el acceso y las reglas de negocio sobre los pedidos.
 * Depende únicamente de la interfaz PedidoDAO, desacoplando los controladores de MySQL.
 * Aplica:
 * - Código único por pedido (C5).
 * - Regla R2: máximo 4 pedidos por cliente.
 */
public class PedidoRepository {

    private final PedidoDAO pedidoDAO;

    public PedidoRepository(PedidoDAO pedidoDAO) {
        if (pedidoDAO == null) {
            throw new IllegalArgumentException("El DAO de pedido no puede ser nulo.");
        }
        this.pedidoDAO = pedidoDAO;
    }

    public List<Pedido> obtenerTodos() throws SQLException {
        return pedidoDAO.obtenerTodos();
    }

    public boolean eliminar(int idPedido) throws SQLException {
        return pedidoDAO.eliminar(idPedido);
    }

    public int contarPorCliente(int idCliente) throws SQLException {
        return pedidoDAO.contarPorCliente(idCliente);
    }

    /**
     * Valida las reglas de negocio previas al registro de un nuevo pedido.
     */
    public void validarRegistro(Pedido pedido) throws SQLException, ReglaNegocioException {
        if (pedidoDAO.existeCodigo(pedido.getCodigo())) {
            throw new ReglaNegocioException(
                    "El código " + pedido.getCodigo() + " ya está registrado. Ingresa un código distinto.");
        }
        validarMaximoPorCliente(pedido.getCliente());
    }

    /**
     * Valida las reglas de negocio previas a la modificación de un pedido existente.
     */
    public void validarModificacion(Pedido nuevo, Pedido original) throws SQLException, ReglaNegocioException {
        if (!nuevo.getCodigo().equals(original.getCodigo())) {
            throw new ReglaNegocioException(
                    "El código de un pedido (" + original.getCodigo() + ") no puede modificarse una vez registrado.");
        }
        // C6: el estado solo puede mantenerse o avanzar a la etapa siguiente
        if (!original.puedeCambiarAEstado(nuevo.getEstado())) {
            throw new ReglaNegocioException(
                    "El pedido " + original.getCodigo() + " está en estado \"" + original.getNombreEstado()
                            + "\". Solo puede mantenerse o avanzar al estado siguiente (no se pueden saltar etapas ni retroceder).");
        }
        if (nuevo.getCliente().getId() != original.getCliente().getId()) {
            validarMaximoPorCliente(nuevo.getCliente());
        }
    }

    /**
     * C6: avanza el pedido al estado siguiente (Recibido -> En preparación -> Listo para retiro -> Entregado).
     * Un pedido Entregado ya no puede avanzar.
     */
    public boolean avanzarEstado(Pedido pedido) throws SQLException, ReglaNegocioException {
        if (pedido.getEstado() == Pedido.ESTADO_ENTREGADO) {
            throw new ReglaNegocioException(
                    "El pedido " + pedido.getCodigo() + " ya está Entregado; no hay un estado siguiente.");
        }
        int siguiente = pedido.getEstado() + 1;
        return pedidoDAO.actualizarEstado(pedido.getId(), siguiente);
    }

    public boolean registrar(Pedido pedido) throws SQLException, ReglaNegocioException {
        validarRegistro(pedido);
        return pedidoDAO.insertar(pedido);
    }

    public boolean modificar(Pedido nuevo, Pedido original) throws SQLException, ReglaNegocioException {
        validarModificacion(nuevo, original);
        return pedidoDAO.actualizar(nuevo);
    }

    /**
     * Regla sorteada R2: un cliente puede tener como máximo 4 pedidos registrados.
     */
    private void validarMaximoPorCliente(Cliente cliente) throws SQLException, ReglaNegocioException {
        boolean clienteYaRegistrado = cliente.getId() != 0;
        if (clienteYaRegistrado && pedidoDAO.contarPorCliente(cliente.getId()) >= Cliente.MAX_PEDIDOS) {
            throw new ReglaNegocioException(
                    "El cliente " + cliente.getNombreCompleto() + " ya alcanzó el máximo de "
                            + Cliente.MAX_PEDIDOS + " pedidos permitidos por cliente (Regla R2).");
        }
    }
}
