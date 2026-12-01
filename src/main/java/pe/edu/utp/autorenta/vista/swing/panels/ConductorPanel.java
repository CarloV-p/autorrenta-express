
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import pe.edu.utp.autorenta.application.controller.ConductorController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.util.Validador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class ConductorPanel extends JPanel {

    private JTextField txtDni;
    private JTextField txtNombre;
    private JTextField txtLicencia;
    private JTextField txtVencimiento;

    private JTable tablaConductores;
    private DefaultTableModel modeloTabla;

    private JButton btnAgregar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private final ConductorController conductorController;

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    // El controlador se recibe desde MainFrame.
    public ConductorPanel(ConductorController conductorController) {

        if (conductorController == null) {
            throw new IllegalArgumentException(
                    "ConductorController no puede ser nulo."
            );
        }

        this.conductorController = conductorController;

        configurarPanel();
        inicializarComponentes();
        cargarConductores();
    }

    private void configurarPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    private void inicializarComponentes() {

        JLabel lblTitulo = new JLabel("GESTIÓN DE CONDUCTORES");
        lblTitulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        lblTitulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        JPanel panelFormulario = new JPanel(
                new GridLayout(4, 2, 10, 10)
        );

        panelFormulario.setBackground(ConfiguracionApp.COLOR_BLANCO);
        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Datos del conductor")
        );

        txtDni = new JTextField(20);
        txtNombre = new JTextField(20);
        txtLicencia = new JTextField(20);
        txtVencimiento = new JTextField(20);

        JLabel lblDni = new JLabel("DNI:");
        JLabel lblNombre = new JLabel("Nombre completo:");
        JLabel lblLicencia = new JLabel("Número de licencia:");
        JLabel lblVencimiento = new JLabel("Vencimiento de licencia:");

        JLabel[] etiquetas = {
            lblDni, lblNombre, lblLicencia, lblVencimiento
        };

        JTextField[] campos = {
            txtDni, txtNombre, txtLicencia, txtVencimiento
        };

        for (JLabel etiqueta : etiquetas) {
            etiqueta.setFont(ConfiguracionApp.FUENTE_NORMAL);
        }

        for (JTextField campo : campos) {
            campo.setFont(ConfiguracionApp.FUENTE_NORMAL);
        }

        txtVencimiento.setToolTipText(
                "Formato: dd/MM/aaaa. Puede dejarse vacío."
        );

        panelFormulario.add(lblDni);
        panelFormulario.add(txtDni);

        panelFormulario.add(lblNombre);
        panelFormulario.add(txtNombre);

        panelFormulario.add(lblLicencia);
        panelFormulario.add(txtLicencia);

        panelFormulario.add(lblVencimiento);
        panelFormulario.add(txtVencimiento);

        // Botones.
        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnAgregar = new JButton("Agregar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        configurarBoton(btnAgregar, ConfiguracionApp.COLOR_PRIMARIO);
        configurarBoton(btnModificar, ConfiguracionApp.COLOR_SECUNDARIO);
        configurarBoton(btnEliminar, ConfiguracionApp.COLOR_ERROR);
        configurarBoton(btnLimpiar, new Color(127, 140, 141));

        panelBotones.add(btnAgregar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Tabla.
        String[] columnas = {
            "ID",
            "DNI",
            "Nombre",
            "Número de licencia",
            "Vencimiento",
            "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaConductores = new JTable(modeloTabla);

        tablaConductores.setRowHeight(28);
        tablaConductores.setFont(ConfiguracionApp.FUENTE_NORMAL);
        tablaConductores.setBackground(ConfiguracionApp.COLOR_BLANCO);
        tablaConductores.setForeground(ConfiguracionApp.COLOR_TEXTO);
        tablaConductores.setGridColor(new Color(220, 225, 230));

        tablaConductores.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaConductores.getTableHeader().setFont(
                ConfiguracionApp.FUENTE_BOTON
        );

        tablaConductores.getTableHeader().setBackground(
                ConfiguracionApp.COLOR_PRIMARIO
        );

        tablaConductores.getTableHeader().setForeground(
                ConfiguracionApp.COLOR_BLANCO
        );

        tablaConductores.getTableHeader().setReorderingAllowed(false);

        // Ocultar el ID visualmente, conservándolo en el modelo.
        tablaConductores.removeColumn(
                tablaConductores.getColumnModel().getColumn(0)
        );

        tablaConductores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarConductorSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaConductores);
        scroll.getViewport().setBackground(ConfiguracionApp.COLOR_BLANCO);
        scroll.setBorder(
                BorderFactory.createTitledBorder("Listado de conductores")
        );

        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Eventos.
        btnAgregar.addActionListener(e -> agregarConductor());
        btnModificar.addActionListener(e -> modificarConductor());
        btnEliminar.addActionListener(e -> eliminarConductor());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        restablecerBotones();
    }

    private void configurarBoton(JButton boton, Color color) {

        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(ConfiguracionApp.COLOR_BLANCO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void restablecerBotones() {

        btnAgregar.setEnabled(true);
        btnModificar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private void obtenerEstadoSeleccion() {

        btnAgregar.setEnabled(false);
        btnModificar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private LocalDate obtenerFechaVencimiento() {

        String fecha = txtVencimiento.getText().trim();

        if (fecha.isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(fecha, formatoFecha);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "La fecha debe tener el formato dd/MM/aaaa y ser válida."
            );
        }
    }

    private boolean validarDatos() {

        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String licencia = txtLicencia.getText().trim();

        if (!Validador.esDniValido(dni)) {
            mostrarMensaje("El DNI debe tener exactamente 8 dígitos.");
            txtDni.requestFocus();
            return false;
        }

        if (!Validador.esTextoValido(nombre)) {
            mostrarMensaje("Ingrese el nombre del conductor.");
            txtNombre.requestFocus();
            return false;
        }

        if (!Validador.esTextoValido(licencia)) {
            mostrarMensaje("Ingrese el número de licencia.");
            txtLicencia.requestFocus();
            return false;
        }

        try {
            obtenerFechaVencimiento();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
            txtVencimiento.requestFocus();
            return false;
        }

        return true;
    }

    private boolean datosDuplicados(
            String dni, String licencia, int idActual) {

        var conductorDni = conductorController.buscarPorDni(dni);

        if (conductorDni.isPresent()
                && conductorDni.get().getIdConductor() != idActual) {
            mostrarMensaje("Ya existe un conductor con ese DNI.");
            txtDni.requestFocus();
            return true;
        }

        var conductorLicencia =
                conductorController.buscarPorNroLicencia(licencia);

        if (conductorLicencia.isPresent()
                && conductorLicencia.get().getIdConductor() != idActual) {
            mostrarMensaje("Ya existe un conductor con esa licencia.");
            txtLicencia.requestFocus();
            return true;
        }

        return false;
    }

    private void agregarConductor() {

        if (!validarDatos()) {
            return;
        }

        try {
            String dni = txtDni.getText().trim();
            String nombre = txtNombre.getText().trim();
            String licencia = txtLicencia.getText().trim();

            if (datosDuplicados(dni, licencia, -1)) {
                return;
            }

            Conductor conductor = new Conductor(
                    dni,
                    nombre,
                    licencia,
                    obtenerFechaVencimiento()
            );

            conductorController.registrar(conductor);

            cargarConductores();
            limpiarCampos();

            mostrarMensaje("Conductor registrado correctamente.");

        } catch (RuntimeException ex) {
            mostrarError("No se pudo registrar el conductor.", ex);
        }
    }

    private void cargarConductores() {

        try {
            // Consultar primero para no borrar la tabla si ocurre un error.
            var conductores = conductorController.listarTodos();

            modeloTabla.setRowCount(0);

            for (Conductor conductor : conductores) {

                LocalDate vencimiento =
                        conductor.getFechaVencimientoLicencia();

                String fecha = vencimiento == null
                        ? "No registrada"
                        : vencimiento.format(formatoFecha);

                String estado;

                if (vencimiento == null) {
                    estado = "Sin fecha";
                } else if (conductor.licenciaVigente(LocalDate.now())) {
                    estado = "Vigente";
                } else {
                    estado = "Vencida";
                }

                modeloTabla.addRow(new Object[]{
                    conductor.getIdConductor(),
                    conductor.getDni(),
                    conductor.getNombre(),
                    conductor.getNroLicencia(),
                    fecha,
                    estado
                });
            }

        } catch (RuntimeException ex) {
            mostrarError("No se pudieron cargar los conductores.", ex);
        }
    }

    private void cargarConductorSeleccionado() {

        int fila = tablaConductores.getSelectedRow();

        if (fila == -1) {
            return;
        }

        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        txtDni.setText(
                modeloTabla.getValueAt(filaModelo, 1).toString()
        );

        txtNombre.setText(
                modeloTabla.getValueAt(filaModelo, 2).toString()
        );

        txtLicencia.setText(
                modeloTabla.getValueAt(filaModelo, 3).toString()
        );

        Object fecha = modeloTabla.getValueAt(filaModelo, 4);

        txtVencimiento.setText(
                fecha.toString().equals("No registrada")
                        ? ""
                        : fecha.toString()
        );

        obtenerEstadoSeleccion();
    }

    private void modificarConductor() {

        int fila = tablaConductores.getSelectedRow();

        if (fila == -1) {
            mostrarMensaje("Seleccione un conductor de la tabla.");
            return;
        }

        if (!validarDatos()) {
            return;
        }

        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        int idConductor = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        try {
            String dni = txtDni.getText().trim();
            String nombre = txtNombre.getText().trim();
            String licencia = txtLicencia.getText().trim();

            if (datosDuplicados(dni, licencia, idConductor)) {
                return;
            }

            Conductor conductor = new Conductor(
                    idConductor,
                    dni,
                    nombre,
                    licencia,
                    obtenerFechaVencimiento()
            );

            conductorController.actualizar(conductor);

            cargarConductores();
            limpiarCampos();

            mostrarMensaje("Conductor modificado correctamente.");

        } catch (RuntimeException ex) {
            mostrarError("No se pudo modificar el conductor.", ex);
        }
    }

    private void eliminarConductor() {

        int fila = tablaConductores.getSelectedRow();

        if (fila == -1) {
            mostrarMensaje("Seleccione un conductor de la tabla.");
            return;
        }

        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        int idConductor = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este conductor?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {

            try {
                conductorController.eliminar(idConductor);

                cargarConductores();
                limpiarCampos();

                mostrarMensaje("Conductor eliminado correctamente.");

            } catch (RuntimeException ex) {
                mostrarError(
                        "No se pudo eliminar el conductor. "
                        + "Puede estar relacionado con contratos.",
                        ex
                );
            }
        }
    }

    public void limpiarCampos() {

        txtDni.setText("");
        txtNombre.setText("");
        txtLicencia.setText("");
        txtVencimiento.setText("");

        tablaConductores.clearSelection();

        restablecerBotones();

        txtDni.requestFocusInWindow();
    }

    private void mostrarMensaje(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "AutoRenta Express",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void mostrarError(String mensaje, RuntimeException ex) {

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\nDetalle: " + ex.getMessage(),
                "Error de AutoRenta Express",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public JTable getTablaConductores() {
        return tablaConductores;
    }
}
