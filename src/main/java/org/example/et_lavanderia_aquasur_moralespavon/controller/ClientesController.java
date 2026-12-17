package org.example.et_lavanderia_aquasur_moralespavon.controller;

import org.example.et_lavanderia_aquasur_moralespavon.model.Cliente;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.et_lavanderia_aquasur_moralespavon.model.Cliente;
import org.example.et_lavanderia_aquasur_moralespavon.repository.ClienteRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientesController {

    @FXML private Label lblTituloCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombres;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private Button btnGuardarCliente;
    @FXML private Button btnLimpiarCliente;
    @FXML private Label lblErrorCliente;

    @FXML private TextField txtBuscarCliente;
    @FXML private Button btnBuscarCliente;
    @FXML private Button btnLimpiarFiltrosCliente;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombres;
    @FXML private TableColumn<Cliente, String> colApellidos;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    @FXML private Label lblCantidadClientes;
    @FXML private Button btnModificarCliente;
    @FXML private Button btnEliminarCliente;

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private final List<Cliente> todosLosClientes = new ArrayList<>();
    private Cliente clienteSeleccionado;
    private final ClienteRepository clienteRepository = new ClienteRepository();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(cellData -> {
            String correo = cellData.getValue().getCorreo();
            return new SimpleStringProperty(correo != null ? correo : "");
        });

        tablaClientes.setItems(clientes);

        if (txtBuscarCliente != null) {
            txtBuscarCliente.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        }

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            clienteSeleccionado = newSel;
            boolean haySeleccion = (newSel != null);
            btnModificarCliente.setDisable(!haySeleccion);
            btnEliminarCliente.setDisable(!haySeleccion);

            if (haySeleccion) {
                btnGuardarCliente.setDisable(true);
                lblTituloCliente.setText("Editar cliente (" + newSel.getRut() + ")");
                txtRut.setText(newSel.getRut());
                txtRut.setDisable(true);
                txtNombres.setText(newSel.getNombres());
                txtApellidos.setText(newSel.getApellidos());
                txtTelefono.setText(newSel.getTelefono());
                txtCorreo.setText(newSel.getCorreo());
                ocultarError();
            }
        });

        btnModificarCliente.setDisable(true);
        btnEliminarCliente.setDisable(true);
        cargarClientesDesdeBD();
        actualizarResumen();
    }
    public void cargarClientesDesdeBD() {
        try {
            todosLosClientes.clear();
            todosLosClientes.addAll(clienteRepository.listarTodos());
            aplicarFiltros();
            ocultarError();
        } catch (SQLException | IOException e) {
            mostrarError("Error al cargar clientes desde la base de datos: " + e.getMessage());
        }
    }

    private void validarRut(String rut) {

        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException(
                    "El RUT es obligatorio"
            );
        }

        if (!rut.matches("[0-9]{7,8}-[0-9Kk]")) {
            throw new IllegalArgumentException(
                    "Formato de RUT inválido. Ejemplo: 12345678-K"
            );
        }
    }

    private void validarCorreo(String correo) {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo es obligatorio"
            );
        }

        if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Formato de correo inválido. Ejemplo: correo@gmail.com"
            );
        }
    }
    @FXML
    private void guardarCliente() {

        try {
            String rutIngresado = txtRut.getText() == null ? "" : txtRut.getText().toUpperCase();
            String correoIngresado = txtCorreo.getText() == null ? "" : txtCorreo.getText().strip();
            validarRut(rutIngresado);
            validarCorreo(correoIngresado);
            boolean rutDuplicado = todosLosClientes.stream()
                    .anyMatch(c -> c.getRut().equalsIgnoreCase(rutIngresado));

            if (rutDuplicado) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + rutIngresado);
            }

            Cliente nuevo = new Cliente(rutIngresado, txtNombres.getText(), txtApellidos.getText(), txtTelefono.getText(), correoIngresado);
            clienteRepository.registrar(nuevo);
            cargarClientesDesdeBD();
            limpiarCliente();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION, "Éxito", "Cliente registrado",
                    "Cliente " + nuevo.getNombres() + " " + nuevo.getApellidos() + " registrado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException | IOException e) {
            mostrarError(
                    "Error al guardar cliente en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void modificarCliente() {
        if (clienteSeleccionado == null) {
            return;
        }
        try {
            String nombres = txtNombres.getText();
            String apellidos = txtApellidos.getText();
            String telefono = txtTelefono.getText();
            String correo = txtCorreo.getText();

            validarCorreo(correo);
            Cliente clienteModificado = new Cliente(clienteSeleccionado.getRut(), nombres, apellidos, telefono, correo);
            clienteRepository.actualizar(clienteModificado);

            String rutModificado = clienteModificado.getRut();

            cargarClientesDesdeBD();
            limpiarCliente();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente modificado", "Se actualizaron los datos del cliente " + rutModificado + ".");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError(
                    "Error al actualizar cliente en la base de datos: "
                            + e.getMessage());
        }
    }

    @FXML
    private void eliminarCliente() {
        if (clienteSeleccionado == null) {
            return;
        }

        boolean confirmado = confirmarAccion(
                "Confirmar eliminación",
                "Eliminar cliente " + clienteSeleccionado.getRut(),
                "¿Desea eliminar a " + clienteSeleccionado.getNombres() + " " + clienteSeleccionado.getApellidos() + "?"
        );
        if (!confirmado) {
            return;
        }

        try {
            clienteRepository.eliminar(clienteSeleccionado);
            cargarClientesDesdeBD();
            limpiarCliente();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente eliminado",
                    "El cliente fue eliminado de la lista.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }catch (SQLException e){
            mostrarError("Error al eliminar cliente en la base de datos: "+ e.getMessage());
        }
    }

    @FXML
    private void limpiarCliente() {
        btnGuardarCliente.setDisable(false);
        lblTituloCliente.setText("Nuevo cliente");
        clienteSeleccionado = null;
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombres.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tablaClientes.getSelectionModel().clearSelection();
        ocultarError();
    }

    @FXML
    private void buscarClientes() {
        aplicarFiltros();
    }

    @FXML
    private void limpiarFiltrosCliente() {
        txtBuscarCliente.clear();
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String texto = (txtBuscarCliente != null && txtBuscarCliente.getText() != null)
                ? txtBuscarCliente.getText().trim().toLowerCase()
                : "";

        List<Cliente> filtrados = new ArrayList<>();
        for (Cliente c : todosLosClientes) {
            boolean coincide = texto.isBlank()
                    || c.getRut().toLowerCase().contains(texto)
                    || c.getNombres().toLowerCase().contains(texto)
                    || c.getApellidos().toLowerCase().contains(texto);

            if (coincide) {
                filtrados.add(c);
            }
        }

        clientes.setAll(filtrados);
        actualizarResumen();
    }

    public List<Cliente> getTodosLosClientes() {
        return todosLosClientes;
    }

    private boolean confirmarAccion(String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private void actualizarResumen() {
        lblCantidadClientes.setText(clientes.size() + " clientes visualizados");
    }

    private void mostrarError(String mensaje) {
        lblErrorCliente.setText(mensaje);
        lblErrorCliente.setVisible(true);
        lblErrorCliente.setManaged(true);
    }

    private void ocultarError() {
        lblErrorCliente.setText("");
        lblErrorCliente.setVisible(false);
        lblErrorCliente.setManaged(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

