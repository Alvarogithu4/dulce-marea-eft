package cl.duoc.dulcemarea.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Pedido de tipo Caja de cupcakes.
 * No implementa la interfaz Decorable según especificación del caso de negocio.
 */
public class CajaCupcakes extends Pedido {

    public static final List<String> COBERTURAS = List.of("Crema", "Fondant", "Ganache");
    public static final int MIN_UNIDADES = 6;
    public static final int MAX_UNIDADES = 48;

    private static final int PRECIO_UNIDAD = 1800;
    private static final int RECARGO_FONDANT_POR_UNIDAD = 300;

    private int cantidadUnidades;
    private String cobertura;

    public CajaCupcakes(int id, String codigo, String descripcion, LocalDate fechaRegistro,
                        LocalDate fechaEntrega, int cantidadInvitados, int estado, Cliente cliente,
                        int cantidadUnidades, String cobertura) {
        super(id, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados, estado, cliente);
        setCantidadUnidades(cantidadUnidades);
        setCobertura(cobertura);
    }

    public CajaCupcakes(String codigo, String descripcion, LocalDate fechaRegistro, LocalDate fechaEntrega,
                        int cantidadInvitados, Cliente cliente, int cantidadUnidades, String cobertura) {
        this(0, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados,
                ESTADO_RECIBIDO, cliente, cantidadUnidades, cobertura);
    }

    @Override
    public int getIdTipo() {
        return TIPO_CAJA_CUPCAKES;
    }

    @Override
    public String getTipo() {
        return "Caja de cupcakes";
    }

    @Override
    public String getPrefijoCodigo() {
        return "CUP";
    }

    /**
     * C2 (polimorfismo): la Caja de cupcakes calcula su precio según unidades y cobertura.
     */
    @Override
    public int calcularPrecioTotal() {
        return calcularPrecio(cantidadUnidades, cobertura);
    }

    /**
     * Regla de precio de la Caja de cupcakes en un solo lugar:
     * $1.800 por unidad, más $300 por unidad si la cobertura es Fondant.
     */
    public static int calcularPrecio(int cantidadUnidades, String cobertura) {
        int precioUnitario = PRECIO_UNIDAD;
        if ("Fondant".equals(cobertura)) {
            precioUnitario = precioUnitario + RECARGO_FONDANT_POR_UNIDAD;
        }
        return cantidadUnidades * precioUnitario;
    }

    @Override
    public String obtenerResumenEspecifico() {
        return cantidadUnidades + " unidades — Cobertura: " + cobertura;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public final void setCantidadUnidades(int cantidadUnidades) {
        if (cantidadUnidades < MIN_UNIDADES || cantidadUnidades > MAX_UNIDADES) {
            throw new IllegalArgumentException(
                    "La cantidad de cupcakes debe estar entre " + MIN_UNIDADES + " y " + MAX_UNIDADES + " unidades.");
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public String getCobertura() {
        return cobertura;
    }

    public final void setCobertura(String cobertura) {
        if (cobertura == null || !COBERTURAS.contains(cobertura)) {
            throw new IllegalArgumentException("La cobertura debe ser Crema, Fondant o Ganache.");
        }
        this.cobertura = cobertura;
    }
}
