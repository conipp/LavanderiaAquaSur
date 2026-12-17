package org.example.et_lavanderia_aquasur_moralespavon.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {
    private static final String RUTA_ORDENES = "/org/example/et_lavanderia_aquasur_moralespavon/ordenes-view.fxml";
    private static final String RUTA_CLIENTES = "/org/example/et_lavanderia_aquasur_moralespavon/clientes-view.fxml";

    private static final String ESTILO_PESTANA_ACTIVA =
            "-fx-background-color: white; -fx-border-color: #bbc7ca; -fx-text-fill: #126b75; -fx-font-weight: bold;";
    private static final String ESTILO_PESTANA_INACTIVA =
            "-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: #24343e; -fx-font-weight: normal;";

    @FXML
    private Button btnTabOrdenes;

    @FXML
    private Button btnTabClientes;

    @FXML
    private Button btnRestablecer;

    @FXML
    private StackPane contenedorPrincipal;

    @FXML
    private Label lblBarraEstado;

    private OrdenesController ordenesController;
    private ClientesController clientesController;
    private String rutaActual = RUTA_ORDENES;
    private String mensajeActual = "Módulo de órdenes de servicio";

    @FXML
    public void initialize() {
        mostrarOrdenes();
    }

    @FXML
    private void mostrarOrdenes() {
        cargarVista(RUTA_ORDENES, "Módulo de órdenes de servicio");
        marcarPestanaActiva(btnTabOrdenes);
    }

    @FXML
    private void mostrarClientes() {
        cargarVista(RUTA_CLIENTES, "Módulo de clientes");
        marcarPestanaActiva(btnTabClientes);
    }

    @FXML
    private void restablecerDatos() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Recargar datos");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Desea recargar los datos desde la base de datos?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            cargarVista(rutaActual, mensajeActual);
            actualizarEstado("Datos recargados desde la base de datos");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Recargar datos",
                    "Los datos se han recargado correctamente.");
        }
    }

    private void cargarVista(String rutaFxml, String mensajeEstado) {
        rutaActual = rutaFxml;
        mensajeActual = mensajeEstado;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent vista = loader.load();
            contenedorPrincipal.getChildren().setAll(vista);
            Object controller = loader.getController();
            if (controller instanceof org.example.et_lavanderia_aquasur_moralespavon.controller.OrdenesController oc) {
                this.ordenesController = oc;
            } else if (controller instanceof ClientesController cc) {
                this.clientesController = cc;
            }

            actualizarEstado(mensajeEstado);
        } catch (IOException e) {
            actualizarEstado("Error al cargar vista");
            mostrarAlerta(Alert.AlertType.ERROR, "Lavandería Aquasur",
                    "No se pudo cargar la pantalla: " + e.getMessage());
        }
    }

    private void marcarPestanaActiva(Button activa) {
        btnTabOrdenes.setStyle(activa == btnTabOrdenes ? ESTILO_PESTANA_ACTIVA : ESTILO_PESTANA_INACTIVA);
        btnTabClientes.setStyle(activa == btnTabClientes ? ESTILO_PESTANA_ACTIVA : ESTILO_PESTANA_INACTIVA);
    }

    private void actualizarEstado(String mensaje) {
        if (lblBarraEstado != null) {
            lblBarraEstado.setText(mensaje);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

