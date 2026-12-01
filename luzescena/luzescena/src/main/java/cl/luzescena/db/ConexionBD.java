package cl.luzescena.db;

import cl.luzescena.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class ConexionBD {
    private static final String URL_DEFECTO =
            "";
    private static final String USUARIO_DEFECTO = "";
    private static final String CLAVE_DEFECTO = "";

    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD() {
        Properties props = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (entrada != null) {
                props.load(entrada);
            }
        } catch (IOException e) {
            // Si no se puede leer el archivo se usan los valores por defecto.
        }
        this.url = props.getProperty("db.url", URL_DEFECTO);
        this.usuario = props.getProperty("db.usuario", USUARIO_DEFECTO);
        this.clave = props.getProperty("db.clave", CLAVE_DEFECTO);
    }

    public Connection abrir() throws PersistenciaException {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar con la base de datos. Verifique que MySQL esté activo y que "
                            + "las credenciales sean correctas.", e);
        }
    }

    /** Cierra un recurso JDBC (Connection, PreparedStatement o ResultSet) ignorando valores nulos. */
    public static void cerrar(AutoCloseable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (Exception e) {
                // Nada más que hacer: el recurso ya no se puede usar.
            }
        }
    }
}
