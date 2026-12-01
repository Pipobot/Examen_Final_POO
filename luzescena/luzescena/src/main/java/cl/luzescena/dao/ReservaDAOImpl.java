package cl.luzescena.dao;

import cl.luzescena.db.ConexionBD;
import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.exception.ValidacionException;
import cl.luzescena.model.EstadoReserva;
import cl.luzescena.model.FocoLED;
import cl.luzescena.model.Montaje;
import cl.luzescena.model.Organizador;
import cl.luzescena.model.Proyector;
import cl.luzescena.model.ReservaIluminacion;
import cl.luzescena.model.Resolucion;
import cl.luzescena.model.Soporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación MySQL. Todo el SQL del proyecto está aquí y en OrganizadorDAOImpl. */
public class ReservaDAOImpl implements ReservaDAO {
    private static final String SELECT_BASE =
            "SELECT r.codigo, r.tipo, r.descripcion, r.jornadas, r.estado, "
                    + "o.codigo AS org_codigo, o.nombre AS org_nombre, o.correo AS org_correo, "
                    + "f.potencia_watts, f.montaje, p.resolucion, p.soporte "
                    + "FROM reserva r "
                    + "JOIN organizador o ON o.codigo = r.organizador_codigo "
                    + "LEFT JOIN foco_led f ON f.reserva_codigo = r.codigo "
                    + "LEFT JOIN proyector p ON p.reserva_codigo = r.codigo ";

    private final ConexionBD conexion;

    public ReservaDAOImpl(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(ReservaIluminacion reserva) throws PersistenciaException {
        String sql = "INSERT INTO reserva (codigo, tipo, descripcion, jornadas, estado, organizador_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = conexion.abrir()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, reserva.getCodigo());
                    ps.setString(2, reserva.getTipo());
                    ps.setString(3, reserva.getDescripcion());
                    ps.setInt(4, reserva.getCantidadJornadas());
                    ps.setString(5, reserva.getEstado().name());
                    ps.setString(6, reserva.getOrganizador().getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "registrar la solicitud");
                }
                insertarSubtipo(cn, reserva);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la solicitud en la base de datos.", e);
        }
    }

    private void insertarSubtipo(Connection cn, ReservaIluminacion reserva)
            throws SQLException, PersistenciaException {
        if (reserva instanceof FocoLED foco) {
            String sql = "INSERT INTO foco_led (reserva_codigo, potencia_watts, montaje) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, foco.getCodigo());
                ps.setInt(2, foco.getPotenciaWatts());
                ps.setString(3, foco.getMontaje().name());
                verificarUnaFila(ps.executeUpdate(), "registrar los datos del FocoLED");
            }
        } else if (reserva instanceof Proyector proyector) {
            String sql = "INSERT INTO proyector (reserva_codigo, resolucion, soporte) VALUES (?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, proyector.getCodigo());
                ps.setString(2, proyector.getResolucion().name());
                ps.setString(3, proyector.getSoporte().name());
                verificarUnaFila(ps.executeUpdate(), "registrar los datos del Proyector");
            }
        }
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) throws PersistenciaException {
        String sql = "UPDATE reserva SET descripcion = ?, jornadas = ?, organizador_codigo = ? WHERE codigo = ?";
        try (Connection cn = conexion.abrir()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, reserva.getDescripcion());
                    ps.setInt(2, reserva.getCantidadJornadas());
                    ps.setString(3, reserva.getOrganizador().getCodigo());
                    ps.setString(4, reserva.getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "actualizar la solicitud");
                }
                actualizarSubtipo(cn, reserva);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la solicitud en la base de datos.", e);
        }
    }

    private void actualizarSubtipo(Connection cn, ReservaIluminacion reserva)
            throws SQLException, PersistenciaException {
        if (reserva instanceof FocoLED foco) {
            String sql = "UPDATE foco_led SET potencia_watts = ?, montaje = ? WHERE reserva_codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, foco.getPotenciaWatts());
                ps.setString(2, foco.getMontaje().name());
                ps.setString(3, foco.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos del FocoLED");
            }
        } else if (reserva instanceof Proyector proyector) {
            String sql = "UPDATE proyector SET resolucion = ?, soporte = ? WHERE reserva_codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, proyector.getResolucion().name());
                ps.setString(2, proyector.getSoporte().name());
                ps.setString(3, proyector.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos del Proyector");
            }
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoReserva estado) throws PersistenciaException {
        String sql = "UPDATE reserva SET estado = ? WHERE codigo = ?";
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setString(2, codigo);
            verificarUnaFila(ps.executeUpdate(), "actualizar el estado");
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado de la solicitud.", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        // Las filas de foco_led / proyector se eliminan por ON DELETE CASCADE.
        String sql = "DELETE FROM reserva WHERE codigo = ?";
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud.", e);
        }
    }

    @Override
    public Optional<ReservaIluminacion> buscarPorCodigo(String codigo) throws PersistenciaException {
        List<ReservaIluminacion> lista = consultar(SELECT_BASE + "WHERE r.codigo = ?", codigo);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    @Override
    public List<ReservaIluminacion> listar() throws PersistenciaException {
        return consultar(SELECT_BASE + "ORDER BY r.codigo");
    }

    @Override
    public List<ReservaIluminacion> buscar(String texto) throws PersistenciaException {
        String patron = "%" + texto + "%";
        return consultar(SELECT_BASE + "WHERE r.codigo LIKE ? OR o.nombre LIKE ? ORDER BY r.codigo",
                patron, patron);
    }

    @Override
    public List<ReservaIluminacion> buscarPorOrganizador(Organizador organizador) throws PersistenciaException {
        return consultar(SELECT_BASE + "WHERE o.codigo = ? ORDER BY r.codigo", organizador.getCodigo());
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE codigo = ?";
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código.", e);
        }
    }

    @Override
    public String siguienteCodigo() throws PersistenciaException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1 FROM reserva";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("LUZ-%04d", rs.getInt(1));
        } catch (SQLException e) {
            throw new PersistenciaException("Error al generar el código de la solicitud.", e);
        }
    }

    // ---------- auxiliares ----------

    private List<ReservaIluminacion> consultar(String sql, String... parametros) throws PersistenciaException {
        List<ReservaIluminacion> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar las solicitudes.", e);
        }
        return lista;
    }

    /** Crea el subtipo correcto (FocoLED o Proyector) según la columna 'tipo'. */
    private ReservaIluminacion mapear(ResultSet rs) throws SQLException, ValidacionException {
        Organizador organizador = new Organizador(
                rs.getString("org_codigo"), rs.getString("org_nombre"), rs.getString("org_correo"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int jornadas = rs.getInt("jornadas");
        EstadoReserva estado = EstadoReserva.valueOf(rs.getString("estado"));

        if ("FocoLED".equals(rs.getString("tipo"))) {
            return new FocoLED(codigo, descripcion, jornadas, estado, organizador,
                    rs.getInt("potencia_watts"), Montaje.valueOf(rs.getString("montaje")));
        }
        return new Proyector(codigo, descripcion, jornadas, estado, organizador,
                Resolucion.valueOf(rs.getString("resolucion")), Soporte.valueOf(rs.getString("soporte")));
    }

    private void verificarUnaFila(int filas, String accion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + accion + " (filas afectadas: " + filas + ").");
        }
    }
}
