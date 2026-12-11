package cl.duoc.dulcemarea.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Clase base abstracta para todos los pedidos por encargo de Pastelería Dulce Marea.
 * Define los atributos comunes, validaciones de dominio, sobrecarga de cálculo de precio
 * y los métodos polimórficos que cada subtipo debe especializar.
 */
public abstract class Pedido {

    public static final int TIPO_TORTA = 1;
    public static final int TIPO_CAJA_CUPCAKES = 2;
    public static final int TIPO_MESA_DULCES = 3;

    public static final int ESTADO_RECIBIDO = 1;
    public static final int ESTADO_EN_PREPARACION = 2;
    public static final int ESTADO_LISTO_RETIRO = 3;
    public static final int ESTADO_ENTREGADO = 4;

    public static final List<String> NOMBRES_ESTADOS = List.of(
            "Recibido", "En preparación", "Listo para retiro", "Entregado"
    );

    public static final int MIN_INVITADOS = 1;
    public static final int MAX_INVITADOS = 300;
    public static final int MAX_LARGO_DESCRIPCION = 100;

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private int cantidadInvitados;
    private int estado;
    private Cliente cliente;

    protected Pedido(int id, String codigo, String descripcion, LocalDate fechaRegistro,
                     LocalDate fechaEntrega, int cantidadInvitados, int estado, Cliente cliente) {
        this.id = id;
        setCodigo(codigo);
        setDescripcion(descripcion);
        setFechas(fechaRegistro, fechaEntrega);
        setCantidadInvitados(cantidadInvitados);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int getIdTipo();

    public abstract String getTipo();

    public abstract String getPrefijoCodigo();

    /**
     * Calcula el precio total del pedido según las reglas específicas de cada tipo.
     */
    public abstract int calcularPrecioTotal();

    /**
     * Sobrecarga funcional: calcula el precio total aplicando un porcentaje de descuento (0 a 100).
     */
    public int calcularPrecioTotal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double precioBase = calcularPrecioTotal();
        return (int) Math.round(precioBase * (1.0 - (porcentajeDescuento / 100.0)));
    }

    public abstract String obtenerResumenEspecifico();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del pedido no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public final void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del pedido es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        String prefijoEsperado = getPrefijoCodigo();
        if (!limpio.matches("^" + prefijoEsperado + "-[0-9]{4}$")) {
            throw new IllegalArgumentException(
                    "El código para " + getTipo() + " debe tener el formato "
                            + prefijoEsperado + "-0001 (prefijo " + prefijoEsperado + ", guion y 4 dígitos).");
        }
        this.codigo = limpio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del pedido es obligatoria.");
        }
        String limpio = descripcion.trim();
        if (limpio.length() > MAX_LARGO_DESCRIPCION) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar los " + MAX_LARGO_DESCRIPCION + " caracteres.");
        }
        this.descripcion = limpio;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public final void setFechas(LocalDate fechaRegistro, LocalDate fechaEntrega) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria.");
        }
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria (formato dd/mm/aaaa).");
        }
        if (!fechaEntrega.isAfter(fechaRegistro)) {
            throw new IllegalArgumentException(
                    "La fecha de entrega (" + fechaEntrega.format(FORMATO_FECHA)
                            + ") debe ser posterior a la fecha de registro ("
                            + fechaRegistro.format(FORMATO_FECHA) + ").");
        }
        this.fechaRegistro = fechaRegistro;
        this.fechaEntrega = fechaEntrega;
    }

    public String getFechaRegistroFormateada() {
        return fechaRegistro.format(FORMATO_FECHA);
    }

    public String getFechaEntregaFormateada() {
        return fechaEntrega.format(FORMATO_FECHA);
    }

    public int getCantidadInvitados() {
        return cantidadInvitados;
    }

    public final void setCantidadInvitados(int cantidadInvitados) {
        if (cantidadInvitados < MIN_INVITADOS || cantidadInvitados > MAX_INVITADOS) {
            throw new IllegalArgumentException(
                    "La cantidad de invitados debe estar entre " + MIN_INVITADOS + " y " + MAX_INVITADOS + ".");
        }
        this.cantidadInvitados = cantidadInvitados;
    }

    public int getEstado() {
        return estado;
    }

    public final void setEstado(int estado) {
        if (estado < ESTADO_RECIBIDO || estado > ESTADO_ENTREGADO) {
            throw new IllegalArgumentException("El estado del pedido debe estar entre 1 (Recibido) y 4 (Entregado).");
        }
        this.estado = estado;
    }

    public String getNombreEstado() {
        return nombreEstadoDe(this.estado);
    }

    /**
     * Devuelve el nombre del estado a partir de su número (1 a 4).
     * Usa la posición en la lista NOMBRES_ESTADOS (posición = número - 1).
     */
    public static String nombreEstadoDe(int idEstado) {
        if (idEstado < ESTADO_RECIBIDO || idEstado > ESTADO_ENTREGADO) {
            throw new IllegalArgumentException("Estado desconocido: " + idEstado);
        }
        return NOMBRES_ESTADOS.get(idEstado - 1);
    }

    /**
     * Devuelve el número del estado (1 a 4) a partir de su nombre.
     */
    public static int idEstadoDe(String nombreEstado) {
        int posicion = NOMBRES_ESTADOS.indexOf(nombreEstado);
        if (posicion < 0) {
            throw new IllegalArgumentException("Selecciona un estado válido para el pedido.");
        }
        return posicion + 1;
    }

    /**
     * C6: el estado sigue el orden Recibido -> En preparación -> Listo para retiro -> Entregado.
     * Un pedido puede mantener su estado o avanzar solo al siguiente (no puede saltarse etapas ni retroceder).
     */
    public boolean puedeCambiarAEstado(int nuevoEstado) {
        return nuevoEstado == estado || nuevoEstado == estado + 1;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Todo pedido debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Pedido otro)) {
            return false;
        }
        if (this.id != 0 && otro.id != 0) {
            return this.id == otro.id;
        }
        return Objects.equals(this.codigo, otro.codigo);
    }

    @Override
    public int hashCode() {
        return (id != 0) ? Integer.hashCode(id) : Objects.hashCode(codigo);
    }

    @Override
    public String toString() {
        return codigo + " — " + getTipo() + " (" + getNombreEstado() + ")";
    }
}
