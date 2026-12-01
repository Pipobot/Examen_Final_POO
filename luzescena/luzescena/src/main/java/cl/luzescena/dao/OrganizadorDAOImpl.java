package cl.luzescena.dao;

import cl.luzescena.db.ConexionBD;
import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.exception.ValidacionException;
import cl.luzescena.model.Organizador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganizadorDAOImpl implements OrganizadorDAO {
    private final ConexionBD conexion;

    public OrganizadorDAOImpl(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(Organizador organizador) throws PersistenciaException {
        String sql = "INSERT INTO organizador (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, organizador.getCodigo());
            ps.setString(2, organizador.getNombre());
            ps.setString(3, organizador.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el organizador.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el organizador.", e);
        }
    }

    @Override
    public List<Organizador> listar() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM organizador ORDER BY codigo";
        List<Organizador> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar los organizadores.", e);
        }
        return lista;
    }

    @Override
    public Optional<Organizador> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM organizador WHERE codigo = ?";
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar el organizador.", e);
        }
    }

    @Override
    public String siguienteCodigo() throws PersistenciaException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1 FROM organizador";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("ENT-%04d", rs.getInt(1));
        } catch (SQLException e) {
            throw new PersistenciaException("Error al generar el código del organizador.", e);
        }
    }

    private Organizador mapear(ResultSet rs) throws SQLException, ValidacionException {
        return new Organizador(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
    }
}
