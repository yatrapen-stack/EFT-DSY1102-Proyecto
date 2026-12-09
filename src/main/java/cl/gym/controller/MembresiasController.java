package cl.gym.controller;

import cl.gym.dao.ClienteDAO;
import cl.gym.dao.ClienteDAOImpl;
import cl.gym.dao.MembresiaDAO;
import cl.gym.dao.MembresiaDAOImpl;
import cl.gym.dao.PersistenciaException;
import cl.gym.model.Cliente;
import cl.gym.model.EstadoMembresia;
import cl.gym.model.Membresia;
import cl.gym.model.MembresiaBasica;
import cl.gym.model.MembresiaPremium;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MembresiasController {

    private final MembresiaDAO dao = new MembresiaDAOImpl();
    private final ClienteDAO clienteDao = new ClienteDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /** id del cliente -> nombre, para mostrarlo en la tabla de membresías. */
    private final Map<Integer, String> nombresClientes = new HashMap<>();

    // ----- Formulario -----
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipo;
    @FXML private Label lblDetalleTipo;

    // ----- Tabla -----
    @FXML private TableView<Membresia> tabla;
    @FXML private TableColumn<Membresia, Integer> colId;
    @FXML private TableColumn<Membresia, String> colCliente;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, Integer> colDias;
    @FXML private TableColumn<Membresia, String> colValor;
    @FXML private TableColumn<Membresia, String> colInicio;
    @FXML private TableColumn<Membresia, String> colTermino;
    @FXML private TableColumn<Membresia, String> colEstado;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbCliente.setConverter(new StringConverter<Cliente>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getNombre() + " (" + c.getObjetivo() + ", " + c.getDiasEntrenamiento() + " días)";
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        cbTipo.setItems(FXCollections.observableArrayList(MembresiaBasica.TIPO, MembresiaPremium.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarDetalle(actual));
        actualizarDetalle(null);

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                nombresClientes.getOrDefault(c.getValue().getIdCliente(), "Cliente " + c.getValue().getIdCliente())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasPermitidos()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(LOCALE_CL, "$%,d", c.getValue().getValor())));
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaInicio().format(FECHA)));
        colTermino.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaTermino().format(FECHA)));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        tabla.setPlaceholder(new Label("No hay membresías registradas."));

        recargar();
    }

    /** Vuelve a leer clientes y membresías (se llama al entrar a la pestaña). */
    public void recargar() {
        try {
            List<Cliente> clientes = clienteDao.obtenerTodos();
            nombresClientes.clear();
            for (Cliente c : clientes) {
                nombresClientes.put(c.getId(), c.getNombre());
            }

            Integer idSeleccionado = cbCliente.getValue() == null ? null : cbCliente.getValue().getId();
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (idSeleccionado != null) {
                for (Cliente c : clientes) {
                    if (c.getId() == idSeleccionado) {
                        cbCliente.setValue(c);
                    }
                }
            }

            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            String causa = e.getCause() != null ? " Causa: " + e.getCause().getMessage() : "";
            Mensajes.error(lblMensaje, "Error al leer la información: " + e.getMessage() + causa);
        }
    }

    // =====================================================================
    // Acciones de los botones
    // =====================================================================

    @FXML
    private void onRegistrar() {
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            Mensajes.error(lblMensaje, "Selecciona el cliente de la membresía.");
            return;
        }
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            Mensajes.error(lblMensaje, "Selecciona el tipo de membresía.");
            return;
        }

        try {
            Membresia membresia = crearMembresia(tipo, cliente.getId());

            // R2: máximo de membresías por cliente
            if (dao.obtenerPorCliente(cliente.getId()).size() >= Membresia.MAXIMO_POR_CLIENTE) {
                Mensajes.error(lblMensaje, cliente.getNombre() + " ya tiene el máximo de "
                        + Membresia.MAXIMO_POR_CLIENTE + " membresías.");
                return;
            }
            // La membresía debe permitir los días en que el cliente entrena
            if (!membresia.permiteDias(cliente.getDiasEntrenamiento())) {
                Mensajes.error(lblMensaje, "La membresía " + tipo + " permite hasta "
                        + membresia.getDiasPermitidos() + " días por semana y " + cliente.getNombre()
                        + " entrena " + cliente.getDiasEntrenamiento() + ". Elige una membresía con más días.");
                return;
            }

            dao.insertar(membresia);
            recargar();
            Mensajes.exito(lblMensaje, "Membresía " + tipo + " registrada para " + cliente.getNombre()
                    + " en estado Pendiente. Vence el " + membresia.getFechaTermino().format(FECHA) + ".");
        } catch (PersistenciaException | IllegalArgumentException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    /** Pendiente -> Activa. Un cliente solo puede tener una membresía activa a la vez. */
    @FXML
    private void onActivar() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una membresía de la tabla.");
            return;
        }
        if (seleccionada.getEstado() != EstadoMembresia.PENDIENTE) {
            Mensajes.error(lblMensaje, "Solo se puede activar una membresía Pendiente.");
            return;
        }
        try {
            for (Membresia otra : dao.obtenerPorCliente(seleccionada.getIdCliente())) {
                if (otra.getEstado() == EstadoMembresia.ACTIVA) {
                    Mensajes.error(lblMensaje, "El cliente ya tiene una membresía Activa. "
                            + "Márcala como vencida antes de activar otra.");
                    return;
                }
            }
            seleccionada.avanzarEstado();
            dao.actualizarEstado(seleccionada);
            recargar();
            Mensajes.exito(lblMensaje, "Membresía activada.");
        } catch (PersistenciaException | IllegalStateException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    /** Activa -> Vencida. */
    @FXML
    private void onVencer() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una membresía de la tabla.");
            return;
        }
        if (seleccionada.getEstado() != EstadoMembresia.ACTIVA) {
            Mensajes.error(lblMensaje, "Solo se puede marcar como vencida una membresía Activa.");
            return;
        }
        try {
            seleccionada.avanzarEstado();
            dao.actualizarEstado(seleccionada);
            recargar();
            Mensajes.exito(lblMensaje, "Membresía marcada como vencida.");
        } catch (PersistenciaException | IllegalStateException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una membresía de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            recargar();
            Mensajes.exito(lblMensaje, "Membresía eliminada correctamente.");
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    // =====================================================================
    // Apoyo
    // =====================================================================

    /** Crea una membresía Pendiente que dura un mes desde hoy. */
    private Membresia crearMembresia(String tipo, int idCliente) {
        LocalDate hoy = LocalDate.now();
        LocalDate termino = hoy.plusMonths(1);
        if (MembresiaPremium.TIPO.equals(tipo)) {
            return new MembresiaPremium(idCliente, hoy, termino, EstadoMembresia.PENDIENTE);
        }
        return new MembresiaBasica(idCliente, hoy, termino, EstadoMembresia.PENDIENTE);
    }

    private void actualizarDetalle(String tipo) {
        if (MembresiaBasica.TIPO.equals(tipo)) {
            lblDetalleTipo.setText(detalle(tipo, MembresiaBasica.DIAS_PERMITIDOS, MembresiaBasica.VALOR));
        } else if (MembresiaPremium.TIPO.equals(tipo)) {
            lblDetalleTipo.setText(detalle(tipo, MembresiaPremium.DIAS_PERMITIDOS, MembresiaPremium.VALOR));
        } else {
            lblDetalleTipo.setText("Selecciona un tipo de membresía para ver sus condiciones.");
        }
    }

    private String detalle(String tipo, int dias, int valor) {
        return String.format(LOCALE_CL, "Membresía %s: permite ir hasta %d días por semana. Valor: $%,d al mes.",
                tipo, dias, valor);
    }

}
