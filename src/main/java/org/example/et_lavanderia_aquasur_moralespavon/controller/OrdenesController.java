package org.example.et_lavanderia_aquasur_moralespavon.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import org.example.et_lavanderia_aquasur_moralespavon.controller.OrdenFormController;
import org.example.et_lavanderia_aquasur_moralespavon.model.*;
import org.example.et_lavanderia_aquasur_moralespavon.repository.ClienteRepository;
import org.example.et_lavanderia_aquasur_moralespavon.repository.OrdenRepository;
import org.example.et_lavanderia_aquasur_moralespavon.model.Orden;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class OrdenesController {
    @FXML private Label lblDetalleTitulo;
    @FXML private Label lblDetCodigo;
    @FXML private Label lblDetCliente;
    @FXML private Label lblDetFecha;
    @FXML private Label lblDetTipo;
    @FXML private Label lblDetDatos;
    @FXML private Label lblDetModalidad;
    @FXML private Label lblDetEstado;
    @FXML private Label lblValorBase;
    @FXML private Label lblDescuento;
    @FXML private Label lblRecargo;
    @FXML private Label lblValorFinal;
    @FXML private Label lblErrorOrden;

    @FXML private TextField txtBuscarOrden;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Button btnBuscarOrden;
    @FXML private Button btnLimpiarFiltrosOrden;

    @FXML private TableView<Orden> tablaOrdenes;
    @FXML private TableColumn<Orden, String> colCodigo;
    @FXML private TableColumn<Orden, String> colCliente;
    @FXML private TableColumn<Orden, LocalDate> colFecha;
    @FXML private TableColumn<Orden, String> colServicio;
    @FXML private TableColumn<Orden, String> colModalidad;
    @FXML private TableColumn<Orden, String> colEstado;
    @FXML private TableColumn<Orden, String> colValorFinal;

    @FXML private Label lblCantidadOrdenes;
    @FXML private Label lblTotalOrdenes;
    @FXML private Button btnModificarOrden;
    @FXML private Button btnEliminarOrden;
    @FXML private Button btnMarcarEntregada;

    private final NumberFormat formatoMonto = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private ObservableList<Orden> ordenes = FXCollections.observableArrayList();
    private List<Orden> todasLasOrdenes = new ArrayList<>();
    private final OrdenRepository ordenRepository = new OrdenRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private Orden ordenSeleccionada;

    @FXML
    public void initialize(){
        cmbFiltroEstado.getSelectionModel().selectFirst();

        txtBuscarOrden.textProperty().addListener((obs, oldVal, newVal)-> aplicarFiltros());
        cmbFiltroEstado.setOnAction(e->aplicarFiltros());


        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));

        colCliente.setCellValueFactory(cellData ->{
            Cliente cliente = cellData.getValue().getCliente();
            String texto = (cliente != null) ? cliente.toString() : "";
            return new SimpleStringProperty(texto);
        });

        colServicio.setCellValueFactory(cellData ->{
            Servicio servicio = cellData.getValue().getServicio();
            if (servicio instanceof LavadoPeso lavado){
                return new SimpleStringProperty("Lavado por peso " + lavado.getPeso()+ " kg");
            }else if (servicio instanceof LavadoSeco lavado){
                return new SimpleStringProperty("Lavado en seco " + lavado.getCantidad() + " x " + lavado.getCategoria());
            }
            return new SimpleStringProperty("");
        });

        colModalidad.setCellValueFactory(cellData ->
                new SimpleStringProperty(textoModalidad(cellData.getValue().getServicio().getModalidad()))
        );

        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEstado().name())
        );

        colValorFinal.setCellValueFactory(cellData -> {
            long valor = Math.round(cellData.getValue().getServicio().calcularValorFinal());
            return new SimpleStringProperty("$" + formatoMonto.format(valor));
        });

        tablaOrdenes.setItems(ordenes);

        // Al seleccionar una orden: habilitar acciones según su estado y mostrar el detalle
        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            ordenSeleccionada = newSel;
            boolean haySeleccion = newSel != null;
            boolean yaEntregada = haySeleccion && newSel.getEstado() == EstadoOrden.ENTREGADA;

            btnModificarOrden.setDisable(!haySeleccion || yaEntregada);
            btnEliminarOrden.setDisable(!haySeleccion || yaEntregada);
            btnMarcarEntregada.setDisable(!haySeleccion || yaEntregada);

            if (haySeleccion) {
                mostrarDetalle(newSel);
            } else {
                limpiarDetalle();
            }
        });

        btnModificarOrden.setDisable(true);
        btnEliminarOrden.setDisable(true);
        btnMarcarEntregada.setDisable(true);

        cargarOrdenesDesdeBD();
        limpiarDetalle();
        actualizarResumen();
    }

    public void cargarOrdenesDesdeBD() {
        try {
            List<Orden> datos = ordenRepository.listarTodas();
            todasLasOrdenes.clear();
            todasLasOrdenes.addAll(datos);
            aplicarFiltros();
        } catch (SQLException | IOException e) {
            mostrarError("Error al cargar órdenes: " + e.getMessage());
        }
    }

    private void mostrarDetalle(Orden orden) {
        ocultarError();
        Servicio servicio = orden.getServicio();

        lblDetalleTitulo.setText("Detalle de la orden " + orden.getCodigo());
        lblDetCodigo.setText(orden.getCodigo());
        lblDetCliente.setText(orden.getCliente().toString());
        lblDetFecha.setText(orden.getFechaIngreso().toString());
        lblDetModalidad.setText(textoModalidad(servicio.getModalidad()));
        lblDetEstado.setText(orden.getEstado().name());

        if (servicio instanceof LavadoPeso lavado) {
            lblDetTipo.setText("Lavado por peso");
            lblDetDatos.setText(lavado.getPeso() + " kg (tarifa $3.500 por kg)");
        } else if (servicio instanceof LavadoSeco lavado) {
            lblDetTipo.setText("Lavado en seco");
            lblDetDatos.setText(lavado.getCantidad() + " x " + lavado.getCategoria());
        }

        lblValorBase.setText("$" + formatoMonto.format(Math.round(servicio.calcularValorBase())));
        lblDescuento.setText("- $" + formatoMonto.format(Math.round(servicio.calcularDescuento())));
        lblRecargo.setText("+ $" + formatoMonto.format(Math.round(servicio.calcularRecargo())));
        lblValorFinal.setText("$" + formatoMonto.format(Math.round(servicio.calcularValorFinal())));
    }

    private void limpiarDetalle() {
        lblDetalleTitulo.setText("Detalle de la orden");
        lblDetCodigo.setText("—");
        lblDetCliente.setText("—");
        lblDetFecha.setText("—");
        lblDetTipo.setText("—");
        lblDetDatos.setText("—");
        lblDetModalidad.setText("—");
        lblDetEstado.setText("—");
        lblValorBase.setText("—");
        lblDescuento.setText("—");
        lblRecargo.setText("—");
        lblValorFinal.setText("—");
    }

    private String textoModalidad(ModalidadAtencion modalidad) {
        return modalidad == ModalidadAtencion.EXPRESS ? "Exprés" : "Normal";
    }

    @FXML
    private void buscarOrdenes(){
        aplicarFiltros();
    }

    @FXML
    private void limpiarFiltrosOrden() {
        txtBuscarOrden.clear();
        cmbFiltroEstado.getSelectionModel().selectFirst();
        aplicarFiltros();
    }

    private void aplicarFiltros(){
        String texto = txtBuscarOrden.getText() == null ? "" : txtBuscarOrden.getText().trim().toLowerCase();
        String estadoFiltro = cmbFiltroEstado.getValue();

        List<Orden> filtradas = new ArrayList<>();
        for (Orden o : todasLasOrdenes){
            boolean coincideTexto = texto.isBlank() || o.getCodigo().toLowerCase().contains(texto)
                    || o.getCliente().getNombres().toLowerCase().contains(texto)
                    || o.getCliente().getApellidos().toLowerCase().contains(texto);

            boolean coincideEstado = estadoFiltro == null || "Todos".equalsIgnoreCase(estadoFiltro)
                    || o.getEstado().name().equalsIgnoreCase(estadoFiltro);

            if(coincideTexto && coincideEstado){
                filtradas.add(o);
            }
        }

        ordenes.setAll(filtradas);
        actualizarResumen();
    }

    @FXML
    private void abrirNuevaOrden() {
        abrirFormularioSecundario(null);
    }

    @FXML
    private void modificarOrden() {
        if (ordenSeleccionada == null) return;
        if (ordenSeleccionada.getEstado() == EstadoOrden.ENTREGADA) {
            mostrarError("No se puede modificar una orden entregada.");
            return;
        }
        abrirFormularioSecundario(ordenSeleccionada);
    }

    private void abrirFormularioSecundario(Orden original) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/et_lavanderia_aquasur_moralespavon/orden-form-view.fxml"));
            Parent contenido = loader.load();
            OrdenFormController formulario = loader.getController();
            formulario.configurar(clienteRepository.listarTodos(), original);

            Dialog<Orden> dialogo = new Dialog<>();
            dialogo.initOwner(tablaOrdenes.getScene().getWindow());
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.setTitle(original == null ? "Registrar nueva orden" : "Modificar orden " + original.getCodigo());
            dialogo.setHeaderText(original == null ? "Ingrese los datos del servicio" : "Modifique los datos permitidos del servicio");
            dialogo.getDialogPane().setContent(contenido);
            dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            AtomicReference<Orden> resultado = new AtomicReference<>();
            Button botonAceptar = (Button) dialogo.getDialogPane().lookupButton(ButtonType.OK);
            botonAceptar.addEventFilter(ActionEvent.ACTION, evento -> {
                try {
                    resultado.set(formulario.construirOrden(original));
                } catch (IllegalArgumentException | IllegalStateException e) {
                    formulario.mostrarError(e.getMessage());
                    evento.consume();
                }
            });
            dialogo.setResultConverter(tipo -> tipo == ButtonType.OK ? resultado.get() : null);

            Optional<Orden> respuesta = dialogo.showAndWait();
            if (respuesta.isEmpty()) return;

            Orden orden = respuesta.get();
            if (original == null) {
                ordenRepository.registrar(orden);
            } else {
                ordenRepository.actualizar(orden);
            }

            tablaOrdenes.getSelectionModel().clearSelection();
            cargarOrdenesDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito",
                    original == null ? "Orden registrada" : "Orden modificada",
                    original == null ? "La orden " + orden.getCodigo() + " fue registrada correctamente."
                            : "La orden " + orden.getCodigo() + " fue modificada correctamente.");
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de órdenes: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos al guardar la orden: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarOrden(){
        if (ordenSeleccionada == null){
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar orden " + ordenSeleccionada.getCodigo());
        confirmacion.setContentText("¿Desea eliminar esta orden?");
        Optional<ButtonType> resp = confirmacion.showAndWait();

        if (resp.isEmpty() || resp.get() != ButtonType.OK) {
            return;
        }

        try {
            ordenRepository.eliminar(ordenSeleccionada);
            tablaOrdenes.getSelectionModel().clearSelection();
            cargarOrdenesDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden eliminada",
                    "La orden fue eliminada correctamente");
        } catch (SQLException e) {
            mostrarError("Error de base de datos al eliminar orden: " + e.getMessage());
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void marcarEntregada(){
        if(ordenSeleccionada == null){
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar entrega");
        confirmacion.setHeaderText("Marcar orden " + ordenSeleccionada.getCodigo() + " como ENTREGADA");
        confirmacion.setContentText("Esta acción es irreversible.");
        Optional<ButtonType> resp = confirmacion.showAndWait();

        if (resp.isEmpty() || resp.get() != ButtonType.OK) {
            return;
        }

        try {
            Orden ordenParaEntregar = new Orden(
                    ordenSeleccionada.getCodigo(),
                    ordenSeleccionada.getCliente(),
                    ordenSeleccionada.getFechaIngreso(),
                    ordenSeleccionada.getServicio(),
                    ordenSeleccionada.getEstado()
            );

            ordenParaEntregar.ordenEntregada();
            ordenRepository.actualizar(ordenParaEntregar);

            String codigoEntregado = ordenParaEntregar.getCodigo();

            tablaOrdenes.getSelectionModel().clearSelection();
            cargarOrdenesDesdeBD();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden entregada",
                    "La orden " + codigoEntregado + " ahora está ENTREGADA");

        } catch (SQLException e){
            tablaOrdenes.getSelectionModel().clearSelection();
            cargarOrdenesDesdeBD();
            mostrarError("Error de base de datos al entregar orden: " + e.getMessage());
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarResumen(){
        lblCantidadOrdenes.setText(ordenes.size() + " órdenes visualizadas");
        long total = 0;

        for (Orden o : ordenes){
            total += Math.round(o.getServicio().calcularValorFinal());
        }

        lblTotalOrdenes.setText("$" + formatoMonto.format(total));
    }

    private void mostrarError(String mensaje){
        lblErrorOrden.setText(mensaje);
        lblErrorOrden.setVisible(true);
        lblErrorOrden.setManaged(true);
    }

    private void ocultarError() {
        lblErrorOrden.setText("");
        lblErrorOrden.setVisible(false);
        lblErrorOrden.setManaged(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
