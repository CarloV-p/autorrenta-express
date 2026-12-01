
package pe.edu.utp.autorenta.vista.swing.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import pe.edu.utp.autorenta.application.controller.ClienteController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.util.Validador;

public class ClientePanel extends JPanel {

    private final ClienteController clienteController;

    private JTextField txtNombre;
    private JTextField txtDni;
    private JTextField txtTelefono;

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    private JButton btnAgregar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ClientePanel(ClienteController clienteController) {

        if (clienteController == null) {
            throw new IllegalArgumentException(
                    "El ClienteController no puede ser nulo."
            );
        }

        this.clienteController = clienteController;

        configurarPanel();
        inicializarComponentes();
        configurarEventos();
        actualizarEstadoBotones();
        cargarClientes();
    }

    private void configurarPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));
    }

    private void inicializarComponentes() {

        JLabel lblTitulo = new JLabel("GESTIÓN DE CLIENTES");

        lblTitulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        lblTitulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);
        lblTitulo.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        );

        JPanel panelFormulario = new JPanel(
                new GridLayout(3, 2, 10, 10)
        );

        panelFormulario.setBackground(
                ConfiguracionApp.COLOR_BLANCO
        );

        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Datos del cliente")
        );

        txtNombre = new JTextField(15);
        txtDni = new JTextField(15);
        txtTelefono = new JTextField(15);

        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("DNI:"));
        panelFormulario.add(txtDni);

        panelFormulario.add(new JLabel("Teléfono:"));
        panelFormulario.add(txtTelefono);

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnAgregar = new JButton("Agregar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        configurarBoton(
                btnAgregar,
                ConfiguracionApp.COLOR_PRIMARIO
        );

        configurarBoton(
                btnModificar,
                ConfiguracionApp.COLOR_SECUNDARIO
        );

        configurarBoton(
                btnEliminar,
                ConfiguracionApp.COLOR_ERROR
        );

        configurarBoton(
                btnLimpiar,
                ConfiguracionApp.COLOR_SECUNDARIO
        );

        panelBotones.add(btnAgregar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelSuperior = new JPanel(
                new BorderLayout(5, 5)
        );

        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        String[] columnas = {
            "ID",
            "Nombre",
            "DNI",
            "Teléfono"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setRowHeight(28);

        tablaClientes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaClientes.getTableHeader().setFont(
                ConfiguracionApp.FUENTE_BOTON
        );

        tablaClientes.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaClientes);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder("Listado de clientes")
        );

        // El ID se conserva en el modelo, pero no se muestra.
        tablaClientes.getColumnModel().getColumn(0).setMinWidth(0);
        tablaClientes.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaClientes.getColumnModel().getColumn(0).setWidth(0);

        add(panelSuperior, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
    }

    private void configurarBoton(JButton boton, Color color) {

        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarEventos() {

        btnAgregar.addActionListener(e -> agregarCliente());
        btnModificar.addActionListener(e -> modificarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tablaClientes.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                cargarDatosSeleccionados();
                actualizarEstadoBotones();
            }
        });
    }

    private void actualizarEstadoBotones() {

        boolean seleccionado = tablaClientes != null
                && tablaClientes.getSelectedRow() != -1;

        btnModificar.setEnabled(seleccionado);
        btnEliminar.setEnabled(seleccionado);
    }

    private void agregarCliente() {

        if (!validarDatos()) {
            return;
        }

        try {

            String nombre = txtNombre.getText().trim();
            String dni = txtDni.getText().trim();
            String telefono = txtTelefono.getText().trim();

            Optional<Cliente> existente =
                    clienteController.buscarPorDni(dni);

            if (existente.isPresent()) {
                mostrarMensaje(
                        "Ya existe un cliente con ese DNI.",
                        "Advertencia",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Cliente cliente = new Cliente(
                    0,
                    nombre,
                    dni,
                    telefono
            );

            clienteController.registrarCliente(cliente);

            mostrarMensaje(
                    "Cliente registrado correctamente.",
                    "AutoRenta Express",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarClientes();
            limpiarFormulario();

        } catch (Exception ex) {
            mostrarError("No se pudo registrar el cliente.", ex);
        }
    }

    private void modificarCliente() {

        int filaSeleccionada = tablaClientes.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarMensaje(
                    "Seleccione un cliente de la tabla.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!validarDatos()) {
            return;
        }

        try {

            int fila = tablaClientes.convertRowIndexToModel(
                    filaSeleccionada
            );

            int id = Integer.parseInt(
                    modeloTabla.getValueAt(fila, 0).toString()
            );

            String nombre = txtNombre.getText().trim();
            String dni = txtDni.getText().trim();
            String telefono = txtTelefono.getText().trim();

            Optional<Cliente> existente =
                    clienteController.buscarPorDni(dni);

            if (existente.isPresent()
                    && existente.get().getIdCliente() != id) {

                mostrarMensaje(
                        "El DNI ingresado pertenece a otro cliente.",
                        "Advertencia",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Cliente cliente = new Cliente(
                    id,
                    nombre,
                    dni,
                    telefono
            );

            clienteController.modificarCliente(cliente);

            mostrarMensaje(
                    "Cliente modificado correctamente.",
                    "AutoRenta Express",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarClientes();
            limpiarFormulario();

        } catch (Exception ex) {
            mostrarError("No se pudo modificar el cliente.", ex);
        }
    }

    private void eliminarCliente() {

        int filaSeleccionada = tablaClientes.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarMensaje(
                    "Seleccione un cliente de la tabla.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este cliente?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int fila = tablaClientes.convertRowIndexToModel(
                    filaSeleccionada
            );

            int id = Integer.parseInt(
                    modeloTabla.getValueAt(fila, 0).toString()
            );

            clienteController.eliminarCliente(id);

            mostrarMensaje(
                    "Cliente eliminado correctamente.",
                    "AutoRenta Express",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarClientes();
            limpiarFormulario();

        } catch (Exception ex) {
            mostrarError(
                    "No se pudo eliminar el cliente. "
                    + "Es posible que tenga contratos asociados.",
                    ex
            );
        }
    }

    private void cargarClientes() {

        try {

            // Primero se obtiene la información.
            // Así se evita borrar la tabla si ocurre un error.
            List<Cliente> clientes = clienteController.listarTodos();

            modeloTabla.setRowCount(0);

            if (clientes != null) {
                for (Cliente cliente : clientes) {

                    if (cliente == null) {
                        continue;
                    }

                    modeloTabla.addRow(new Object[]{
                        cliente.getIdCliente(),
                        cliente.getNombre(),
                        cliente.getDni(),
                        cliente.getTelefono()
                    });
                }
            }

            actualizarEstadoBotones();

        } catch (Exception ex) {
            mostrarError("No se pudieron cargar los clientes.", ex);
        }
    }

    private void cargarDatosSeleccionados() {

        int filaSeleccionada = tablaClientes.getSelectedRow();

        if (filaSeleccionada == -1) {
            return;
        }

        int fila = tablaClientes.convertRowIndexToModel(
                filaSeleccionada
        );

        txtNombre.setText(
                modeloTabla.getValueAt(fila, 1).toString()
        );

        txtDni.setText(
                modeloTabla.getValueAt(fila, 2).toString()
        );

        txtTelefono.setText(
                modeloTabla.getValueAt(fila, 3).toString()
        );
    }

    private boolean validarDatos() {

        String nombre = txtNombre.getText().trim();
        String dni = txtDni.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (nombre.isEmpty() || dni.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje(
                    "Complete todos los campos.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        if (!Validador.esTextoValido(nombre)) {
            mostrarMensaje(
                    "Ingrese un nombre válido.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            txtNombre.requestFocusInWindow();
            return false;
        }

        if (!Validador.esDniValido(dni)) {
            mostrarMensaje(
                    "Ingrese un DNI válido de 8 dígitos.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            txtDni.requestFocusInWindow();
            return false;
        }

        if (!Validador.esTelefonoValido(telefono)) {
            mostrarMensaje(
                    "Ingrese un número de teléfono válido.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            txtTelefono.requestFocusInWindow();
            return false;
        }

        return true;
    }

    private void limpiarFormulario() {

        txtNombre.setText("");
        txtDni.setText("");
        txtTelefono.setText("");

        tablaClientes.clearSelection();

        actualizarEstadoBotones();
        txtNombre.requestFocusInWindow();
    }

    private void mostrarMensaje(
            String mensaje,
            String titulo,
            int tipo
    ) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                tipo
        );
    }

    private void mostrarError(String mensaje, Exception ex) {

        String detalle = ex.getMessage() == null
                ? "Sin información adicional."
                : ex.getMessage();

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\nDetalle: " + detalle,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
