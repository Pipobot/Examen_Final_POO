package cl.luzescena.model;

import cl.luzescena.exception.ValidacionException;
import cl.luzescena.util.Formato;

public class FocoLED extends ReservaIluminacion {
    private int potenciaWatts;
    private Montaje montaje;

    public FocoLED(String codigo, String descripcion, int cantidadJornadas, EstadoReserva estado,
                   Organizador organizador, int potenciaWatts, Montaje montaje) throws ValidacionException {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        setPotenciaWatts(potenciaWatts);
        setMontaje(montaje);
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public final void setPotenciaWatts(int potenciaWatts) throws ValidacionException {
        if (potenciaWatts < 1 || potenciaWatts > 500) {
            throw new ValidacionException("La potencia debe estar entre 1 y 500 watts.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public Montaje getMontaje() {
        return montaje;
    }

    public final void setMontaje(Montaje montaje) throws ValidacionException {
        if (montaje == null) {
            throw new ValidacionException("Debe seleccionar el tipo de montaje.");
        }
        this.montaje = montaje;
    }

    /** jornadas x potencia x tarifa del montaje ($50 básico, $150 reforzado). */
    @Override
    public int calcularValor() {
        return getCantidadJornadas() * potenciaWatts * montaje.getTarifa();
    }

    @Override
    public String getTipo() {
        return "FocoLED";
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s | FocoLED | %d jornada(s) | %d W, montaje %s | Organizador: %s | Estado: %s | Valor: %s",
                getCodigo(), getCantidadJornadas(), potenciaWatts, montaje, getOrganizador().getNombre(),
                getEstado(), Formato.pesos(calcularValor()));
    }
}
