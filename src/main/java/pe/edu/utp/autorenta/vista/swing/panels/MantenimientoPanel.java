
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import pe.edu.utp.autorenta.application.controller.MantenimientoController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.enums.EstadoMantenimiento;
import pe.edu.utp.autorenta.domain.enums.TipoMantenimiento;
import pe.edu.utp.autorenta.domain.model.AlertaMantenimiento;
import pe.edu.utp.autorenta.domain.model.Mantenimiento;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.util.FechaUtil;
import pe.edu.utp.autorenta.util.FormatoUtil;
import pe.edu.utp.autorenta.util.Validador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MantenimientoPanel extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MantenimientoController mantenimientoController;
    private final VehiculoController vehiculoController;

    private JComboBox<Vehiculo> cmbVehiculo;
    private JComboBox<TipoMantenimiento> cmbTipo;
    private JComboBox<EstadoMantenimiento> cmbEstado;

    private JTextField txtDescripcion;
    private JTextField txtFecha;
    private JTextField txtCosto;

    private JTable tablaMantenimientos;
    private DefaultTableModel modeloTabla;

    private JTable tablaAlertas;
    private DefaultTableModel modeloTablaAlertas;

    private JButton btnRegistrar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnActualizar;
    private JButton btnAtenderAlerta;
    private JButton btnActualizarAlertas;

    private Integer idSeleccionado = null;
    private Integer idAlertaSeleccionada = null;

    public MantenimientoPanel(
            MantenimientoController mantenimientoController,
            VehiculoController vehiculoController) {

        if (mantenimientoController == null || vehiculoController == null) {
            throw new IllegalArgumentException(
                    "Los controladores no pueden ser nulos.");
        }

        this.mantenimientoController = mantenimientoController;
        this.vehiculoController = vehiculoController;

        configurarPanel();
        inicializarComponentes();
        configurarEventos();

        cargarVehiculos();
        cargarMantenimientos();
        cargarAlertas();

        restablecerBotones();
    }

    private void configurarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    private void inicializarComponentes() {

        JLabel lblTitulo = new JLabel("GESTIÓN DE MANTENIMIENTOS");
        lblTitulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        lblTitulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        JPanel panelFormulario = new JPanel(
                new GridLayout(6, 2, 10, 10));

        panelFormulario.setBackground(ConfiguracionApp.COLOR_BLANCO);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        "Datos del mantenimiento"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        cmbVehiculo = new JComboBox<>();
        cmbTipo = new JComboBox<>(TipoMantenimiento.values());
        cmbEstado = new JComboBox<>(EstadoMantenimiento.values());

        txtDescripcion = new JTextField();
        txtFecha = new JTextField();
        txtCosto = new JTextField();

        configurarCampo(txtDescripcion);
        configurarCampo(txtFecha);
        configurarCampo(txtCosto);

        agregarCampo(panelFormulario, "Vehículo:", cmbVehiculo);
        agregarCampo(panelFormulario, "Descripción:", txtDescripcion);
        agregarCampo(panelFormulario, "Fecha (dd/MM/yyyy):", txtFecha);
        agregarCampo(panelFormulario, "Costo (S/):", txtCosto);
        agregarCampo(panelFormulario, "Tipo:", cmbTipo);
        agregarCampo(panelFormulario, "Estado:", cmbEstado);

        configurarCombo(cmbVehiculo);
        configurarCombo(cmbTipo);
        configurarCombo(cmbEstado);

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnRegistrar = new JButton("Registrar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        btnActualizar = new JButton("Finalizar");

        configurarBoton(
                btnRegistrar,
                ConfiguracionApp.COLOR_PRIMARIO);

        configurarBoton(
                btnEliminar,
                ConfiguracionApp.COLOR_ERROR);

        configurarBoton(
                btnLimpiar,
                ConfiguracionApp.COLOR_SECUNDARIO);

        configurarBoton(
                btnActualizar,
                ConfiguracionApp.COLOR_EXITO);

        btnEliminar.setToolTipText(
                "La eliminación no está disponible desde el controlador.");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnActualizar);

        JPanel panelSuperior = new JPanel(
                new BorderLayout(5, 10));

        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        add(panelSuperior, BorderLayout.NORTH);

        inicializarTablaMantenimientos();
        inicializarTablaAlertas();

        JPanel panelMantenimientos = crearPanelMantenimientos();
        JPanel panelAlertas = crearPanelAlertas();

        panelMantenimientos.setMinimumSize(new Dimension(100, 130));
        panelAlertas.setMinimumSize(new Dimension(100, 130));

        JSplitPane panelTablas = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                panelMantenimientos,
                panelAlertas
        );

        panelTablas.setResizeWeight(0.50);
        panelTablas.setOneTouchExpandable(true);
        panelTablas.setContinuousLayout(true);
        panelTablas.setBorder(null);
        panelTablas.setBackground(ConfiguracionApp.COLOR_FONDO);

        SwingUtilities.invokeLater(() -> {
            panelTablas.setDividerLocation(0.50);
        });

        add(panelTablas, BorderLayout.CENTER);
    }

    private void inicializarTablaMantenimientos() {

        String[] columnas = {
            "ID",
            "Placa",
            "Descripción",
            "Fecha",
            "Costo (S/)",
            "Tipo",
            "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaMantenimientos = new JTable(modeloTabla);
        configurarTabla(tablaMantenimientos);

        tablaMantenimientos.removeColumn(
                tablaMantenimientos.getColumnModel().getColumn(0));
    }

    private void inicializarTablaAlertas() {

        String[] columnas = {
            "ID",
            "Placa",
            "Kilometraje actual",
            "Kilometraje límite",
            "Fecha de generación",
            "Mensaje"
        };

        modeloTablaAlertas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaAlertas = new JTable(modeloTablaAlertas);
        configurarTabla(tablaAlertas);

        tablaAlertas.removeColumn(
                tablaAlertas.getColumnModel().getColumn(0));
    }

    private void configurarTabla(JTable tabla) {

        tabla.setRowHeight(28);
        tabla.setFont(ConfiguracionApp.FUENTE_NORMAL);
        tabla.setBackground(ConfiguracionApp.COLOR_BLANCO);
        tabla.setForeground(ConfiguracionApp.COLOR_TEXTO);
        tabla.setGridColor(new Color(220, 225, 230));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);

        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(ConfiguracionApp.FUENTE_BOTON);
        tabla.getTableHeader().setBackground(
                ConfiguracionApp.COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setPreferredSize(
                new Dimension(0, 32));
    }

    private JPanel crearPanelMantenimientos() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ConfiguracionApp.COLOR_FONDO);

        JScrollPane scroll = new JScrollPane(tablaMantenimientos);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Listado de mantenimientos registrados"));

        scroll.getViewport().setBackground(
                ConfiguracionApp.COLOR_BLANCO);

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelAlertas() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(ConfiguracionApp.COLOR_FONDO);

        JScrollPane scroll = new JScrollPane(tablaAlertas);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Alertas de mantenimiento pendientes"));

        scroll.getViewport().setBackground(
                ConfiguracionApp.COLOR_BLANCO);

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5));

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnActualizarAlertas = new JButton("Actualizar alertas");
        btnAtenderAlerta = new JButton("Atender alerta");

        configurarBoton(
                btnActualizarAlertas,
                ConfiguracionApp.COLOR_SECUNDARIO);

        configurarBoton(
                btnAtenderAlerta,
                ConfiguracionApp.COLOR_EXITO);

        btnActualizarAlertas.setPreferredSize(
                new Dimension(155, 35));

        btnAtenderAlerta.setPreferredSize(
                new Dimension(145, 35));

        panelBotones.add(btnActualizarAlertas);
        panelBotones.add(btnAtenderAlerta);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private void agregarCampo(
            JPanel panel,
            String texto,
            JComponent campo) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(ConfiguracionApp.FUENTE_NORMAL);
        etiqueta.setForeground(ConfiguracionApp.COLOR_TEXTO);

        panel.add(etiqueta);
        panel.add(campo);
    }

    private void configurarCampo(JTextField campo) {
        campo.setFont(ConfiguracionApp.FUENTE_NORMAL);
    }

    private void configurarCombo(JComboBox<?> combo) {
        combo.setFont(ConfiguracionApp.FUENTE_NORMAL);
    }

    private void configurarBoton(JButton boton, Color color) {

        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(115, 35));
    }

    private void configurarEventos() {

        btnRegistrar.addActionListener(
                e -> registrarMantenimiento());

        btnEliminar.addActionListener(
                e -> eliminarMantenimiento());

        btnLimpiar.addActionListener(
                e -> limpiarCampos());

        btnActualizar.addActionListener(
                e -> finalizarMantenimiento());

        btnActualizarAlertas.addActionListener(
                e -> cargarAlertas());

        btnAtenderAlerta.addActionListener(
                e -> atenderAlerta());

        tablaMantenimientos.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        seleccionarMantenimiento();
                    }
                });

        tablaAlertas.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        seleccionarAlerta();
                    }
                });
    }

    private void cargarVehiculos() {

        cmbVehiculo.removeAllItems();

        try {
            List<Vehiculo> vehiculos =
                    vehiculoController.listarTodos();

            for (Vehiculo vehiculo : vehiculos) {
                cmbVehiculo.addItem(vehiculo);
            }

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudieron cargar los vehículos: "
                    + e.getMessage());
        }
    }

    private void cargarMantenimientos() {

        modeloTabla.setRowCount(0);

        try {
            List<Mantenimiento> mantenimientos =
                    mantenimientoController
                            .listarHistorialMantenimientos();

            for (Mantenimiento mantenimiento : mantenimientos) {

                modeloTabla.addRow(new Object[]{
                    mantenimiento.getIdMantenimiento(),
                    mantenimiento.getPlaca(),
                    mantenimiento.getDescripcion(),
                    FechaUtil.formatearFecha(
                            mantenimiento.getFecha()),
                    FormatoUtil.formatearMoneda(
                            mantenimiento.getCosto()),
                    mantenimiento.getTipo(),
                    mantenimiento.getEstado()
                });
            }

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudieron cargar los mantenimientos: "
                    + e.getMessage());
        }
    }

    private void cargarAlertas() {

        modeloTablaAlertas.setRowCount(0);

        idAlertaSeleccionada = null;
        btnAtenderAlerta.setEnabled(false);

        try {
            List<AlertaMantenimiento> alertas =
                    mantenimientoController.listarAlertasActivas();

            for (AlertaMantenimiento alerta : alertas) {

                modeloTablaAlertas.addRow(new Object[]{
                    alerta.getIdAlerta(),
                    alerta.getPlaca(),
                    FormatoUtil.formatearDecimal(
                            alerta.getKilometrajeActual()),
                    FormatoUtil.formatearDecimal(
                            alerta.getKilometrajeLimite()),
                    alerta.getFechaGeneracion().format(
                            FORMATO_FECHA_HORA),
                    alerta.getMensaje()
                });
            }

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudieron cargar las alertas: "
                    + e.getMessage());
        }
    }

    private void registrarMantenimiento() {

        Vehiculo vehiculo =
                (Vehiculo) cmbVehiculo.getSelectedItem();

        String descripcion = txtDescripcion.getText().trim();
        String fecha = txtFecha.getText().trim();
        String costoTexto = txtCosto.getText().trim();

        if (vehiculo == null) {
            mostrarMensaje("Seleccione un vehículo.");
            cmbVehiculo.requestFocus();
            return;
        }

        if (!Validador.esTextoValido(descripcion)) {
            mostrarMensaje("Ingrese una descripción válida.");
            txtDescripcion.requestFocus();
            return;
        }

        LocalDate fechaConvertida =
                FechaUtil.convertirAFecha(fecha);

        if (fechaConvertida == null) {
            mostrarMensaje(
                    "Ingrese una fecha válida en formato dd/MM/yyyy.");
            txtFecha.requestFocus();
            return;
        }

        if (!Validador.esNumeroNoNegativo(costoTexto)) {
            mostrarMensaje("Ingrese un costo válido.");
            txtCosto.requestFocus();
            return;
        }

        try {
            double costo = Double.parseDouble(
                    costoTexto.replace(",", "."));

            TipoMantenimiento tipo =
                    (TipoMantenimiento) cmbTipo.getSelectedItem();

            EstadoMantenimiento estado =
                    (EstadoMantenimiento) cmbEstado.getSelectedItem();

            if (tipo == null || estado == null) {
                mostrarMensaje(
                        "Seleccione un tipo y un estado.");
                return;
            }

            Mantenimiento mantenimiento = new Mantenimiento(
                    vehiculo.getPlaca(),
                    fechaConvertida,
                    tipo,
                    estado,
                    costo,
                    descripcion
            );

            mantenimientoController.registrarMantenimiento(
                    mantenimiento);

            cargarMantenimientos();
            cargarAlertas();
            limpiarCampos();

            mostrarMensaje(
                    "Mantenimiento registrado correctamente.");

        } catch (NumberFormatException e) {
            mostrarError("El costo ingresado no es válido.");

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudo registrar el mantenimiento: "
                    + e.getMessage());
        }
    }

    private void seleccionarMantenimiento() {

        int filaSeleccionada =
                tablaMantenimientos.getSelectedRow();

        if (filaSeleccionada == -1) {
            return;
        }

        int filaModelo =
                tablaMantenimientos.convertRowIndexToModel(
                        filaSeleccionada);

        idSeleccionado = ((Number) modeloTabla.getValueAt(
                filaModelo, 0)).intValue();

        try {
            Mantenimiento mantenimiento =
                    mantenimientoController
                            .buscarMantenimientoPorId(idSeleccionado)
                            .orElse(null);

            if (mantenimiento == null) {
                mostrarError(
                        "No se encontró el mantenimiento seleccionado.");
                limpiarCampos();
                return;
            }

            txtDescripcion.setText(
                    mantenimiento.getDescripcion());

            txtFecha.setText(
                    FechaUtil.formatearFecha(
                            mantenimiento.getFecha()));

            txtCosto.setText(
                    String.valueOf(mantenimiento.getCosto()));

            cmbTipo.setSelectedItem(mantenimiento.getTipo());
            cmbEstado.setSelectedItem(mantenimiento.getEstado());

            seleccionarVehiculo(mantenimiento.getPlaca());

            cmbVehiculo.setEnabled(false);
            cmbTipo.setEnabled(false);
            txtFecha.setEnabled(false);
            cmbEstado.setEnabled(false);

            obtenerEstadoSeleccion(mantenimiento);

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudo cargar el mantenimiento: "
                    + e.getMessage());
        }
    }

    private void seleccionarVehiculo(String placa) {

        for (int i = 0; i < cmbVehiculo.getItemCount(); i++) {

            Vehiculo vehiculo = cmbVehiculo.getItemAt(i);

            if (vehiculo.getPlaca().equalsIgnoreCase(placa)) {
                cmbVehiculo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void finalizarMantenimiento() {

        if (idSeleccionado == null) {
            mostrarMensaje(
                    "Seleccione un mantenimiento de la tabla.");
            return;
        }

        String descripcion = txtDescripcion.getText().trim();
        String costoTexto = txtCosto.getText().trim();

        if (!Validador.esTextoValido(descripcion)) {
            mostrarMensaje("Ingrese una descripción válida.");
            txtDescripcion.requestFocus();
            return;
        }

        if (!Validador.esNumeroNoNegativo(costoTexto)) {
            mostrarMensaje("Ingrese un costo válido.");
            txtCosto.requestFocus();
            return;
        }

        try {
            double costo = Double.parseDouble(
                    costoTexto.replace(",", "."));

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Desea finalizar este mantenimiento?\n"
                    + "El vehículo volverá a estar disponible.",
                    "Confirmar finalización",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }

            mantenimientoController.finalizarMantenimiento(
                    idSeleccionado,
                    costo,
                    descripcion
            );

            cargarMantenimientos();
            cargarAlertas();
            limpiarCampos();

            mostrarMensaje(
                    "Mantenimiento finalizado correctamente.");

        } catch (NumberFormatException e) {
            mostrarError("El costo ingresado no es válido.");

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudo finalizar el mantenimiento: "
                    + e.getMessage());
        }
    }

    private void seleccionarAlerta() {

        int filaSeleccionada = tablaAlertas.getSelectedRow();

        if (filaSeleccionada == -1) {
            idAlertaSeleccionada = null;
            btnAtenderAlerta.setEnabled(false);
            return;
        }

        int filaModelo =
                tablaAlertas.convertRowIndexToModel(
                        filaSeleccionada);

        idAlertaSeleccionada =
                ((Number) modeloTablaAlertas.getValueAt(
                        filaModelo, 0)).intValue();

        btnAtenderAlerta.setEnabled(true);
    }

    private void atenderAlerta() {

        if (idAlertaSeleccionada == null) {
            mostrarMensaje(
                    "Seleccione una alerta de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea marcar esta alerta como atendida?",
                "Confirmar atención de alerta",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            mantenimientoController.atenderAlerta(
                    idAlertaSeleccionada);

            cargarAlertas();

            mostrarMensaje(
                    "La alerta fue atendida correctamente.");

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudo atender la alerta: "
                    + e.getMessage());
        }
    }

    private void eliminarMantenimiento() {
        mostrarMensaje(
                "La eliminación todavía no está disponible desde "
                + "el controlador de mantenimiento.");
    }

    public void limpiarCampos() {

        idSeleccionado = null;

        if (cmbVehiculo.getItemCount() > 0) {
            cmbVehiculo.setSelectedIndex(0);
        }

        txtDescripcion.setText("");
        txtFecha.setText("");
        txtCosto.setText("");

        cmbTipo.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);

        tablaMantenimientos.clearSelection();

        cmbVehiculo.setEnabled(true);
        cmbTipo.setEnabled(true);
        txtFecha.setEnabled(true);
        cmbEstado.setEnabled(true);

        restablecerBotones();

        txtDescripcion.requestFocus();
    }

    private void restablecerBotones() {

        btnRegistrar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnAtenderAlerta.setEnabled(false);
    }

    private void obtenerEstadoSeleccion(
            Mantenimiento mantenimiento) {

        btnRegistrar.setEnabled(false);
        btnEliminar.setEnabled(false);

        btnActualizar.setEnabled(
                mantenimiento.getEstado()
                        != EstadoMantenimiento.FINALIZADO);
    }

    private void mostrarMensaje(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "AutoRenta Express",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error - AutoRenta Express",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public JTable getTablaMantenimientos() {
        return tablaMantenimientos;
    }

    public JTable getTablaAlertas() {
        return tablaAlertas;
    }
}
