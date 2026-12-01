package cl.luzescena.model;

import cl.luzescena.exception.ValidacionException;

import java.util.Objects;
import java.util.regex.Pattern;

/** Entidad relacionada (C4): un organizador puede tener cero o muchas solicitudes. */
public class Organizador {
    private static final Pattern PATRON_CODIGO = Pattern.compile("ENT-\\d{4}");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String codigo;
    private String nombre;
    private String correo;

    public Organizador(String codigo, String nombre, String correo) throws ValidacionException {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException("El código del organizador debe tener el formato ENT-0001.");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del organizador no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) throws ValidacionException {
        if (correo == null || correo.isBlank()) {
            throw new ValidacionException("El correo del organizador no puede estar vacío.");
        }
        if (!PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new ValidacionException("El correo del organizador no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Organizador otro && codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
