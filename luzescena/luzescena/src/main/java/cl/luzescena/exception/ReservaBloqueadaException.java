package cl.luzescena.exception;

/** Variante R1: operación no permitida sobre una solicitud Finalizada o sin estado siguiente. */
public class ReservaBloqueadaException extends ValidacionException {
    public ReservaBloqueadaException(String mensaje) {
        super(mensaje);
    }
}
