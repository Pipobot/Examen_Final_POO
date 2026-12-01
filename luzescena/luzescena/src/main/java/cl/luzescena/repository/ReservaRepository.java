package cl.luzescena.repository;

import cl.luzescena.dao.OrganizadorDAO;
import cl.luzescena.dao.ReservaDAO;
import cl.luzescena.exception.CodigoDuplicadoException;
import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.exception.ReservaBloqueadaException;
import cl.luzescena.exception.ValidacionException;
import cl.luzescena.model.EstadoReserva;
import cl.luzescena.model.Organizador;
import cl.luzescena.model.ReservaIluminacion;

import java.util.List;

/**
 * Punto único de acceso a los datos para los controladores. Depende de las interfaces DAO
 * (se inyectan por constructor), no de sus implementaciones. Aquí también se aplican las
 * reglas de la variante R1.
 */
public class ReservaRepository {
    private final ReservaDAO reservaDAO;
    private final OrganizadorDAO organizadorDAO;

    public ReservaRepository(ReservaDAO reservaDAO, OrganizadorDAO organizadorDAO) {
        this.reservaDAO = reservaDAO;
        this.organizadorDAO = organizadorDAO;
    }

    public List<ReservaIluminacion> listar() throws PersistenciaException {
        return reservaDAO.listar();
    }

    /** Sobrecarga 1: búsqueda por texto (código o nombre del organizador). */
    public List<ReservaIluminacion> buscar(String texto) throws PersistenciaException {
        if (texto == null || texto.isBlank()) {
            return reservaDAO.listar();
        }
        return reservaDAO.buscar(texto.trim());
    }

    /** Sobrecarga 2: búsqueda por entidad relacionada. */
    public List<ReservaIluminacion> buscar(Organizador organizador) throws PersistenciaException {
        return reservaDAO.buscarPorOrganizador(organizador);
    }

    public List<Organizador> listarOrganizadores() throws PersistenciaException {
        return organizadorDAO.listar();
    }

    public String siguienteCodigoReserva() throws PersistenciaException {
        return reservaDAO.siguienteCodigo();
    }

    public String siguienteCodigoOrganizador() throws PersistenciaException {
        return organizadorDAO.siguienteCodigo();
    }

    public void registrar(ReservaIluminacion reserva, boolean organizadorNuevo)
            throws ValidacionException, PersistenciaException {
        if (reservaDAO.existeCodigo(reserva.getCodigo())) {
            throw new CodigoDuplicadoException(reserva.getCodigo());
        }
        if (organizadorNuevo) {
            organizadorDAO.insertar(reserva.getOrganizador());
        }
        reservaDAO.insertar(reserva);
    }

    public void actualizar(ReservaIluminacion reserva) throws ValidacionException, PersistenciaException {
        ReservaIluminacion actual = reservaDAO.buscarPorCodigo(reserva.getCodigo())
                .orElseThrow(() -> new PersistenciaException("La solicitud " + reserva.getCodigo() + " ya no existe."));
        exigirNoFinalizada(actual, "editarse");
        reservaDAO.actualizar(reserva);
    }

    public void eliminar(ReservaIluminacion reserva) throws ValidacionException, PersistenciaException {
        exigirNoFinalizada(reserva, "eliminarse");
        if (!reservaDAO.eliminar(reserva.getCodigo())) {
            throw new PersistenciaException("No se pudo eliminar la solicitud " + reserva.getCodigo() + ".");
        }
    }

    /** R1: solo avanza al estado siguiente. Se confirma en la base de datos antes de cambiar el objeto. */
    public void avanzarEstado(ReservaIluminacion reserva) throws ValidacionException, PersistenciaException {
        EstadoReserva siguiente = reserva.getEstado().siguiente();
        reservaDAO.actualizarEstado(reserva.getCodigo(), siguiente);
        reserva.setEstado(siguiente);
    }

    private void exigirNoFinalizada(ReservaIluminacion reserva, String accion) throws ReservaBloqueadaException {
        if (reserva.getEstado() == EstadoReserva.FINALIZADA) {
            throw new ReservaBloqueadaException(
                    "La solicitud " + reserva.getCodigo() + " está Finalizada y no puede " + accion + ".");
        }
    }
}
