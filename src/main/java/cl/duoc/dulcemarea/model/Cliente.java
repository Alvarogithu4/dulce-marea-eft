package cl.duoc.dulcemarea.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad Cliente de Pastelería Dulce Marea.
 * Mantiene una colección tipada de sus pedidos (colaboración 1 a N)
 * y expone operaciones de consulta y cálculo sobre ellos.
 */
public class Cliente {

    /** Regla sorteada R2: máximo de pedidos permitidos por cliente. */
    public static final int MAX_PEDIDOS = 4;

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Pedido> pedidos = new ArrayList<>();

    public Cliente(int id, String rut, String nombreCompleto, String telefono) {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this(0, rut, nombreCompleto, telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String normalizado = normalizarRut(rut);
        if (!esRutValido(normalizado)) {
            throw new IllegalArgumentException(
                    "El RUT ingresado no es válido. Usa el formato 12345678-9 con dígito verificador correcto.");
        }
        this.rut = normalizado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        String limpio = nombreCompleto.trim();
        if (limpio.length() > 100) {
            throw new IllegalArgumentException("El nombre completo no puede superar los 100 caracteres.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public void agregarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("No se puede asociar un pedido nulo al cliente.");
        }
        if (!pedidos.contains(pedido)) {
            pedidos.add(pedido);
        }
    }

    public boolean eliminarPedido(Pedido pedido) {
        return pedidos.remove(pedido);
    }

    public void limpiarPedidos() {
        pedidos.clear();
    }

    public int getCantidadPedidos() {
        return pedidos.size();
    }

    public boolean puedeAgregarPedido() {
        return pedidos.size() < MAX_PEDIDOS;
    }

    /**
     * Calcula el monto total acumulado de los pedidos del cliente aplicando polimorfismo.
     */
    public int calcularTotalPedidos() {
        int total = 0;
        for (Pedido pedido : pedidos) {
            total += pedido.calcularPrecioTotal();
        }
        return total;
    }

    public static String normalizarRut(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.trim().replace(".", "").toUpperCase();
    }

    /**
     * Valida un RUT chileno ficticio usando formato cuerpo-dv y dígito verificador módulo 11.
     */
    public static boolean esRutValido(String rut) {
        String limpio = normalizarRut(rut);
        if (!limpio.matches("^[0-9]{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = limpio.split("-");
        int numero = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);
        return calcularDigitoVerificador(numero) == dvIngresado;
    }

    private static char calcularDigitoVerificador(int numero) {
        int suma = 0;
        int multiplicador = 2;
        int restante = numero;
        while (restante > 0) {
            suma += (restante % 10) * multiplicador;
            restante /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cliente otro)) {
            return false;
        }
        if (this.id != 0 && otro.id != 0) {
            return this.id == otro.id;
        }
        return Objects.equals(this.rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return (id != 0) ? Integer.hashCode(id) : Objects.hashCode(rut);
    }
}
