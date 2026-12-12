package cl.duoc.dulcemarea.dao;

import cl.duoc.dulcemarea.conexion.ConexionBD;
import cl.duoc.dulcemarea.model.CajaCupcakes;
import cl.duoc.dulcemarea.model.Cliente;
import cl.duoc.dulcemarea.model.MesaDulces;
import cl.duoc.dulcemarea.model.Pedido;
import cl.duoc.dulcemarea.model.Torta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación JDBC para MySQL del contrato PedidoDAO.
 * Mapea las filas de la tabla pedido (y su cliente asociado) a instancias polimórficas
 * de Torta, CajaCupcakes o MesaDulces usando sentencias preparadas parametrizadas.
 */
public class PedidoDAOImpl implements PedidoDAO {

    private static final String SQL_OBTENER_TODOS =
            "SELECT p.id_pedido, p.id_tipo, p.codigo, p.descripcion, p.fecha_registro, p.fecha_entrega, "
            + "       p.cantidad_invitados, p.id_estado, p.id_cliente, "
            + "       p.tamano, p.cantidad_pisos, p.mensaje, "
            + "       p.cantidad_unidades, p.cobertura, "
            + "       p.cantidad_variedades, p.montaje, "
            + "       c.rut, c.nombre_completo, c.telefono "
            + "FROM pedido p "
            + "INNER JOIN cliente c ON p.id_cliente = c.id_cliente "
            + "ORDER BY p.fecha_entrega ASC, p.id_pedido DESC";

    private static final String SQL_INSERTAR =
            "INSERT INTO pedido ("
            + "    id_tipo, codigo, descripcion, fecha_registro, fecha_entrega, cantidad_invitados, "
            + "    id_estado, id_cliente, tamano, cantidad_pisos, mensaje, "
            + "    cantidad_unidades, cobertura, cantidad_variedades, montaje"
            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE pedido SET "
            + "    descripcion = ?, fecha_entrega = ?, cantidad_invitados = ?, "
            + "    id_estado = ?, id_cliente = ?, "
            + "    tamano = ?, cantidad_pisos = ?, mensaje = ?, "
            + "    cantidad_unidades = ?, cobertura = ?, "
            + "    cantidad_variedades = ?, montaje = ? "
            + "WHERE id_pedido = ?";

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE pedido SET id_estado = ? WHERE id_pedido = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM pedido WHERE id_pedido = ?";

    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM pedido WHERE codigo = ? LIMIT 1";

    private static final String SQL_CONTAR_POR_CLIENTE =
            "SELECT COUNT(*) AS total FROM pedido WHERE id_cliente = ?";

    @Override
    public List<Pedido> obtenerTodos() throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        Map<Integer, Cliente> clientesPorId = new HashMap<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCliente = rs.getInt("id_cliente");
                Cliente cliente = clientesPorId.get(idCliente);
                if (cliente == null) {
                    cliente = new Cliente(
                            idCliente,
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                    clientesPorId.put(idCliente, cliente);
                }

                Pedido pedido = mapearPedido(rs, cliente);
                cliente.agregarPedido(pedido);
                pedidos.add(pedido);
            }
        }
        return pedidos;
    }

    @Override
    public boolean insertar(Pedido pedido) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pedido.getIdTipo());
            ps.setString(2, pedido.getCodigo());
            ps.setString(3, pedido.getDescripcion());
            ps.setDate(4, Date.valueOf(pedido.getFechaRegistro()));
            ps.setDate(5, Date.valueOf(pedido.getFechaEntrega()));
            ps.setInt(6, pedido.getCantidadInvitados());
            ps.setInt(7, pedido.getEstado());
            ps.setInt(8, pedido.getCliente().getId());
            asignarParametrosEspecificos(ps, pedido, 9);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        pedido.setId(claves.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean actualizar(Pedido pedido) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, pedido.getDescripcion());
            ps.setDate(2, Date.valueOf(pedido.getFechaEntrega()));
            ps.setInt(3, pedido.getCantidadInvitados());
            ps.setInt(4, pedido.getEstado());
            ps.setInt(5, pedido.getCliente().getId());
            asignarParametrosEspecificos(ps, pedido, 6);
            ps.setInt(13, pedido.getId());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    /**
     * Cambia solo el estado del pedido (lo usa el botón "Avanzar estado").
     * Devuelve true si se actualizó una fila.
     */
    @Override
    public boolean actualizarEstado(int idPedido, int nuevoEstado) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {

            ps.setInt(1, nuevoEstado);
            ps.setInt(2, idPedido);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean eliminar(int idPedido) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idPedido);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_EXISTE_CODIGO)) {

            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public int contarPorCliente(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_POR_CLIENTE)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    private Pedido mapearPedido(ResultSet rs, Cliente cliente) throws SQLException {
        int idPedido = rs.getInt("id_pedido");
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        LocalDate fechaRegistro = rs.getDate("fecha_registro").toLocalDate();
        LocalDate fechaEntrega = rs.getDate("fecha_entrega").toLocalDate();
        int cantidadInvitados = rs.getInt("cantidad_invitados");
        int estado = rs.getInt("id_estado");

        return switch (idTipo) {
            case Pedido.TIPO_TORTA -> new Torta(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    cantidadInvitados, estado, cliente,
                    rs.getString("tamano"),
                    rs.getInt("cantidad_pisos"),
                    rs.getString("mensaje")
            );
            case Pedido.TIPO_CAJA_CUPCAKES -> new CajaCupcakes(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    cantidadInvitados, estado, cliente,
                    rs.getInt("cantidad_unidades"),
                    rs.getString("cobertura")
            );
            case Pedido.TIPO_MESA_DULCES -> new MesaDulces(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    cantidadInvitados, estado, cliente,
                    rs.getInt("cantidad_variedades"),
                    rs.getString("montaje")
            );
            default -> throw new SQLException("Tipo de pedido desconocido en la base de datos: " + idTipo);
        };
    }

    /**
     * Asigna los 7 parámetros específicos de subtipo a partir del índice inicial:
     * +0 tamano, +1 cantidad_pisos, +2 mensaje, +3 cantidad_unidades, +4 cobertura,
     * +5 cantidad_variedades, +6 montaje.
     */
    private void asignarParametrosEspecificos(PreparedStatement ps, Pedido pedido, int idx) throws SQLException {
        if (pedido instanceof Torta torta) {
            ps.setString(idx, torta.getTamano());
            ps.setInt(idx + 1, torta.getCantidadPisos());
            if (torta.getMensaje() == null) {
                ps.setNull(idx + 2, Types.VARCHAR);
            } else {
                ps.setString(idx + 2, torta.getMensaje());
            }
            ps.setNull(idx + 3, Types.INTEGER);
            ps.setNull(idx + 4, Types.VARCHAR);
            ps.setNull(idx + 5, Types.INTEGER);
            ps.setNull(idx + 6, Types.VARCHAR);
        } else if (pedido instanceof CajaCupcakes caja) {
            ps.setNull(idx, Types.VARCHAR);
            ps.setNull(idx + 1, Types.INTEGER);
            ps.setNull(idx + 2, Types.VARCHAR);
            ps.setInt(idx + 3, caja.getCantidadUnidades());
            ps.setString(idx + 4, caja.getCobertura());
            ps.setNull(idx + 5, Types.INTEGER);
            ps.setNull(idx + 6, Types.VARCHAR);
        } else if (pedido instanceof MesaDulces mesa) {
            ps.setNull(idx, Types.VARCHAR);
            ps.setNull(idx + 1, Types.INTEGER);
            ps.setNull(idx + 2, Types.VARCHAR);
            ps.setNull(idx + 3, Types.INTEGER);
            ps.setNull(idx + 4, Types.VARCHAR);
            ps.setInt(idx + 5, mesa.getCantidadVariedades());
            ps.setString(idx + 6, mesa.getMontaje());
        } else {
            throw new IllegalArgumentException("Subtipo de pedido no soportado: " + pedido.getClass().getName());
        }
    }
}
