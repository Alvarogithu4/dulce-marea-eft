package cl.duoc.dulcemarea.controller;

import cl.duoc.dulcemarea.App;
import cl.duoc.dulcemarea.model.Cliente;
import cl.duoc.dulcemarea.model.Decorable;
import cl.duoc.dulcemarea.model.Pedido;
import cl.duoc.dulcemarea.model.ReglaNegocioException;
import cl.duoc.dulcemarea.repository.ClienteRepository;
import cl.duoc.dulcemarea.repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal de Pastelería Dulce Marea.
 * Interactúa únicamente con PedidoRepository y ClienteRepository.
 */
public class MainController {

    private static final String OPCION_TODOS = "Todos";
    private static final NumberFormat FORMATO_CLP = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private Button btnRegistrar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMostrando;

    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colFechaEntrega;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colDecoracion;
    @FXML private TableColumn<Pedido, String> colPrecio;

    @FXML private TextField txtDescuento;
    @FXML private Label lblCotizacion;
    @FXML private Label lblDetalleCliente;
    @FXML private Label lblMensaje;

    public MainController(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    @FXML
    public void initialize() {
        configurarFiltros();
        configurarTabla();
        configurarListeners();
        cargarPedidos();
    }

    private void configurarFiltros() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                OPCION_TODOS, "Torta", "Caja de cupcakes", "Mesa de dulces"
        ));
        cbFiltroTipo.getSelectionModel().selectFirst();

        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                OPCION_TODOS, "Recibido", "En preparación", "Listo para retiro", "Entregado"
        ));
        cbFiltroEstado.getSelectionModel().selectFirst();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCliente().toString()));
        colFechaEntrega.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getFechaEntregaFormateada()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreEstado()));
        colDecoracion.setCellValueFactory(dato -> {
            Pedido pedido = dato.getValue();
            String detalle = (pedido instanceof Decorable decorable)
                    ? decorable.obtenerDetalleDecoracion()
                    : "No aplica";
            return new SimpleStringProperty(detalle);
        });
        colPrecio.setCellValueFactory(dato ->
                new SimpleStringProperty(formatearMoneda(dato.getValue().calcularPrecioTotal())));

        tablaPedidos.setPlaceholder(new Label("No hay pedidos que coincidan con el criterio actual."));

        // Estilo visual diferenciado según el estado del pedido
        tablaPedidos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Pedido item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-recibido", "fila-preparacion", "fila-listo", "fila-entregado");
                if (!empty && item != null) {
                    switch (item.getEstado()) {
                        case Pedido.ESTADO_RECIBIDO -> getStyleClass().add("fila-recibido");
                        case Pedido.ESTADO_EN_PREPARACION -> getStyleClass().add("fila-preparacion");
                        case Pedido.ESTADO_LISTO_RETIRO -> getStyleClass().add("fila-listo");
                        case Pedido.ESTADO_ENTREGADO -> getStyleClass().add("fila-entregado");
                        default -> { }
                    }
                }
            }
        });

        pedidosFiltrados = new FilteredList<>(pedidos, p -> true);
        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(pedidosOrdenados);
    }

    private void configurarListeners() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            actualizarEstadoBotones(seleccionado);
            actualizarCotizacionYDetalleCliente(seleccionado);
        });

        txtDescuento.textProperty().addListener((obs, anterior, nuevo) ->
                actualizarCotizacionYDetalleCliente(tablaPedidos.getSelectionModel().getSelectedItem()));

        actualizarEstadoBotones(null);
    }

    private void cargarPedidos() {
        try {
            List<Pedido> lista = pedidoRepository.obtenerTodos();
            pedidos.setAll(lista);
            aplicarFiltros();
            actualizarIndicadores();
            actualizarCotizacionYDetalleCliente(tablaPedidos.getSelectionModel().getSelectedItem());
            mostrarMensaje("Datos cargados desde MySQL (" + lista.size() + " pedidos).", "mensaje-info");
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar pedidos desde la base de datos: " + e.getMessage(), "mensaje-error");
        }
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();
        String estadoSeleccionado = cbFiltroEstado.getValue();

        pedidosFiltrados.setPredicate(pedido -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || OPCION_TODOS.equals(tipoSeleccionado)
                    || pedido.getTipo().equals(tipoSeleccionado);

            boolean coincideEstado = estadoSeleccionado == null
                    || OPCION_TODOS.equals(estadoSeleccionado)
                    || pedido.getNombreEstado().equals(estadoSeleccionado);

            if (!coincideTipo || !coincideEstado) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return pedido.getCodigo().toLowerCase().contains(texto)
                    || pedido.getDescripcion().toLowerCase().contains(texto)
                    || pedido.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || pedido.getCliente().getRut().toLowerCase().contains(texto);
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int totalPedidos = pedidos.size();
        int sumaPrecios = 0;
        for (Pedido pedido : pedidos) {
            sumaPrecios += pedido.calcularPrecioTotal();
        }
        lblCantidad.setText("Pedidos registrados: " + totalPedidos);
        lblTotal.setText("Total estimado: " + formatearMoneda(sumaPrecios));
        lblMostrando.setText("Mostrando " + pedidosFiltrados.size() + " de " + totalPedidos);
    }

    private void actualizarEstadoBotones(Pedido seleccionado) {
        boolean haySeleccion = seleccionado != null;
        btnEditar.setDisable(!haySeleccion);
        // Solo se puede avanzar si hay un pedido seleccionado y todavía no está Entregado
        boolean puedeAvanzar = haySeleccion && seleccionado.getEstado() < Pedido.ESTADO_ENTREGADO;
        btnAvanzar.setDisable(!puedeAvanzar);
        btnEliminar.setDisable(!haySeleccion);
    }

    private void actualizarCotizacionYDetalleCliente(Pedido seleccionado) {
        if (seleccionado == null) {
            lblCotizacion.setText("Selecciona un pedido de la tabla para cotizar con descuento.");
            lblDetalleCliente.setText("");
            return;
        }

        Cliente cliente = seleccionado.getCliente();
        lblDetalleCliente.setText(
                "Cliente seleccionado: " + cliente.getNombreCompleto() + " (RUT " + cliente.getRut()
                        + ", Tel: " + cliente.getTelefono() + ") — Pedidos: "
                        + cliente.getCantidadPedidos() + " de " + Cliente.MAX_PEDIDOS
                        + " permitidos (Regla R2) | Total acumulado del cliente: "
                        + formatearMoneda(cliente.calcularTotalPedidos())
                        + " | Descripción: " + seleccionado.getDescripcion()
        );

        String textoDesc = (txtDescuento.getText() == null) ? "" : txtDescuento.getText().trim();
        if (textoDesc.isEmpty()) {
            lblCotizacion.setText("Precio base de " + seleccionado.getCodigo() + ": "
                    + formatearMoneda(seleccionado.calcularPrecioTotal())
                    + " (ingresa un % para calcular descuento).");
            return;
        }

        try {
            double porcentaje = Double.parseDouble(textoDesc.replace(",", "."));
            int precioBase = seleccionado.calcularPrecioTotal();
            int precioFinal = seleccionado.calcularPrecioTotal(porcentaje); // sobrecarga con descuento
            int ahorro = precioBase - precioFinal;
            lblCotizacion.setText(
                    "Cotización para " + seleccionado.getCodigo() + " con "
                            + porcentaje + "% de descuento: " + formatearMoneda(precioFinal)
                            + " (base " + formatearMoneda(precioBase)
                            + ", ahorro de " + formatearMoneda(ahorro) + ")."
            );
        } catch (NumberFormatException e) {
            lblCotizacion.setText("Ingresa un porcentaje numérico válido (entre 0 y 100).");
        } catch (IllegalArgumentException e) {
            lblCotizacion.setText(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un pedido para editar.", "mensaje-info");
            return;
        }
        abrirFormulario(seleccionado);
    }

    /**
     * Evento del botón "Avanzar estado": pasa el pedido seleccionado al estado siguiente (C6)
     * con un solo clic, previa confirmación.
     */
    @FXML
    private void onAvanzarEstado() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un pedido para avanzar su estado.", "mensaje-info");
            return;
        }
        if (seleccionado.getEstado() == Pedido.ESTADO_ENTREGADO) {
            mostrarMensaje("El pedido " + seleccionado.getCodigo() + " ya está Entregado.", "mensaje-info");
            return;
        }

        String estadoActual = seleccionado.getNombreEstado();
        String estadoSiguiente = Pedido.nombreEstadoDe(seleccionado.getEstado() + 1);

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Avanzar estado");
        confirmacion.setHeaderText("¿Avanzar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(estadoActual + "  →  " + estadoSiguiente);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            boolean actualizado = pedidoRepository.avanzarEstado(seleccionado);
            if (actualizado) {
                String codigo = seleccionado.getCodigo();
                cargarPedidos();
                seleccionarPedidoPorCodigo(codigo);
                mostrarMensaje("Pedido " + codigo + " pasó de \"" + estadoActual + "\" a \""
                        + estadoSiguiente + "\".", "mensaje-exito");
            } else {
                mostrarMensaje("No se encontró el pedido en la base de datos; no se cambió el estado.",
                        "mensaje-error");
            }
        } catch (ReglaNegocioException e) {
            mostrarMensaje(e.getMessage(), "mensaje-error");
        } catch (SQLException e) {
            mostrarMensaje("Error al cambiar el estado: " + e.getMessage(), "mensaje-error");
        }
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un pedido para eliminar.", "mensaje-info");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Tipo: " + seleccionado.getTipo()
                + "\nCliente: " + seleccionado.getCliente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            boolean eliminado = pedidoRepository.eliminar(seleccionado.getId());
            if (eliminado) {
                cargarPedidos();
                mostrarMensaje("Pedido " + seleccionado.getCodigo() + " eliminado correctamente.", "mensaje-exito");
            } else {
                mostrarMensaje("No se encontró el pedido en la base de datos; no se eliminó ningún registro.",
                        "mensaje-error");
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar el pedido: " + e.getMessage(), "mensaje-error");
        }
    }

    private void abrirFormulario(Pedido pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/pedido-form-view.fxml"));
            FormularioController formController =
                    new FormularioController(pedidoRepository, clienteRepository, pedidoAEditar);
            loader.setControllerFactory(tipo -> formController);

            Stage dialogo = new Stage();
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.initOwner(tablaPedidos.getScene().getWindow());
            dialogo.setTitle(pedidoAEditar == null
                    ? "Registrar nuevo pedido — Dulce Marea"
                    : "Editar pedido " + pedidoAEditar.getCodigo() + " — Dulce Marea");
            dialogo.setScene(new Scene(loader.load()));
            dialogo.setResizable(false);
            dialogo.showAndWait();

            if (formController.fueGuardado()) {
                Pedido guardado = formController.getPedidoResultante();
                cargarPedidos();
                seleccionarPedidoPorCodigo(guardado.getCodigo());
                String accion = (pedidoAEditar == null) ? "registrado" : "actualizado";
                mostrarMensaje("Pedido " + guardado.getCodigo() + " " + accion + " correctamente.", "mensaje-exito");
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario de pedido: " + e.getMessage(), "mensaje-error");
        }
    }

    private void seleccionarPedidoPorCodigo(String codigo) {
        for (Pedido p : tablaPedidos.getItems()) {
            if (p.getCodigo().equals(codigo)) {
                tablaPedidos.getSelectionModel().select(p);
                tablaPedidos.scrollTo(p);
                break;
            }
        }
    }

    private void mostrarMensaje(String texto, String claseEstilo) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje", "mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().addAll("mensaje", claseEstilo);
    }

    public static String formatearMoneda(int monto) {
        return "$" + FORMATO_CLP.format(monto);
    }
}
