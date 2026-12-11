package cl.duoc.dulcemarea.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Pedido de tipo Torta artesanal.
 * Implementa la interfaz Decorable para describir su presentación personalizada.
 */
public class Torta extends Pedido implements Decorable {

    public static final List<String> TAMANOS = List.of("Pequeña", "Mediana", "Grande");
    public static final int MIN_PISOS = 1;
    public static final int MAX_PISOS = 3;
    public static final int MAX_LARGO_MENSAJE = 40;

    private static final int PRECIO_PEQUENA = 18000;
    private static final int PRECIO_MEDIANA = 28000;
    private static final int PRECIO_GRANDE = 40000;
    private static final int RECARGO_PISO_ADICIONAL = 9000;

    private String tamano;
    private int cantidadPisos;
    private String mensaje;

    public Torta(int id, String codigo, String descripcion, LocalDate fechaRegistro,
                 LocalDate fechaEntrega, int cantidadInvitados, int estado, Cliente cliente,
                 String tamano, int cantidadPisos, String mensaje) {
        super(id, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados, estado, cliente);
        setTamano(tamano);
        setCantidadPisos(cantidadPisos);
        setMensaje(mensaje);
    }

    public Torta(String codigo, String descripcion, LocalDate fechaRegistro, LocalDate fechaEntrega,
                 int cantidadInvitados, Cliente cliente, String tamano, int cantidadPisos, String mensaje) {
        this(0, codigo, descripcion, fechaRegistro, fechaEntrega, cantidadInvitados,
                ESTADO_RECIBIDO, cliente, tamano, cantidadPisos, mensaje);
    }

    @Override
    public int getIdTipo() {
        return TIPO_TORTA;
    }

    @Override
    public String getTipo() {
        return "Torta";
    }

    @Override
    public String getPrefijoCodigo() {
        return "TOR";
    }

    /**
     * C2 (polimorfismo): la Torta calcula su precio según tamaño y pisos.
     */
    @Override
    public int calcularPrecioTotal() {
        return calcularPrecio(tamano, cantidadPisos);
    }

    /**
     * Regla de precio de la Torta en un solo lugar (la usa también el formulario para la vista previa):
     * $18.000 Pequeña, $28.000 Mediana o $40.000 Grande, más $9.000 por cada piso adicional al primero.
     */
    public static int calcularPrecio(String tamano, int cantidadPisos) {
        int base;
        if ("Pequeña".equals(tamano)) {
            base = PRECIO_PEQUENA;
        } else if ("Mediana".equals(tamano)) {
            base = PRECIO_MEDIANA;
        } else if ("Grande".equals(tamano)) {
            base = PRECIO_GRANDE;
        } else {
            throw new IllegalArgumentException("El tamaño de la torta debe ser Pequeña, Mediana o Grande.");
        }
        return base + ((cantidadPisos - 1) * RECARGO_PISO_ADICIONAL);
    }

    @Override
    public String obtenerDetalleDecoracion() {
        String sufijoPisos = (cantidadPisos == 1) ? "1 piso" : cantidadPisos + " pisos";
        if (mensaje == null || mensaje.isEmpty()) {
            return "Torta " + tamano + ", " + sufijoPisos + " (sin mensaje)";
        }
        return "Torta " + tamano + ", " + sufijoPisos + " — \"" + mensaje + "\"";
    }

    @Override
    public String obtenerResumenEspecifico() {
        return obtenerDetalleDecoracion();
    }

    public String getTamano() {
        return tamano;
    }

    public final void setTamano(String tamano) {
        if (tamano == null || !TAMANOS.contains(tamano)) {
            throw new IllegalArgumentException("El tamaño de la torta debe ser Pequeña, Mediana o Grande.");
        }
        this.tamano = tamano;
    }

    public int getCantidadPisos() {
        return cantidadPisos;
    }

    public final void setCantidadPisos(int cantidadPisos) {
        if (cantidadPisos < MIN_PISOS || cantidadPisos > MAX_PISOS) {
            throw new IllegalArgumentException(
                    "La cantidad de pisos de la torta debe estar entre " + MIN_PISOS + " y " + MAX_PISOS + ".");
        }
        this.cantidadPisos = cantidadPisos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public final void setMensaje(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            this.mensaje = null;
            return;
        }
        String limpio = mensaje.trim();
        if (limpio.length() > MAX_LARGO_MENSAJE) {
            throw new IllegalArgumentException(
                    "El mensaje de la torta no puede superar los " + MAX_LARGO_MENSAJE + " caracteres.");
        }
        this.mensaje = limpio;
    }
}
