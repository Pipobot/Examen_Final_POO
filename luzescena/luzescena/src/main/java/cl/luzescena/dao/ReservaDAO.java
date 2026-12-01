package cl.luzescena.dao;

import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.model.EstadoReserva;
import cl.luzescena.model.Organizador;
import cl.luzescena.model.ReservaIluminacion;

import java.util.List;
import java.util.Optional;

public interface ReservaDAO {
    void insertar(ReservaIluminacion reserva) throws PersistenciaException;

    void actualizar(ReservaIluminacion reserva) throws PersistenciaException;

    void actualizarEstado(String codigo, EstadoReserva estado) throws PersistenciaException;

    /** @return true si se eliminó una fila. */
    boolean eliminar(String codigo) throws PersistenciaException;

    Optional<ReservaIluminacion> buscarPorCodigo(String codigo) throws PersistenciaException;

    List<ReservaIluminacion> listar() throws PersistenciaException;

    /** Busca por código o por nombre del organizador. */
    List<ReservaIluminacion> buscar(String texto) throws PersistenciaException;

    List<ReservaIluminacion> buscarPorOrganizador(Organizador organizador) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    String siguienteCodigo() throws PersistenciaException;
}
