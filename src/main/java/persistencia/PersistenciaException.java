package persistencia;

/**
 * Error al guardar o cargar el torneo. Envuelve el error técnico (SQLException)
 * para que la vista muestre un mensaje claro sin depender de JDBC.
 */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
