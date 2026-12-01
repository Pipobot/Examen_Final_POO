package cl.luzescena;

import cl.luzescena.controller.PrincipalController;
import cl.luzescena.dao.OrganizadorDAO;
import cl.luzescena.dao.OrganizadorDAOImpl;
import cl.luzescena.dao.ReservaDAO;
import cl.luzescena.dao.ReservaDAOImpl;
import cl.luzescena.db.ConexionBD;
import cl.luzescena.repository.ReservaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Clase de inicio: arma las dependencias (DAO -> Repository) y carga la vista principal. */
public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        ConexionBD conexion = new ConexionBD();
        ReservaDAO reservaDAO = new ReservaDAOImpl(conexion);
        OrganizadorDAO organizadorDAO = new OrganizadorDAOImpl(conexion);
        ReservaRepository repositorio = new ReservaRepository(reservaDAO, organizadorDAO);

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/view/principal.fxml"));
        cargador.setControllerFactory(tipo -> new PrincipalController(repositorio));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(App.class.getResource("/css/estilos.css").toExternalForm());
        escenario.setTitle("LuzEscena - Gestión de iluminación para eventos");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
