package cl.luzescena.model;

import cl.luzescena.exception.ReservaBloqueadaException;

/** Estados de una solicitud: Pendiente -> En proceso -> Finalizada (C6). */
public enum EstadoReserva {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** R1: solo se puede avanzar al estado siguiente; Finalizada no tiene siguiente. */
    public EstadoReserva siguiente() throws ReservaBloqueadaException {
        return switch (this) {
            case PENDIENTE -> EN_PROCESO;
            case EN_PROCESO -> FINALIZADA;
            case FINALIZADA -> throw new ReservaBloqueadaException(
                    "La solicitud ya está Finalizada y no puede avanzar de estado.");
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
