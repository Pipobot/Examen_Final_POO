package cl.luzescena.exception;

/** Se lanza cuando un dato no cumple las reglas de negocio (C7). */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
