package cl.luzescena.controller;

import cl.luzescena.exception.PersistenciaException;
import cl.luzescena.exception.ValidacionException;
import cl.luzescena.model.ReservaIluminacion;
import cl.luzescena.repository.ReservaRepository;
import cl.luzescena.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/** Vista principal: lista, búsqueda en tiempo real y acciones sobre la solicitud seleccionada. */
public class PrincipalController {
    private final ReservaRepository repositorio;
    private final ObservableList<ReservaIluminacion> reservas = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private TableView<ReservaIluminacion> tablaReservas;
    @FXML private TableColumn<ReservaIluminacion, String> colCodigo;
    @FXML private TableColumn<ReservaIluminacion, String> colTipo;
    @FXML private TableColumn<ReservaIluminacion, String> colOrganizador;
    @FXML private TableColumn<ReservaIluminacion, String> colEstado;
    @FXML private TableColumn<ReservaIluminacion, String> colValor;
    @FXML private Label lblResumen;

    public PrincipalController(ReservaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colOrganizador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrganizador().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        // Polimorfismo: calcularValor() ejecuta la versión de FocoLED o de Proyector según el objeto.
        colValor.setCellValueFactory(c -> new SimpleStringProperty(Formato.pesos(c.getValue().calcularValor())));
        tablaReservas.setItems(reservas);

        // I2: una clase CSS distinta para cada estado.
        tablaReservas.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaIluminacion item, boolean vacio) {
                super.updateItem(item, vacio);
                getStyleClass().removeAll("fila-pendiente", "fila-proceso", "fila-finalizada");
                if (!vacio && item != null) {
                    getStyleClass().add(switch (item.getEstado()) {
                        case PENDIENTE -> "fila-pendiente";
                        case EN_PROCESO -> "fila-proceso";
                        case FINALIZADA -> "fila-finalizada";
                    });
                }
            }
        });

        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) ->
                lblResumen.setText(actual == null ? "" : actual.obtenerResumen()));

        // RF3: búsqueda en tiempo real, sin botón.
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> recargar());

        recargar();
    }

    /** Vuelve a leer desde la base de datos aplicando el texto de búsqueda actual. */
    private void recargar() {
        try {
            reservas.setAll(repositorio.buscar(txtBuscar.getText()));
        } catch (PersistenciaException e) {
            reservas.clear();
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ReservaIluminacion seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.info("Editar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        ReservaIluminacion seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.info("Eliminar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        if (!Alertas.confirmar("Eliminar solicitud",
                "¿Desea eliminar la solicitud " + seleccionada.getCodigo() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada);
            recargar();
        } catch (ValidacionException | PersistenciaException e) {
            Alertas.error("No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        ReservaIluminacion seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.info("Avanzar estado", "Seleccione una solicitud de la tabla.");
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionada);
            recargar();
        } catch (ValidacionException | PersistenciaException e) {
            Alertas.error("No se pudo avanzar el estado", e.getMessage());
        }
    }

    /** Abre la vista secundaria. Los datos se transfieren por constructor del controlador. */
    private void abrirFormulario(ReservaIluminacion aEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/view/formulario.fxml"));
            cargador.setControllerFactory(tipo -> new FormularioController(repositorio, aEditar));
            Parent raiz = cargador.load();

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaReservas.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Nueva solicitud" : "Editar solicitud " + aEditar.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            recargar(); // al volver, la vista principal queda actualizada
        } catch (IOException e) {
            Alertas.error("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
