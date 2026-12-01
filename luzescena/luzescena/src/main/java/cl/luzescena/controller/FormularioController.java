package cl.luzescena.controller;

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
import cl.luzescena.repository.ReservaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/** Formulario secundario para registrar (reservaEditada == null) o editar una solicitud. */
public class FormularioController {
    private static final String TIPO_FOCO = "FocoLED";
    private static final String TIPO_PROYECTOR = "Proyector";

    private final ReservaRepository repositorio;
    private final ReservaIluminacion reservaEditada;

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtJornadas;
    @FXML private Pane panelFoco;
    @FXML private TextField txtPotencia;
    @FXML private ComboBox<Montaje> cmbMontaje;
    @FXML private Pane panelProyector;
    @FXML private ComboBox<Resolucion> cmbResolucion;
    @FXML private ComboBox<Soporte> cmbSoporte;
    @FXML private ComboBox<Organizador> cmbOrganizador;
    @FXML private CheckBox chkNuevoOrganizador;
    @FXML private Pane panelNuevoOrganizador;
    @FXML private TextField txtOrgNombre;
    @FXML private TextField txtOrgCorreo;

    public FormularioController(ReservaRepository repositorio, ReservaIluminacion reservaEditada) {
        this.repositorio = repositorio;
        this.reservaEditada = reservaEditada;
    }

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_FOCO, TIPO_PROYECTOR));
        cmbMontaje.setItems(FXCollections.observableArrayList(Montaje.values()));
        cmbResolucion.setItems(FXCollections.observableArrayList(Resolucion.values()));
        cmbSoporte.setItems(FXCollections.observableArrayList(Soporte.values()));

        try {
            cmbOrganizador.setItems(FXCollections.observableArrayList(repositorio.listarOrganizadores()));
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }

        // RF6: solo se habilitan los campos del tipo elegido.
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo(nuevo));
        chkNuevoOrganizador.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarModoOrganizador(nuevo));
        actualizarCamposPorTipo(null);
        actualizarModoOrganizador(false);

        if (reservaEditada == null) {
            lblTitulo.setText("Nueva solicitud");
            try {
                txtCodigo.setText(repositorio.siguienteCodigoReserva());
            } catch (PersistenciaException e) {
                Alertas.error("Error de base de datos", e.getMessage());
            }
        } else {
            lblTitulo.setText("Editar solicitud");
            cargarDatos();
        }
    }

    private void cargarDatos() {
        txtCodigo.setText(reservaEditada.getCodigo());
        txtCodigo.setDisable(true);          // RF4: el código se bloquea
        cmbTipo.setValue(reservaEditada.getTipo());
        cmbTipo.setDisable(true);            // el tipo no cambia al editar
        txtDescripcion.setText(reservaEditada.getDescripcion());
        txtJornadas.setText(String.valueOf(reservaEditada.getCantidadJornadas()));
        cmbOrganizador.setValue(reservaEditada.getOrganizador());
        chkNuevoOrganizador.setDisable(true);

        if (reservaEditada instanceof FocoLED foco) {
            txtPotencia.setText(String.valueOf(foco.getPotenciaWatts()));
            cmbMontaje.setValue(foco.getMontaje());
        } else if (reservaEditada instanceof Proyector proyector) {
            cmbResolucion.setValue(proyector.getResolucion());
            cmbSoporte.setValue(proyector.getSoporte());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        panelFoco.setDisable(!TIPO_FOCO.equals(tipo));
        panelProyector.setDisable(!TIPO_PROYECTOR.equals(tipo));
    }

    private void actualizarModoOrganizador(boolean nuevo) {
        cmbOrganizador.setDisable(nuevo);
        panelNuevoOrganizador.setDisable(!nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            boolean organizadorNuevo = chkNuevoOrganizador.isSelected();
            Organizador organizador = obtenerOrganizador(organizadorNuevo);
            ReservaIluminacion reserva = construirReserva(organizador);

            if (reservaEditada == null) {
                repositorio.registrar(reserva, organizadorNuevo);
            } else {
                repositorio.actualizar(reserva);
            }
            cerrar(); // solo se cierra si la persistencia fue exitosa
        } catch (NumberFormatException e) {
            Alertas.error("Datos inválidos", "Las jornadas y la potencia deben ser números enteros.");
        } catch (ValidacionException | PersistenciaException e) {
            Alertas.error("No se pudo guardar", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Organizador obtenerOrganizador(boolean nuevo) throws ValidacionException, PersistenciaException {
        if (nuevo) {
            return new Organizador(repositorio.siguienteCodigoOrganizador(),
                    txtOrgNombre.getText(), txtOrgCorreo.getText());
        }
        Organizador seleccionado = cmbOrganizador.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Debe seleccionar un organizador o registrar uno nuevo.");
        }
        return seleccionado;
    }

    /** Solo se leen los campos del tipo elegido; los deshabilitados se ignoran. */
    private ReservaIluminacion construirReserva(Organizador organizador) throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de solicitud.");
        }
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int jornadas = Integer.parseInt(txtJornadas.getText().trim());
        EstadoReserva estado = reservaEditada == null ? EstadoReserva.PENDIENTE : reservaEditada.getEstado();

        if (TIPO_FOCO.equals(tipo)) {
            int potencia = Integer.parseInt(txtPotencia.getText().trim());
            return new FocoLED(codigo, descripcion, jornadas, estado, organizador, potencia, cmbMontaje.getValue());
        }
        return new Proyector(codigo, descripcion, jornadas, estado, organizador,
                cmbResolucion.getValue(), cmbSoporte.getValue());
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }
}
