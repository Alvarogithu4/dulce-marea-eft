package cl.duoc.dulcemarea.model;

/**
 * Excepción verificada lanzada cuando una operación incumple una regla de negocio
 * de Pastelería Dulce Marea (código repetido o máximo de 4 pedidos por cliente según R2).
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
