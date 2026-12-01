package cl.luzescena.model;

import cl.luzescena.exception.ValidacionException;
import cl.luzescena.util.Formato;

public class Proyector extends ReservaIluminacion {
    private Resolucion resolucion;
    private Soporte soporte;

    public Proyector(String codigo, String descripcion, int cantidadJornadas, EstadoReserva estado,
                     Organizador organizador, Resolucion resolucion, Soporte soporte) throws ValidacionException {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        setResolucion(resolucion);
        setSoporte(soporte);
    }

    public Resolucion getResolucion() {
        return resolucion;
    }

    public final void setResolucion(Resolucion resolucion) throws ValidacionException {
        if (resolucion == null) {
            throw new ValidacionException("Debe seleccionar la resolución.");
        }
        this.resolucion = resolucion;
    }

    public Soporte getSoporte() {
        return soporte;
    }

    public final void setSoporte(Soporte soporte) throws ValidacionException {
        if (soporte == null) {
            throw new ValidacionException("Debe seleccionar el soporte.");
        }
        this.soporte = soporte;
    }

    /** jornadas x (tarifa por resolución + recargo por soporte). */
    @Override
    public int calcularValor() {
        return getCantidadJornadas() * (resolucion.getTarifa() + soporte.getRecargo());
    }

    @Override
    public String getTipo() {
        return "Proyector";
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s | Proyector | %d jornada(s) | %s, soporte %s | Organizador: %s | Estado: %s | Valor: %s",
                getCodigo(), getCantidadJornadas(), resolucion, soporte, getOrganizador().getNombre(),
                getEstado(), Formato.pesos(calcularValor()));
    }
}
