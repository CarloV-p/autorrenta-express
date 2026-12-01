
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import pe.edu.utp.autorenta.application.controller.AlquilerController;
import pe.edu.utp.autorenta.application.controller.ClienteController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;

import pe.edu.utp.autorenta.config.ConfiguracionApp;

import pe.edu.utp.autorenta.domain.enums.EstadoContrato;
import pe.edu.utp.autorenta.domain.enums.MetodoPago;
import pe.edu.utp.autorenta.domain.enums.TipoContrato;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;

import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.ContratoCorporativo;

import pe.edu.utp.autorenta.util.FechaUtil;
import pe.edu.utp.autorenta.util.FormatoUtil;
import pe.edu.utp.autorenta.util.Validador;

public class ContratoPanel extends JPanel {

    private final AlquilerController alquilerController;
    private final ClienteController clienteController;
    private final VehiculoController vehiculoController;

    private JComboBox<Cliente> cmbCliente;
    private JComboBox<Vehiculo> cmbVehiculo;
    private JComboBox<TipoContrato> cmbTipoContrato;
    private JComboBox<TipoCobro> cmbTipoCobro;

    private JTextField txtRazonSocial;
    private JTextField txtRuc;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtImporte;

    private JTextField txtKilometrajePactado;
    private JTextField txtLimiteKilometrajeMensual;

    private JTable tablaContratos;
    private DefaultTableModel modeloTabla;

    private JButton btnRegistrar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnActualizar;
    private JButton btnFinalizar;

    public ContratoPanel(
            AlquilerController alquilerController,
            ClienteController clienteController,
            VehiculoController vehiculoController) {

        if (alquilerController == null
                || clienteController == null
                || vehiculoController == null) {
            throw new IllegalArgumentException(
                    "Los controladores del módulo de contratos son obligatorios."
            );
        }

        this.alquilerController = alquilerController;
        this.clienteController = clienteController;
        this.vehiculoController = vehiculoController;

        inicializarComponentes();
        configurarEventos();
        actualizarCamposCorporativos();
        actualizarCamposKilometraje();

        cargarClientes();
        cargarVehiculos();
        cargarContratos();
    }

    // =========================================================
    // INTERFAZ GRÁFICA
    // =========================================================

    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("GESTIÓN DE CONTRATOS");
        titulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        titulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);
        panelSuperior.add(titulo, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelFormulario = new JPanel(new GridLayout(0, 4, 10, 8));
        panelFormulario.setBackground(ConfiguracionApp.COLOR_BLANCO);

        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ConfiguracionApp.COLOR_PRIMARIO),
                "Datos del contrato"
        ));

        cmbTipoContrato = new JComboBox<>(TipoContrato.values());
        cmbTipoCobro = new JComboBox<>(TipoCobro.values());

        cmbCliente = new JComboBox<>();
        cmbVehiculo = new JComboBox<>();

        txtRazonSocial = new JTextField();
        txtRuc = new JTextField();
        txtFechaInicio = new JTextField();
        txtFechaFin = new JTextField();
        txtImporte = new JTextField();

        txtKilometrajePactado = new JTextField();
        txtLimiteKilometrajeMensual = new JTextField();

        txtImporte.setEditable(false);
        txtImporte.setToolTipText(
                "El importe será calculado automáticamente al registrar el contrato."
        );

        txtKilometrajePactado.setToolTipText(
                "Kilómetros permitidos durante todo el contrato."
        );

        txtLimiteKilometrajeMensual.setToolTipText(
                "Kilómetros permitidos por cada mes del contrato."
        );

        agregarCampo(panelFormulario, "Tipo de contrato:", cmbTipoContrato);
        agregarCampo(panelFormulario, "Tipo de cobro:", cmbTipoCobro);

        agregarCampo(panelFormulario, "Cliente registrado:", cmbCliente);
        agregarCampo(panelFormulario, "Vehículo:", cmbVehiculo);

        agregarCampo(panelFormulario, "Razón social:", txtRazonSocial);
        agregarCampo(panelFormulario, "RUC:", txtRuc);

        agregarCampo(panelFormulario, "Fecha inicio (dd/MM/yyyy):", txtFechaInicio);
        agregarCampo(panelFormulario, "Fecha fin (dd/MM/yyyy):", txtFechaFin);

        agregarCampo(panelFormulario, "Kilometraje pactado:", txtKilometrajePactado);
        agregarCampo(panelFormulario, "Límite mensual (km):", txtLimiteKilometrajeMensual);

        agregarCampo(panelFormulario, "Importe total (S/):", txtImporte);

        configurarRenderizadores();

        btnRegistrar = new JButton("Registrar contrato");
        btnEliminar = new JButton("Cancelar contrato");
        btnLimpiar = new JButton("Limpiar");
        btnActualizar = new JButton("Actualizar lista");
        btnFinalizar = new JButton("Finalizar alquiler");

        estilizarBoton(btnRegistrar, ConfiguracionApp.COLOR_EXITO);
        estilizarBoton(btnEliminar, ConfiguracionApp.COLOR_ERROR);
        estilizarBoton(btnLimpiar, ConfiguracionApp.COLOR_SECUNDARIO);
        estilizarBoton(btnActualizar, ConfiguracionApp.COLOR_PRIMARIO);
        estilizarBoton(btnFinalizar, ConfiguracionApp.COLOR_EXITO);

        JPanel panelBotones = new JPanel(new GridLayout(1, 5, 10, 8));
        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnFinalizar);

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setBackground(ConfiguracionApp.COLOR_FONDO);

        panelCentro.add(panelFormulario, BorderLayout.CENTER);
        panelCentro.add(panelBotones, BorderLayout.SOUTH);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Tipo",
                    "Cliente",
                    "DNI",
                    "Empresa",
                    "RUC",
                    "Vehículo",
                    "Fecha inicio",
                    "Fecha fin",
                    "Cobro",
                    "Importe",
                    "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaContratos = new JTable(modeloTabla);
        tablaContratos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaContratos.setRowHeight(25);
        tablaContratos.getTableHeader().setReorderingAllowed(false);

        tablaContratos.removeColumn(
                tablaContratos.getColumnModel().getColumn(0)
        );

        JScrollPane scrollTabla = new JScrollPane(tablaContratos);
        scrollTabla.setBorder(BorderFactory.createTitledBorder(
                "Contratos registrados"
        ));

        JPanel panelContenido = new JPanel(new BorderLayout(10, 10));
        panelContenido.setBackground(ConfiguracionApp.COLOR_FONDO);

        panelContenido.add(panelCentro, BorderLayout.NORTH);
        panelContenido.add(scrollTabla, BorderLayout.CENTER);

        add(panelContenido, BorderLayout.CENTER);
    }

    private void agregarCampo(
            JPanel panel,
            String etiqueta,
            java.awt.Component campo) {

        JLabel label = new JLabel(etiqueta);
        label.setFont(ConfiguracionApp.FUENTE_NORMAL);

        panel.add(label);
        panel.add(campo);
    }

    private void estilizarBoton(JButton boton, java.awt.Color color) {

        boton.setBackground(color);
        boton.setForeground(ConfiguracionApp.COLOR_BLANCO);
        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setFocusPainted(false);
    }

    private void configurarRenderizadores() {

        cmbCliente.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> lista,
                    Object valor,
                    int indice,
                    boolean seleccionado,
                    boolean tieneFoco) {

                super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, tieneFoco
                );

                if (valor instanceof Cliente) {
                    Cliente cliente = (Cliente) valor;
                    setText(cliente.getNombre() + " - DNI: " + cliente.getDni());
                }

                return this;
            }
        });

        cmbVehiculo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> lista,
                    Object valor,
                    int indice,
                    boolean seleccionado,
                    boolean tieneFoco) {

                super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, tieneFoco
                );

                if (valor instanceof Vehiculo) {
                    Vehiculo vehiculo = (Vehiculo) valor;
                    setText(
                            vehiculo.getPlaca() + " - "
                            + vehiculo.getMarca() + " "
                            + vehiculo.getModelo()
                    );
                }

                return this;
            }
        });
    }

    // =========================================================
    // EVENTOS
    // =========================================================

    private void configurarEventos() {

        btnRegistrar.addActionListener(e -> registrarContrato());
        btnEliminar.addActionListener(e -> cancelarContrato());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnActualizar.addActionListener(e -> actualizarDatos());
        btnFinalizar.addActionListener(e -> finalizarAlquiler());

        cmbTipoContrato.addActionListener(e -> {
            actualizarCamposCorporativos();
            actualizarCamposKilometraje();
        });

        cmbTipoCobro.addActionListener(e -> actualizarCamposKilometraje());
    }

    private void actualizarCamposCorporativos() {

        boolean corporativo =
                cmbTipoContrato.getSelectedItem() == TipoContrato.CORPORATIVO;

        txtRazonSocial.setEnabled(corporativo);
        txtRuc.setEnabled(corporativo);

        if (!corporativo) {
            txtRazonSocial.setText("");
            txtRuc.setText("");
        }
    }

    // =========================================================
    // CONFIGURAR CAMPOS DE KILOMETRAJE
    // =========================================================

    private void actualizarCamposKilometraje() {

        TipoCobro cobro = (TipoCobro) cmbTipoCobro.getSelectedItem();

        boolean kilometrajePorDia = cobro == TipoCobro.POR_DIA;

        boolean limiteMensual = cobro == TipoCobro.MENSUAL_CORPORATIVO
                && cmbTipoContrato.getSelectedItem() == TipoContrato.CORPORATIVO;

        txtKilometrajePactado.setEnabled(kilometrajePorDia);
        txtLimiteKilometrajeMensual.setEnabled(limiteMensual);

        if (!kilometrajePorDia) {
            txtKilometrajePactado.setText("");
        }

        if (!limiteMensual) {
            txtLimiteKilometrajeMensual.setText("");
        }
    }

    // =========================================================
    // VALIDAR VALORES DE KILOMETRAJE
    // =========================================================

    private Double obtenerKilometraje(String valor) {

        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        try {
            double kilometros = Double.parseDouble(
                    valor.trim().replace(',', '.')
            );

            if (!Double.isFinite(kilometros) || kilometros <= 0) {
                return null;
            }

            return kilometros;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // =========================================================
    // CARGAR CLIENTES MEDIANTE CONTROLADOR
    // =========================================================

    private void cargarClientes() {

        try {
            List<Cliente> clientes = clienteController.listarTodos();

            cmbCliente.removeAllItems();

            for (Cliente cliente : clientes) {
                cmbCliente.addItem(cliente);
            }

            if (clientes.isEmpty()) {
                mostrarMensaje(
                        "No hay clientes registrados. Registra un cliente primero.",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (RuntimeException e) {
            mostrarMensaje(
                    "Error al cargar clientes:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // CARGAR VEHÍCULOS MEDIANTE CONTROLADOR
    // =========================================================

    private void cargarVehiculos() {

        try {
            List<Vehiculo> vehiculos = vehiculoController.listarDisponibles();

            cmbVehiculo.removeAllItems();

            for (Vehiculo vehiculo : vehiculos) {
                cmbVehiculo.addItem(vehiculo);
            }

            if (vehiculos.isEmpty()) {
                mostrarMensaje(
                        "No hay vehículos disponibles para registrar contratos.",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (RuntimeException e) {
            mostrarMensaje(
                    "Error al cargar vehículos:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // REGISTRAR CONTRATO MEDIANTE ALQUILERCONTROLLER
    // =========================================================

    private void registrarContrato() {

        try {

            Cliente cliente = (Cliente) cmbCliente.getSelectedItem();
            Vehiculo vehiculo = (Vehiculo) cmbVehiculo.getSelectedItem();

            TipoContrato tipo = (TipoContrato) cmbTipoContrato.getSelectedItem();
            TipoCobro cobro = (TipoCobro) cmbTipoCobro.getSelectedItem();

            if (cliente == null) {
                mostrarMensaje(
                        "Selecciona un cliente registrado.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (vehiculo == null) {
                mostrarMensaje(
                        "Selecciona un vehículo disponible.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (tipo == null || cobro == null) {
                mostrarMensaje(
                        "Selecciona el tipo de contrato y de cobro.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (cobro == TipoCobro.MENSUAL_CORPORATIVO
                    && tipo != TipoContrato.CORPORATIVO) {

                mostrarMensaje(
                        "El alquiler mensual corporativo requiere un contrato de tipo CORPORATIVO.",
                        JOptionPane.WARNING_MESSAGE
                );
                cmbTipoContrato.requestFocus();
                return;
            }

            LocalDate fechaInicio =
                    FechaUtil.convertirAFecha(txtFechaInicio.getText());

            LocalDate fechaFin =
                    FechaUtil.convertirAFecha(txtFechaFin.getText());

            if (fechaInicio == null || fechaFin == null) {
                mostrarMensaje(
                        "Las fechas deben tener el formato dd/MM/yyyy.\n"
                        + "Ejemplo: 30/11/2026",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!FechaUtil.esRangoValido(fechaInicio, fechaFin)) {
                mostrarMensaje(
                        "La fecha de fin no puede ser anterior a la fecha de inicio.",
                        JOptionPane.WARNING_MESSAGE
                );
                txtFechaFin.requestFocus();
                return;
            }

            List<Vehiculo> disponibles =
                    vehiculoController.listarDisponiblesEnRango(
                            fechaInicio,
                            fechaFin
                    );

            boolean disponibleEnRango = disponibles.stream()
                    .anyMatch(v -> v.getPlaca().equalsIgnoreCase(vehiculo.getPlaca()));

            if (!disponibleEnRango) {
                mostrarMensaje(
                        "El vehículo seleccionado no está disponible "
                        + "en las fechas indicadas.",
                        JOptionPane.WARNING_MESSAGE
                );
                cargarVehiculos();
                return;
            }

            Double kilometrajePactado = null;
            Double limiteMensual = null;

            if (cobro == TipoCobro.POR_DIA) {

                kilometrajePactado =
                        obtenerKilometraje(txtKilometrajePactado.getText());

                if (kilometrajePactado == null) {
                    mostrarMensaje(
                            "Ingresa un kilometraje pactado válido y mayor que cero.",
                            JOptionPane.WARNING_MESSAGE
                    );
                    txtKilometrajePactado.requestFocus();
                    return;
                }
            }

            if (cobro == TipoCobro.MENSUAL_CORPORATIVO) {

                limiteMensual =
                        obtenerKilometraje(txtLimiteKilometrajeMensual.getText());

                if (limiteMensual == null) {
                    mostrarMensaje(
                            "Ingresa un límite mensual válido y mayor que cero.",
                            JOptionPane.WARNING_MESSAGE
                    );
                    txtLimiteKilometrajeMensual.requestFocus();
                    return;
                }
            }

            ContratoAlquiler contrato;

            if (tipo == TipoContrato.CORPORATIVO) {

                String razonSocial = txtRazonSocial.getText().trim();
                String ruc = txtRuc.getText().trim();

                if (!Validador.esTextoValido(razonSocial)) {
                    mostrarMensaje(
                            "Ingresa la razón social de la empresa.",
                            JOptionPane.WARNING_MESSAGE
                    );
                    txtRazonSocial.requestFocus();
                    return;
                }

                if (!Validador.esRucValido(ruc)) {
                    mostrarMensaje(
                            "El RUC debe tener 11 dígitos y comenzar con 10 o 20.",
                            JOptionPane.WARNING_MESSAGE
                    );
                    txtRuc.requestFocus();
                    return;
                }

                ContratoCorporativo corporativo = new ContratoCorporativo(
                        cliente,
                        vehiculo,
                        fechaInicio,
                        fechaFin,
                        razonSocial
                );

                corporativo.setRuc(ruc);

                if (kilometrajePactado != null) {
                    corporativo.setKilometrajePactado(kilometrajePactado);
                }

                if (limiteMensual != null) {
                    corporativo.setLimiteKilometrajeMensual(limiteMensual);
                }

                contrato = corporativo;

            } else {

                contrato = new ContratoAlquiler(
                        cliente,
                        vehiculo,
                        fechaInicio,
                        fechaFin
                );

                if (kilometrajePactado != null) {
                    contrato.setKilometrajePactado(kilometrajePactado);
                }
            }

            contrato.setTipoCobro(cobro);

            ContratoAlquiler contratoRegistrado =
                    alquilerController.crearContratoAlquiler(
                            contrato,
                            MetodoPago.EFECTIVO
                    );

            txtImporte.setText(
                    FormatoUtil.formatearMoneda(
                            contratoRegistrado.getMontoTotal()
                    )
            );

            mostrarMensaje(
                    "Contrato registrado correctamente.\n"
                    + "Código: " + contratoRegistrado.getIdContrato()
                    + "\nImporte total: "
                    + FormatoUtil.formatearMoneda(
                            contratoRegistrado.getMontoTotal()
                    )
                    + "\nMétodo de pago: Efectivo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();
            cargarVehiculos();

        } catch (RuntimeException e) {

            mostrarMensaje(
                    "No se pudo registrar el contrato:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // CARGAR CONTRATOS MEDIANTE ALQUILERCONTROLLER
    // =========================================================

    private void cargarContratos() {

        try {

            List<ContratoAlquiler> contratos =
                    alquilerController.listarContratos();

            modeloTabla.setRowCount(0);

            for (ContratoAlquiler contrato : contratos) {

                String razonSocial = "";
                String ruc = "";

                if (contrato instanceof ContratoCorporativo) {

                    ContratoCorporativo corporativo =
                            (ContratoCorporativo) contrato;

                    razonSocial = corporativo.getRazonSocialEmpresa();
                    ruc = corporativo.getRuc();
                }

                modeloTabla.addRow(new Object[]{
                    contrato.getIdContrato(),
                    contrato.getTipoContrato().getEtiqueta(),
                    contrato.getCliente().getNombre(),
                    contrato.getCliente().getDni(),
                    razonSocial,
                    ruc,
                    contrato.getVehiculo().getPlaca(),
                    FechaUtil.formatearFecha(contrato.getFechaInicio()),
                    FechaUtil.formatearFecha(contrato.getFechaFin()),
                    contrato.getTipoCobro().getEtiqueta(),
                    FormatoUtil.formatearMoneda(contrato.getMontoTotal()),
                    contrato.getEstadoContrato().getEtiqueta()
                });
            }

        } catch (RuntimeException e) {

            mostrarMensaje(
                    "Error al consultar contratos:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // CANCELAR CONTRATO MEDIANTE ALQUILERCONTROLLER
    // =========================================================

    private void cancelarContrato() {

        int fila = tablaContratos.getSelectedRow();

        if (fila == -1) {
            mostrarMensaje(
                    "Selecciona un contrato de la tabla.",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int filaModelo = tablaContratos.convertRowIndexToModel(fila);

        int idContrato = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de cancelar el contrato seleccionado?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            alquilerController.cancelarAlquiler(idContrato);

            mostrarMensaje(
                    "Contrato cancelado correctamente.",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();
            cargarVehiculos();

        } catch (RuntimeException e) {

            mostrarMensaje(
                    "No se pudo cancelar el contrato:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // FINALIZAR ALQUILER MEDIANTE ALQUILERCONTROLLER
    // =========================================================

    private void finalizarAlquiler() {

        int fila = tablaContratos.getSelectedRow();

        if (fila == -1) {
            mostrarMensaje(
                    "Selecciona un contrato de la tabla.",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int filaModelo = tablaContratos.convertRowIndexToModel(fila);

        int idContrato = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        try {

            ContratoAlquiler contrato =
                    alquilerController.buscarContratoPorId(idContrato)
                            .orElse(null);

            if (contrato == null) {
                mostrarMensaje(
                        "No se encontró el contrato seleccionado.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (contrato.getEstadoContrato() != EstadoContrato.ACTIVO) {
                mostrarMensaje(
                        "Solo se pueden finalizar contratos activos.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String entrada = JOptionPane.showInputDialog(
                    this,
                    "Kilometraje inicial: "
                    + contrato.getKilometrajeInicial()
                    + "\nIngresa el kilometraje de devolución:",
                    "Finalizar alquiler",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (entrada == null) {
                return;
            }

            double kilometrajeDevolucion;

            try {
                kilometrajeDevolucion = Double.parseDouble(
                        entrada.trim().replace(',', '.')
                );
            } catch (NumberFormatException e) {
                mostrarMensaje(
                        "Ingresa un kilometraje numérico válido.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!Double.isFinite(kilometrajeDevolucion)
                    || kilometrajeDevolucion < contrato.getKilometrajeInicial()) {

                mostrarMensaje(
                        "El kilometraje de devolución no puede ser menor "
                        + "que el kilometraje inicial.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int confirmacion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Confirmas la devolución del vehículo con "
                    + kilometrajeDevolucion + " km?",
                    "Confirmar devolución",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }

            ContratoAlquiler contratoFinalizado =
                    alquilerController.finalizarAlquiler(
                            idContrato,
                            kilometrajeDevolucion
                    );

            mostrarMensaje(
                    "Alquiler finalizado correctamente.\n"
                    + "Contrato: " + contratoFinalizado.getIdContrato()
                    + "\nKilometraje de devolución: "
                    + kilometrajeDevolucion
                    + "\nImporte total: "
                    + FormatoUtil.formatearMoneda(
                            contratoFinalizado.getMontoTotal()
                    ),
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();
            cargarVehiculos();

        } catch (RuntimeException e) {

            mostrarMensaje(
                    "No se pudo finalizar el alquiler:\n" + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // ACTUALIZAR DATOS
    // =========================================================

    private void actualizarDatos() {

        cargarClientes();
        cargarVehiculos();
        cargarContratos();

        mostrarMensaje(
                "Información actualizada.",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =========================================================
    // LIMPIAR FORMULARIO
    // =========================================================

    private void limpiarFormulario() {

        cmbTipoContrato.setSelectedItem(TipoContrato.SIMPLE);
        cmbTipoCobro.setSelectedItem(TipoCobro.POR_DIA);

        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }

        if (cmbVehiculo.getItemCount() > 0) {
            cmbVehiculo.setSelectedIndex(0);
        }

        txtRazonSocial.setText("");
        txtRuc.setText("");
        txtFechaInicio.setText("");
        txtFechaFin.setText("");
        txtImporte.setText("");
        txtKilometrajePactado.setText("");
        txtLimiteKilometrajeMensual.setText("");

        actualizarCamposCorporativos();
        actualizarCamposKilometraje();
    }

    // =========================================================
    // MENSAJES
    // =========================================================

    private void mostrarMensaje(String mensaje, int tipo) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                ConfiguracionApp.NOMBRE_APLICACION,
                tipo
        );
    }
}
