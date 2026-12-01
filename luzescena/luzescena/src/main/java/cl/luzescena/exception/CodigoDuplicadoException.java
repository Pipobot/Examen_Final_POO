package cl.luzescena.exception;

/** Se lanza al intentar registrar un código que ya existe. */
public class CodigoDuplicadoException extends ValidacionException {
    public CodigoDuplicadoException(String codigo) {
        super("Ya existe una solicitud con el código " + codigo + ".");
    }
}
