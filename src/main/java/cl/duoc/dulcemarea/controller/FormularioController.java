package cl.duoc.dulcemarea.controller;

import cl.duoc.dulcemarea.model.CajaCupcakes;
import cl.duoc.dulcemarea.model.Cliente;
import cl.duoc.dulcemarea.model.MesaDulces;
import cl.duoc.dulcemarea.model.Pedido;
import cl.duoc.dulcemarea.model.ReglaNegocioException;
import cl.duoc.dulcemarea.model.Torta;
import cl.duoc.dulcemarea.repository.ClienteRepository;
import cl.duoc.dulcemarea.repository.PedidoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de la vista secundaria para registrar o editar un pedido.
 * Valida todos los datos antes de persistir, soporta alta rápida de cliente
 * y transfiere el resultado al controlador principal.
 */
public class FormularioController {

    private static final String TIPO_TORTA = "Torta";
    private static final String TIPO_CUPCAKES = "Caja de cupcakes";
    private static final String TIPO_MESA = "Mesa de dulces";

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final Pedido pedidoOriginal;

    private boolean guardado = false;
    private Pedido pedidoResultante;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private DatePicker dpFechaEntrega;
    @FXML private TextField txtInvitados;
    @FXML private ComboBox<String> cbEstado;

    @FXML private GridPane panelTorta;
    @FXML private ComboBox<String> cbTamano;
    @FXML private TextField txtPisos;
    @FXML private TextField txtMensajeTorta;

    @FXML private GridPane panelCupcakes;
    @FXML private TextField txtUnidades;
    @FXML private ComboBox<String> cbCobertura;

    @FXML private GridPane panelMesaDulces;
    @FXML private TextField txtVariedades;
    @FXML private ComboBox<String> cbMontaje;

    @FXML private Label lblPrecioEstimado;
    @FXML private Label lblDecoracionPreview;

    @FXML private CheckBox chkNuevoCliente;
    @FXML private GridPane panelClienteExistente;
    @FXML private ComboBox<Cliente> cbCliente;

    @FXML private GridPane panelClienteNuevo;
    @FXML private TextField txtRutNuevo;
    @FXML private TextField txtNombreNuevo;
    @FXML private TextField txtTelefonoNuevo;

    @FXML private Label lblErrorFormulario;
    @FXML private Button btnGuardar;

    public FormularioController(PedidoRepository pedidoRepository,
                                ClienteRepository clienteRepository,
                                Pedido pedidoOriginal) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoOriginal = pedidoOriginal;
    }

    @FXML
    public void initialize() {
        configurarSelectorFecha();
        inicializarCombos();
        cargarClientes();
        configurarEventos();

        if (pedidoOriginal != null) {
            cargarDatosParaEdicion();
        } else {
            configurarModoRegistro();
        }
        actualizarVistaPreviaPrecio();
    }

    /**
     * El DatePicker muestra la fecha con el formato dd/MM/yyyy del caso.
     * No es editable a mano: la fecha se elige en el calendario, así no hay errores de formato.
     */
    private void configurarSelectorFecha() {
        dpFechaEntrega.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate fecha) {
                if (fecha == null) {
                    return "";
                }
                return fecha.format(Pedido.FORMATO_FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.trim().isEmpty()) {
                    return null;
                }
                return LocalDate.parse(texto.trim(), Pedido.FORMATO_FECHA);
            }
        });
    }

    private void inicializarCombos() {
        cbTipo.setItems(FXCollections.observableArrayList(TIPO_TORTA, TIPO_CUPCAKES, TIPO_MESA));
        cbEstado.setItems(FXCollections.observableArrayList(Pedido.NOMBRES_ESTADOS));
        cbTamano.setItems(FXCollections.observableArrayList(Torta.TAMANOS));
        cbCobertura.setItems(FXCollections.observableArrayList(CajaCupcakes.COBERTURAS));
        cbMontaje.setItems(FXCollections.observableArrayList(MesaDulces.MONTAJES));

        cbTipo.getSelectionModel().selectFirst();
        cbEstado.getSelectionModel().selectFirst();
        cbTamano.getSelectionModel().selectFirst();
        cbCobertura.getSelectionModel().selectFirst();
        cbMontaje.getSelectionModel().selectFirst();
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteRepository.obtenerTodos();
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty()) {
                cbCliente.getSelectionModel().selectFirst();
            } else {
                chkNuevoCliente.setSelected(true);
                alternarPanelCliente(true);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los clientes desde MySQL: " + e.getMessage());
        }
    }

    private void configurarEventos() {
        cbTipo.valueProperty().addListener((obs, ant, nuevo) -> {
            mostrarPanelSegunTipo(nuevo);
            actualizarVistaPreviaPrecio();
        });

        chkNuevoCliente.selectedProperty().addListener((obs, ant, esNuevo) -> alternarPanelCliente(esNuevo));

        // Actualización en vivo de precio estimado y vista previa de decoración
        cbTamano.valueProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        txtPisos.textProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        txtMensajeTorta.textProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        txtUnidades.textProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        cbCobertura.valueProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        txtVariedades.textProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
        cbMontaje.valueProperty().addListener((o, a, n) -> actualizarVistaPreviaPrecio());
    }

    private void configurarModoRegistro() {
        lblTitulo.setText("Registrar nuevo pedido");
        cbEstado.getSelectionModel().select("Recibido");
        cbEstado.setDisable(true); // Todo pedido nuevo inicia en estado Recibido (C6)
        mostrarPanelSegunTipo(cbTipo.getValue());
    }

    private void cargarDatosParaEdicion() {
        lblTitulo.setText("Editar pedido " + pedidoOriginal.getCodigo());
        cbTipo.setValue(pedidoOriginal.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(pedidoOriginal.getCodigo());
        txtCodigo.setDisable(true); // El código no puede modificarse una vez registrado (C5)

        txtDescripcion.setText(pedidoOriginal.getDescripcion());
        dpFechaEntrega.setValue(pedidoOriginal.getFechaEntrega());
        txtInvitados.setText(String.valueOf(pedidoOriginal.getCantidadInvitados()));
        // C6: en edición solo se ofrece el estado actual y el siguiente (no se saltan etapas ni se retrocede)
        int estadoActual = pedidoOriginal.getEstado();
        cbEstado.getItems().clear();
        cbEstado.getItems().add(pedidoOriginal.getNombreEstado());
        if (estadoActual < Pedido.ESTADO_ENTREGADO) {
            cbEstado.getItems().add(Pedido.nombreEstadoDe(estadoActual + 1));
        }
        cbEstado.setValue(pedidoOriginal.getNombreEstado());
        cbEstado.setDisable(false);

        mostrarPanelSegunTipo(pedidoOriginal.getTipo());

        if (pedidoOriginal instanceof Torta torta) {
            cbTamano.setValue(torta.getTamano());
            txtPisos.setText(String.valueOf(torta.getCantidadPisos()));
            txtMensajeTorta.setText(torta.getMensaje() == null ? "" : torta.getMensaje());
        } else if (pedidoOriginal instanceof CajaCupcakes caja) {
            txtUnidades.setText(String.valueOf(caja.getCantidadUnidades()));
            cbCobertura.setValue(caja.getCobertura());
        } else if (pedidoOriginal instanceof MesaDulces mesa) {
            txtVariedades.setText(String.valueOf(mesa.getCantidadVariedades()));
            cbMontaje.setValue(mesa.getMontaje());
        }

        for (Cliente c : cbCliente.getItems()) {
            if (c.getId() == pedidoOriginal.getCliente().getId()) {
                cbCliente.setValue(c);
                break;
            }
        }
    }

    private void mostrarPanelSegunTipo(String tipo) {
        boolean esTorta = TIPO_TORTA.equals(tipo);
        boolean esCupcakes = TIPO_CUPCAKES.equals(tipo);
        boolean esMesa = TIPO_MESA.equals(tipo);

        panelTorta.setVisible(esTorta);
        panelTorta.setManaged(esTorta);

        panelCupcakes.setVisible(esCupcakes);
        panelCupcakes.setManaged(esCupcakes);

        panelMesaDulces.setVisible(esMesa);
        panelMesaDulces.setManaged(esMesa);
    }

    private void alternarPanelCliente(boolean nuevoCliente) {
        panelClienteExistente.setVisible(!nuevoCliente);
        panelClienteExistente.setManaged(!nuevoCliente);

        panelClienteNuevo.setVisible(nuevoCliente);
        panelClienteNuevo.setManaged(nuevoCliente);
    }

    /**
     * Muestra el precio estimado mientras el usuario completa el formulario.
     * No repite los precios: usa el método calcularPrecio(...) de cada clase del modelo.
     */
    private void actualizarVistaPreviaPrecio() {
        String tipo = cbTipo.getValue();
        try {
            if (TIPO_TORTA.equals(tipo)) {
                String tamano = cbTamano.getValue();
                int pisos = Integer.parseInt(txtPisos.getText().trim());
                if (pisos < Torta.MIN_PISOS || pisos > Torta.MAX_PISOS) {
                    throw new IllegalArgumentException();
                }
                int total = Torta.calcularPrecio(tamano, pisos);
                String msg = txtMensajeTorta.getText().trim();
                lblPrecioEstimado.setText("Precio estimado: " + MainController.formatearMoneda(total));
                String textoMensaje = "";
                if (!msg.isEmpty()) {
                    textoMensaje = " — \"" + msg + "\"";
                }
                lblDecoracionPreview.setText("Decorable: Torta " + tamano + ", " + pisos + " piso(s)" + textoMensaje);
            } else if (TIPO_CUPCAKES.equals(tipo)) {
                int unidades = Integer.parseInt(txtUnidades.getText().trim());
                if (unidades < CajaCupcakes.MIN_UNIDADES || unidades > CajaCupcakes.MAX_UNIDADES) {
                    throw new IllegalArgumentException();
                }
                int total = CajaCupcakes.calcularPrecio(unidades, cbCobertura.getValue());
                lblPrecioEstimado.setText("Precio estimado: " + MainController.formatearMoneda(total));
                lblDecoracionPreview.setText("Decoración: No aplica (Caja de cupcakes)");
            } else if (TIPO_MESA.equals(tipo)) {
                int variedades = Integer.parseInt(txtVariedades.getText().trim());
                if (variedades < MesaDulces.MIN_VARIEDADES || variedades > MesaDulces.MAX_VARIEDADES) {
                    throw new IllegalArgumentException();
                }
                String montaje = cbMontaje.getValue();
                int total = MesaDulces.calcularPrecio(variedades, montaje);
                lblPrecioEstimado.setText("Precio estimado: " + MainController.formatearMoneda(total));
                lblDecoracionPreview.setText("Decorable: Montaje " + montaje + " con " + variedades + " variedades");
            }
        } catch (RuntimeException e) {
            // Si falta un dato o está fuera de rango, todavía no se puede estimar el precio
            lblPrecioEstimado.setText("Precio estimado: completa los datos del tipo");
            lblDecoracionPreview.setText("");
        }
    }

    @FXML
    private void onGuardar() {
        ocultarError();
        try {
            Cliente cliente = obtenerOValidarCliente();
            Pedido pedidoConstruido = construirPedido(cliente);

            // Validar reglas de negocio antes de insertar un cliente nuevo para evitar clientes huérfanos
            if (pedidoOriginal == null) {
                pedidoRepository.validarRegistro(pedidoConstruido);
            } else {
                pedidoRepository.validarModificacion(pedidoConstruido, pedidoOriginal);
            }

            if (chkNuevoCliente.isSelected()) {
                boolean clienteGuardado = clienteRepository.registrar(cliente);
                if (!clienteGuardado) {
                    mostrarError("No se pudo registrar el cliente nuevo en la base de datos.");
                    return;
                }
            }

            boolean exito;
            if (pedidoOriginal == null) {
                exito = pedidoRepository.registrar(pedidoConstruido);
            } else {
                exito = pedidoRepository.modificar(pedidoConstruido, pedidoOriginal);
            }

            if (!exito) {
                mostrarError("No se guardaron cambios en la base de datos. Verifica que el registro exista.");
                return;
            }

            this.pedidoResultante = pedidoConstruido;
            this.guardado = true;
            cerrarVentana();

        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    private Cliente obtenerOValidarCliente() {
        if (chkNuevoCliente.isSelected()) {
            return new Cliente(
                    txtRutNuevo.getText(),
                    txtNombreNuevo.getText(),
                    txtTelefonoNuevo.getText()
            );
        }
        Cliente seleccionado = cbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un cliente existente o marcar la opción para registrar uno nuevo.");
        }
        return seleccionado;
    }

    private Pedido construirPedido(Cliente cliente) {
        String tipo = cbTipo.getValue();
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();

        LocalDate fechaRegistro = (pedidoOriginal != null)
                ? pedidoOriginal.getFechaRegistro()
                : LocalDate.now();

        LocalDate fechaEntrega = dpFechaEntrega.getValue();
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("Selecciona la fecha de entrega en el calendario.");
        }
        int invitados = parsearEntero(txtInvitados.getText(), "cantidad de invitados");
        int estado = Pedido.idEstadoDe(cbEstado.getValue());
        int idPedido = (pedidoOriginal != null) ? pedidoOriginal.getId() : 0;

        if (TIPO_TORTA.equals(tipo)) {
            int pisos = parsearEntero(txtPisos.getText(), "cantidad de pisos");
            return new Torta(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    invitados, estado, cliente,
                    cbTamano.getValue(), pisos, txtMensajeTorta.getText()
            );
        }
        if (TIPO_CUPCAKES.equals(tipo)) {
            int unidades = parsearEntero(txtUnidades.getText(), "cantidad de unidades");
            return new CajaCupcakes(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    invitados, estado, cliente,
                    unidades, cbCobertura.getValue()
            );
        }
        if (TIPO_MESA.equals(tipo)) {
            int variedades = parsearEntero(txtVariedades.getText(), "cantidad de variedades");
            return new MesaDulces(
                    idPedido, codigo, descripcion, fechaRegistro, fechaEntrega,
                    invitados, estado, cliente,
                    variedades, cbMontaje.getValue()
            );
        }
        throw new IllegalArgumentException("Debes seleccionar un tipo de pedido válido.");
    }

    private int parsearEntero(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero válido.");
        }
    }

    @FXML
    private void onCancelar() {
        this.guardado = false;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        lblErrorFormulario.setText(mensaje);
        lblErrorFormulario.getStyleClass().removeAll("mensaje", "mensaje-error");
        lblErrorFormulario.getStyleClass().addAll("mensaje", "mensaje-error");
        lblErrorFormulario.setVisible(true);
        lblErrorFormulario.setManaged(true);
    }

    private void ocultarError() {
        lblErrorFormulario.setText("");
        lblErrorFormulario.setVisible(false);
        lblErrorFormulario.setManaged(false);
    }

    public boolean fueGuardado() {
        return guardado;
    }

    public Pedido getPedidoResultante() {
        return pedidoResultante;
    }
}
