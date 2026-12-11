package cl.duoc.dulcemarea.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Pedido de tipo Mesa de dulces.
 * Implementa la interfaz Decorable para detallar el montaje y la cantidad de variedades.
 */
public class MesaDulces extends Pedido implements Decorable {

    public static final List<String> MONTAJES = List.of("Básico", "Temático");
    public static final int MIN_VARIEDADES = 3;
    public static final int MAX_VARIEDADES = 12;

    private static final int PRECIO_POR_VARIEDAD = 7000;
    private static final int RECARGO_TEMATICO = 25000;

    private int cantidadVariedades;
    private String montaje;

    public MesaDulces(int id, String codigo, String descripcion, LocalDate fechaRegistro,
                      LocalDate fechaEntrega, int cantidadInvitados, int estado, Cliente cliente,
                      int cantidadVariedades, String montaje) {
        super(id, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados, estado, cliente);
        setCantidadVariedades(cantidadVariedades);
        setMontaje(montaje);
    }

    public MesaDulces(String codigo, String descripcion, LocalDate fechaRegistro, LocalDate fechaEntrega,
                      int cantidadInvitados, Cliente cliente, int cantidadVariedades, String montaje) {
        this(0, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados,
                ESTADO_RECIBIDO, cliente, cantidadVariedades, montaje);
    }

    @Override
    public int getIdTipo() {
        return TIPO_MESA_DULCES;
    }

    @Override
    public String getTipo() {
        return "Mesa de dulces";
    }

    @Override
    public String getPrefijoCodigo() {
        return "MES";
    }

    /**
     * C2 (polimorfismo): la Mesa de dulces calcula su precio según variedades y montaje.
     */
    @Override
    public int calcularPrecioTotal() {
        return calcularPrecio(cantidadVariedades, montaje);
    }

    /**
     * Regla de precio de la Mesa de dulces en un solo lugar:
     * $7.000 por variedad, más $25.000 si el montaje es Temático.
     */
    public static int calcularPrecio(int cantidadVariedades, String montaje) {
        int total = cantidadVariedades * PRECIO_POR_VARIEDAD;
        if ("Temático".equals(montaje)) {
            total = total + RECARGO_TEMATICO;
        }
        return total;
    }

    @Override
    public String obtenerDetalleDecoracion() {
        return "Montaje " + montaje + " con " + cantidadVariedades + " variedades";
    }

    @Override
    public String obtenerResumenEspecifico() {
        return obtenerDetalleDecoracion();
    }

    public int getCantidadVariedades() {
        return cantidadVariedades;
    }

    public final void setCantidadVariedades(int cantidadVariedades) {
        if (cantidadVariedades < MIN_VARIEDADES || cantidadVariedades > MAX_VARIEDADES) {
            throw new IllegalArgumentException(
                    "La cantidad de variedades debe estar entre " + MIN_VARIEDADES + " y " + MAX_VARIEDADES + ".");
        }
        this.cantidadVariedades = cantidadVariedades;
    }

    public String getMontaje() {
        return montaje;
    }

    public final void setMontaje(String montaje) {
        if (montaje == null || !MONTAJES.contains(montaje)) {
            throw new IllegalArgumentException("El tipo de montaje debe ser Básico o Temático.");
        }
        this.montaje = montaje;
    }
}
