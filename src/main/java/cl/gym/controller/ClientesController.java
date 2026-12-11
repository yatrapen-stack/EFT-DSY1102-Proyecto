package cl.gym.controller;

import cl.gym.dao.PersistenciaException;
import cl.gym.model.Cliente;
import cl.gym.model.ClienteDefinicion;
import cl.gym.model.ClienteMantencion;
import cl.gym.model.ClienteVolumen;
import cl.gym.model.EstadoMembresia;
import cl.gym.model.Membresia;
import cl.gym.repository.ClienteRepository;
import cl.gym.repository.ClienteRepositoryImpl;
import cl.gym.repository.MembresiaRepository;
import cl.gym.repository.MembresiaRepositoryImpl;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class ClientesController {

    private final ClienteRepository dao = new ClienteRepositoryImpl();
    private final MembresiaRepository membresiaDao = new MembresiaRepositoryImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // ----- Formulario -----
    @FXML private ComboBox<String> cbObjetivo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<String> cbSexo;
    @FXML private TextField txtAltura;
    @FXML private TextField txtPeso;
    @FXML private TextField txtDias;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // ----- Tabla -----
    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, Integer> colEdad;
    @FXML private TableColumn<Cliente, String> colSexo;
    @FXML private TableColumn<Cliente, String> colAltura;
    @FXML private TableColumn<Cliente, String> colPeso;
    @FXML private TableColumn<Cliente, String> colObjetivo;
    @FXML private TableColumn<Cliente, Integer> colDias;
    @FXML private TableColumn<Cliente, String> colCalorias;

    @FXML private Label lblMensaje;

    private Cliente clienteEnEdicion;

    @FXML
    private void initialize() {
        cbObjetivo.setItems(FXCollections.observableArrayList(
                ClienteDefinicion.OBJETIVO, ClienteMantencion.OBJETIVO, ClienteVolumen.OBJETIVO));
        cbSexo.setItems(FXCollections.observableArrayList(Cliente.MASCULINO, Cliente.FEMENINO));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdad()));
        colSexo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSexo()));
        colAltura.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(LOCALE_CL, "%.2f m", c.getValue().getAltura() / 100)));
        colPeso.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(LOCALE_CL, "%.1f kg", c.getValue().getPeso())));
        colObjetivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObjetivo()));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasEntrenamiento()));
        colCalorias.setCellValueFactory(c -> new SimpleStringProperty(formatearRango(c.getValue())));
        tabla.setPlaceholder(new Label("No hay clientes registrados en el gimnasio."));

        limpiarFormulario();
        cargarTabla();
    }

    // =====================================================================
    // Acciones de los botones
    // =====================================================================

    @FXML
    private void onRegistrar() {
        Cliente cliente;
        try {
            cliente = crearClienteDesdeFormulario();
        } catch (IllegalArgumentException e) {
            Mensajes.error(lblMensaje, e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion != null) {
                cliente.setId(clienteEnEdicion.getId());
            }

            if (clienteEnEdicion == null) {
                validarCapacidad();
                dao.insertar(cliente);   // guarda también las calorías calculadas
                cargarTabla();
                limpiarFormulario();
                Mensajes.exito(lblMensaje, describir(cliente) + " registrado correctamente. Calorías diarias: "
                        + formatearRango(cliente) + ".");
            } else {
                validarMembresiasVigentes(cliente);
                dao.actualizar(cliente);
                cargarTabla();
                limpiarFormulario();
                Mensajes.exito(lblMensaje, describir(cliente) + " actualizado correctamente. Calorías diarias: "
                        + formatearRango(cliente) + ".");
            }
        } catch (PersistenciaException | IllegalArgumentException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Mensajes.error(lblMensaje, "Selecciona un cliente de la tabla para editar.");
            return;
        }
        clienteEnEdicion = seleccionado;
        cbObjetivo.setValue(seleccionado.getObjetivo());
        txtNombre.setText(seleccionado.getNombre());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));
        cbSexo.setValue(seleccionado.getSexo());
        txtAltura.setText(String.format(LOCALE_CL, "%.2f", seleccionado.getAltura() / 100));
        txtPeso.setText(String.valueOf(seleccionado.getPeso()));
        txtDias.setText(String.valueOf(seleccionado.getDiasEntrenamiento()));
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        Mensajes.info(lblMensaje, "Editando a " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        Mensajes.info(lblMensaje, "Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Mensajes.error(lblMensaje, "Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());   // sus membresías se eliminan junto con él
            if (clienteEnEdicion != null && clienteEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            Mensajes.exito(lblMensaje, describir(seleccionado) + " eliminado correctamente, junto con sus membresías.");
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    // =====================================================================
    // Reglas de negocio
    // =====================================================================

    /** R3: el gimnasio acepta un máximo de clientes en total, sin importar su objetivo. */
    private void validarCapacidad() throws PersistenciaException {
        if (dao.obtenerTodos().size() >= Cliente.CAPACIDAD_MAXIMA_GIMNASIO) {
            throw new IllegalArgumentException("El gimnasio alcanzó su capacidad máxima de "
                    + Cliente.CAPACIDAD_MAXIMA_GIMNASIO + " clientes.");
        }
    }

    /** Los días de entrenamiento no pueden superar los que permite su membresía Pendiente o Activa. */
    private void validarMembresiasVigentes(Cliente cliente) throws PersistenciaException {
        for (Membresia m : membresiaDao.obtenerPorCliente(cliente.getId())) {
            if (m.getEstado() != EstadoMembresia.VENCIDA && !m.permiteDias(cliente.getDiasEntrenamiento())) {
                throw new IllegalArgumentException("El cliente tiene una membresía " + m.getTipo()
                        + " (" + m.getEstado() + ") que permite hasta " + m.getDiasPermitidos()
                        + " días por semana, y le estás asignando " + cliente.getDiasEntrenamiento() + ".");
            }
        }
    }

    // =====================================================================
    // Apoyo
    // =====================================================================

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            String causa = e.getCause() != null ? " Causa: " + e.getCause().getMessage() : "";
            Mensajes.error(lblMensaje, "Error al leer la información: " + e.getMessage() + causa);
        }
    }

    private Cliente crearClienteDesdeFormulario() {
        String objetivo = cbObjetivo.getValue();
        if (objetivo == null) {
            throw new IllegalArgumentException("Selecciona el objetivo del cliente.");
        }
        String sexo = cbSexo.getValue();
        if (sexo == null) {
            throw new IllegalArgumentException("Selecciona el sexo del cliente.");
        }
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad.getText(), "La edad debe ser un número entero.");
        double altura = leerDecimal(txtAltura.getText(), "La altura debe ser un número (por ejemplo 1,69 o 169).");
        if (altura <= 3) {
            altura = altura * 100;   // si la escribieron en metros (1,69) se pasa a centímetros
        }
        double peso = leerDecimal(txtPeso.getText(), "El peso debe ser un número (en kg).");
        int dias = leerEntero(txtDias.getText(), "Los días de entrenamiento deben ser un número entero entre 1 y 7.");

        if (ClienteDefinicion.OBJETIVO.equals(objetivo)) {
            return new ClienteDefinicion(nombre, edad, sexo, altura, peso, dias);
        }
        if (ClienteVolumen.OBJETIVO.equals(objetivo)) {
            return new ClienteVolumen(nombre, edad, sexo, altura, peso, dias);
        }
        return new ClienteMantencion(nombre, edad, sexo, altura, peso, dias);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Acepta coma o punto como separador decimal (175,5 ó 175.5). */
    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void limpiarFormulario() {
        clienteEnEdicion = null;
        cbObjetivo.setValue(null);
        txtNombre.clear();
        txtEdad.clear();
        cbSexo.setValue(null);
        txtAltura.clear();
        txtPeso.clear();
        txtDias.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }

    /** Ej.: "2.700 – 2.800 kcal" (o "2.700 kcal" si el mínimo y el máximo coinciden). */
    private String formatearRango(Cliente c) {
        int min = c.calcularCaloriasMinimas();
        int max = c.calcularCaloriasMaximas();
        if (min == max) {
            return String.format(LOCALE_CL, "%,d kcal", min);
        }
        return String.format(LOCALE_CL, "%,d – %,d kcal", min, max);
    }

    private String describir(Cliente cliente) {
        return cliente.getNombre() + " (" + cliente.getObjetivo() + ")";
    }
}

