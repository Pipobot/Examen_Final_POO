package cl.luzescena.exception;

/** Error de acceso a la base de datos (conexión, SQL o filas afectadas inesperadas). */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
