package cl.luzescena.dao;

import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.model.Organizador;

import java.util.List;
import java.util.Optional;

public interface OrganizadorDAO {
    void insertar(Organizador organizador) throws PersistenciaException;

    List<Organizador> listar() throws PersistenciaException;

    Optional<Organizador> buscarPorCodigo(String codigo) throws PersistenciaException;

    String siguienteCodigo() throws PersistenciaException;
}
