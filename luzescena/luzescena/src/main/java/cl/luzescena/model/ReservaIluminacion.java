package cl.luzescena.model;

import cl.luzescena.exception.ValidacionException;

import java.util.regex.Pattern;

/**
 * Elemento principal (C1). Clase abstracta: cada subtipo define su propio cálculo de valor (C2)
 * y su resumen (C3).
 */
public abstract class ReservaIluminacion implements Resumible {
    private static final Pattern PATRON_CODIGO = Pattern.compile("LUZ-\\d{4}");

    private final String codigo; // inmutable después del registro (C5)
    private String descripcion;
    private int cantidadJornadas;
    private EstadoReserva estado;
    private Organizador organizador;

    protected ReservaIluminacion(String codigo, String descripcion, int cantidadJornadas,
                                 EstadoReserva estado, Organizador organizador) throws ValidacionException {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException("El código debe tener el formato LUZ-0001 (LUZ- y cuatro dígitos).");
        }
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadJornadas(cantidadJornadas);
        setEstado(estado);
        setOrganizador(organizador);
    }

    /** Costo total en pesos chilenos; cada subtipo lo redefine. */
    public abstract int calcularValor();

    /** Nombre del tipo para mostrar en la tabla y guardar en la base de datos. */
    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadJornadas() {
        return cantidadJornadas;
    }

    public final void setCantidadJornadas(int cantidadJornadas) throws ValidacionException {
        if (cantidadJornadas < 1 || cantidadJornadas > 100) {
            throw new ValidacionException("La cantidad de jornadas debe estar entre 1 y 100.");
        }
        this.cantidadJornadas = cantidadJornadas;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public final void setEstado(EstadoReserva estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("La solicitud debe tener un estado.");
        }
        this.estado = estado;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public final void setOrganizador(Organizador organizador) throws ValidacionException {
        if (organizador == null) {
            throw new ValidacionException("La solicitud debe pertenecer a un organizador.");
        }
        this.organizador = organizador;
    }
}
