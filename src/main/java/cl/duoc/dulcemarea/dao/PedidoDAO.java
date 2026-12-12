package cl.duoc.dulcemarea.dao;

import cl.duoc.dulcemarea.model.Pedido;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Pedido y sus subtipos.
 */
public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws SQLException;

    boolean insertar(Pedido pedido) throws SQLException;

    boolean actualizar(Pedido pedido) throws SQLException;

    boolean eliminar(int idPedido) throws SQLException;

    boolean actualizarEstado(int idPedido, int nuevoEstado) throws SQLException;

    boolean existeCodigo(String codigo) throws SQLException;

    int contarPorCliente(int idCliente) throws SQLException;
}
