package org.example.et_lavanderia_aquasur_moralespavon.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.et_lavanderia_aquasur_moralespavon.model.*;

import java.time.LocalDate;
import java.util.List;

public class OrdenFormController {
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtFecha;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private ComboBox<ModalidadAtencion> cmbModalidad;
    @FXML private VBox boxPeso;
    @FXML private TextField txtPeso;
    @FXML private VBox boxSeco;
    @FXML private ComboBox<CategoriaPrenda> cmbCategoria;
    @FXML private TextField txtCantidad;
    @FXML private Label lblError;

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList("Lavado por peso", "Lavado en seco"));
        cmbModalidad.setItems(FXCollections.observableArrayList(ModalidadAtencion.values()));
        cmbCategoria.setItems(FXCollections.observableArrayList(CategoriaPrenda.values()));
        cmbTipoServicio.getSelectionModel().selectFirst();
        cmbModalidad.getSelectionModel().selectFirst();
        cmbCategoria.getSelectionModel().selectFirst();
        cmbTipoServicio.setOnAction(event -> actualizarTipoServicio());
        actualizarTipoServicio();
    }

    public void configurar(List<Cliente> clientes, Orden orden) {
        cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        txtFecha.setText(orden == null ? LocalDate.now().toString() : orden.getFechaIngreso().toString());
        if (orden == null) return;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cmbCliente.setValue(orden.getCliente());
        cmbCliente.setDisable(true);
        txtFecha.setDisable(true);
        cmbModalidad.setValue(orden.getServicio().getModalidad());
        cmbTipoServicio.setDisable(true);

        if (orden.getServicio() instanceof LavadoPeso peso) {
            cmbTipoServicio.setValue("Lavado por peso");
            txtPeso.setText(String.valueOf(peso.getPeso()));
        } else if (orden.getServicio() instanceof LavadoSeco seco) {
            cmbTipoServicio.setValue("Lavado en seco");
            cmbCategoria.setValue(seco.getCategoria());
            txtCantidad.setText(String.valueOf(seco.getCantidad()));
        }
        actualizarTipoServicio();
    }

    public Orden construirOrden(Orden original) {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().strip();
            Cliente cliente = cmbCliente.getValue();
            if (codigo.isBlank()) throw new IllegalArgumentException("El código de la orden es obligatorio.");
            if (cliente == null) throw new IllegalArgumentException("Debe seleccionar un cliente.");
            if (cmbModalidad.getValue() == null) throw new IllegalArgumentException("Debe seleccionar una modalidad.");

            Servicio servicio;
            if ("Lavado por peso".equals(cmbTipoServicio.getValue())) {
                servicio = new LavadoPeso(cmbModalidad.getValue(), parsearPeso(txtPeso.getText()));
            } else if ("Lavado en seco".equals(cmbTipoServicio.getValue())) {
                if (txtCantidad.getText() == null || txtCantidad.getText().isBlank()) {
                    throw new IllegalArgumentException("Ingrese la cantidad de prendas.");
                }
                int cantidad = Integer.parseInt(txtCantidad.getText().strip());
                servicio = new LavadoSeco(cmbModalidad.getValue(), cmbCategoria.getValue(), cantidad);
            } else {
                throw new IllegalArgumentException("Debe seleccionar un tipo de servicio.");
            }

            if (original == null) return new Orden(codigo, cliente, servicio);
            if (original.getEstado() == EstadoOrden.ENTREGADA) throw new IllegalStateException("No se puede modificar una orden entregada.");
            return new Orden(original.getCodigo(), original.getCliente(), original.getFechaIngreso(), servicio, original.getEstado());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero válido.");
        }
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private double parsearPeso(String texto) {
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException("Ingrese el peso en kilogramos.");
        try {
            double peso = Double.parseDouble(texto.strip().replace(',', '.'));
            if (!Double.isFinite(peso) || peso < 1.0) throw new IllegalArgumentException("El peso debe ser igual o superior a 1 kg.");
            return peso;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El peso debe ser un número válido. Ejemplo: 4,5.");
        }
    }

    private void actualizarTipoServicio() {
        boolean esPeso = "Lavado por peso".equals(cmbTipoServicio.getValue());
        boxPeso.setVisible(esPeso);
        boxPeso.setManaged(esPeso);
        boxSeco.setVisible(!esPeso);
        boxSeco.setManaged(!esPeso);
    }
}