
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import pe.edu.utp.autorenta.application.controller.VehiculoController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.enums.EstadoVehiculo;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.util.Validador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehiculoPanel extends JPanel {

    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtKilometraje;
    private JTextField txtPrecio;
    private JTextField txtProximoMantenimiento;

    private JComboBox<TipoVehiculo> cmbTipo;
    private JComboBox<EstadoVehiculo> cmbEstado;

    private JTable tablaVehiculos;
    private DefaultTableModel modeloTabla;

    private JButton btnAgregar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private final VehiculoController vehiculoController;

    public VehiculoPanel(VehiculoController vehiculoController) {

        if (vehiculoController == null) {
            throw new IllegalArgumentException(
                    "El VehiculoController no puede ser nulo."
            );
        }

        this.vehiculoController = vehiculoController;

        configurarPanel();
        inicializarComponentes();
        cargarVehiculos();
    }

    private void configurarPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));
    }

    private void inicializarComponentes() {

        JLabel lblTitulo = new JLabel("GESTIÓN DE VEHÍCULOS");
        lblTitulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        lblTitulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        lblTitulo.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        );

        // FORMULARIO
        JPanel panelFormulario = new JPanel(
                new GridLayout(8, 2, 10, 10)
        );

        panelFormulario.setBackground(
                ConfiguracionApp.COLOR_BLANCO
        );

        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Datos del vehículo")
        );

        txtPlaca = new JTextField(15);
        txtMarca = new JTextField(15);
        txtModelo = new JTextField(15);
        txtKilometraje = new JTextField(15);
        txtPrecio = new JTextField(15);
        txtProximoMantenimiento = new JTextField(15);

        cmbTipo = new JComboBox<>(TipoVehiculo.values());
        cmbEstado = new JComboBox<>(EstadoVehiculo.values());

        panelFormulario.add(new JLabel("Placa:"));
        panelFormulario.add(txtPlaca);

        panelFormulario.add(new JLabel("Marca:"));
        panelFormulario.add(txtMarca);

        panelFormulario.add(new JLabel("Modelo:"));
        panelFormulario.add(txtModelo);

        panelFormulario.add(new JLabel("Tipo de vehículo:"));
        panelFormulario.add(cmbTipo);

        panelFormulario.add(new JLabel("Estado:"));
        panelFormulario.add(cmbEstado);

        panelFormulario.add(new JLabel("Kilometraje actual:"));
        panelFormulario.add(txtKilometraje);

        panelFormulario.add(new JLabel("Precio por día (S/):"));
        panelFormulario.add(txtPrecio);

        panelFormulario.add(new JLabel("Próximo mantenimiento (km):"));
        panelFormulario.add(txtProximoMantenimiento);

        // BOTONES
        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnAgregar = new JButton("Agregar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        configurarBoton(btnAgregar, ConfiguracionApp.COLOR_PRIMARIO);
        configurarBoton(btnActualizar, ConfiguracionApp.COLOR_SECUNDARIO);
        configurarBoton(btnEliminar, ConfiguracionApp.COLOR_ERROR);
        configurarBoton(btnLimpiar, ConfiguracionApp.COLOR_SECUNDARIO);

        btnAgregar.addActionListener(e -> agregarVehiculo());
        btnActualizar.addActionListener(e -> actualizarVehiculo());
        btnEliminar.addActionListener(e -> eliminarVehiculo());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        panelBotones.add(btnAgregar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        // PANEL SUPERIOR
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // TABLA
        String[] columnas = {
            "Placa",
            "Marca",
            "Modelo",
            "Tipo",
            "Estado",
            "Kilometraje",
            "Precio por día",
            "Próximo mantenimiento"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaVehiculos = new JTable(modeloTabla);

        tablaVehiculos.setRowHeight(28);
        tablaVehiculos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaVehiculos.getTableHeader().setFont(
                ConfiguracionApp.FUENTE_BOTON
        );

        tablaVehiculos.getTableHeader().setReorderingAllowed(false);

        tablaVehiculos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarVehiculoSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaVehiculos);

        scroll.setBorder(
                BorderFactory.createTitledBorder("Listado de vehículos")
        );

        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void configurarBoton(JButton boton, Color color) {

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // CARGAR VEHÍCULOS
    private void cargarVehiculos() {

        try {
            modeloTabla.setRowCount(0);

            List<Vehiculo> vehiculos =
                    vehiculoController.listarTodos();

            for (Vehiculo vehiculo : vehiculos) {
                agregarFila(vehiculo);
            }

        } catch (RuntimeException ex) {
            mostrarError(
                    "No se pudieron cargar los vehículos:\n"
                    + ex.getMessage()
            );
        }
    }

    // AGREGAR FILA
    private void agregarFila(Vehiculo vehiculo) {

        modeloTabla.addRow(new Object[]{
            vehiculo.getPlaca(),
            vehiculo.getMarca(),
            vehiculo.getModelo(),
            vehiculo.getTipo().getEtiqueta(),
            vehiculo.getEstado().getEtiqueta(),
            vehiculo.getKilometraje(),
            vehiculo.getPrecioBasePorDia(),
            vehiculo.getKilometrajeProximoMantenimiento()
        });
    }

    // REGISTRAR VEHÍCULO
    private void agregarVehiculo() {

        String placa = txtPlaca.getText().trim().toUpperCase();
        String marca = txtMarca.getText().trim();
        String nombreModelo = txtModelo.getText().trim();
        String kilometraje = txtKilometraje.getText().trim();
        String precio = txtPrecio.getText().trim();
        String proximo = txtProximoMantenimiento.getText().trim();

        if (!Validador.esPlacaValida(placa)) {
            mostrarMensaje("Ingrese una placa válida. Ejemplo: ABC-123.");
            txtPlaca.requestFocus();
            return;
        }

        if (!Validador.esTextoValido(marca)
                || !Validador.esTextoValido(nombreModelo)) {
            mostrarMensaje("Complete correctamente la marca y el modelo.");
            return;
        }

        if (!Validador.esNumeroNoNegativo(kilometraje)) {
            mostrarMensaje("Ingrese un kilometraje válido.");
            txtKilometraje.requestFocus();
            return;
        }

        if (!Validador.esNumeroPositivo(precio)) {
            mostrarMensaje("Ingrese un precio por día mayor que cero.");
            txtPrecio.requestFocus();
            return;
        }

        if (!Validador.esNumeroPositivo(proximo)) {
            mostrarMensaje("Ingrese un kilometraje de próximo mantenimiento válido.");
            txtProximoMantenimiento.requestFocus();
            return;
        }

        try {
            double km = Double.parseDouble(kilometraje);
            double precioDia = Double.parseDouble(precio);
            double kmProximo = Double.parseDouble(proximo);

            if (kmProximo <= km) {
                mostrarMensaje(
                        "El próximo mantenimiento debe ser mayor "
                        + "que el kilometraje actual."
                );
                txtProximoMantenimiento.requestFocus();
                return;
            }

            Vehiculo vehiculo = new Vehiculo(
                    placa,
                    marca,
                    nombreModelo,
                    (TipoVehiculo) cmbTipo.getSelectedItem(),
                    (EstadoVehiculo) cmbEstado.getSelectedItem(),
                    km,
                    precioDia,
                    kmProximo
            );

            vehiculoController.registrarVehiculo(vehiculo);

            cargarVehiculos();
            limpiarCampos();

            mostrarMensaje("Vehículo registrado correctamente.");

        } catch (NumberFormatException ex) {
            mostrarMensaje("Verifique que los valores numéricos sean correctos.");

        } catch (RuntimeException ex) {
            mostrarError(
                    "No se pudo registrar el vehículo:\n"
                    + ex.getMessage()
            );
        }
    }

    // CARGAR DATOS DEL VEHÍCULO SELECCIONADO
    private void cargarVehiculoSeleccionado() {

        int filaSeleccionada = tablaVehiculos.getSelectedRow();

        if (filaSeleccionada == -1) {
            return;
        }

        int fila = tablaVehiculos.convertRowIndexToModel(
                filaSeleccionada
        );

        String placa = modeloTabla.getValueAt(fila, 0).toString();

        try {
            Vehiculo vehiculo = vehiculoController.buscarPorPlaca(placa)
                    .orElse(null);

            if (vehiculo == null) {
                mostrarMensaje("No se encontró el vehículo seleccionado.");
                return;
            }

            txtPlaca.setText(vehiculo.getPlaca());
            txtMarca.setText(vehiculo.getMarca());
            txtModelo.setText(vehiculo.getModelo());
            txtKilometraje.setText(String.valueOf(vehiculo.getKilometraje()));
            txtPrecio.setText(String.valueOf(vehiculo.getPrecioBasePorDia()));
            txtProximoMantenimiento.setText(
                    String.valueOf(vehiculo.getKilometrajeProximoMantenimiento())
            );

            cmbTipo.setSelectedItem(vehiculo.getTipo());
            cmbEstado.setSelectedItem(vehiculo.getEstado());

            txtPlaca.setEditable(false);

        } catch (RuntimeException ex) {
            mostrarError("No se pudieron cargar los datos:\n" + ex.getMessage());
        }
    }

    // ACTUALIZAR VEHÍCULO
    private void actualizarVehiculo() {

        int filaSeleccionada = tablaVehiculos.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarMensaje("Seleccione un vehículo de la tabla para actualizar.");
            return;
        }

        String placa = txtPlaca.getText().trim().toUpperCase();
        String marca = txtMarca.getText().trim();
        String nombreModelo = txtModelo.getText().trim();
        String kilometraje = txtKilometraje.getText().trim();
        String precio = txtPrecio.getText().trim();
        String proximo = txtProximoMantenimiento.getText().trim();

        if (!Validador.esTextoValido(marca)
                || !Validador.esTextoValido(nombreModelo)) {
            mostrarMensaje("Complete correctamente la marca y el modelo.");
            return;
        }

        if (!Validador.esNumeroNoNegativo(kilometraje)) {
            mostrarMensaje("Ingrese un kilometraje válido.");
            return;
        }

        if (!Validador.esNumeroPositivo(precio)
                || !Validador.esNumeroPositivo(proximo)) {
            mostrarMensaje("Revise el precio y el próximo mantenimiento.");
            return;
        }

        try {
            int fila = tablaVehiculos.convertRowIndexToModel(filaSeleccionada);

            double kmAnterior = Double.parseDouble(
                    modeloTabla.getValueAt(fila, 5).toString()
            );

            double kmNuevo = Double.parseDouble(kilometraje);
            double precioDia = Double.parseDouble(precio);
            double kmProximo = Double.parseDouble(proximo);

            if (kmNuevo < kmAnterior) {
                mostrarMensaje("El kilometraje no puede ser menor al kilometraje registrado.");
                return;
            }

            Vehiculo vehiculo = new Vehiculo(
                    placa,
                    marca,
                    nombreModelo,
                    (TipoVehiculo) cmbTipo.getSelectedItem(),
                    (EstadoVehiculo) cmbEstado.getSelectedItem(),
                    kmNuevo,
                    precioDia,
                    kmProximo
            );

            vehiculoController.actualizarVehiculo(vehiculo);

            cargarVehiculos();
            limpiarCampos();

            mostrarMensaje("Vehículo actualizado correctamente.");

        } catch (NumberFormatException ex) {
            mostrarMensaje("Verifique que los valores numéricos sean correctos.");

        } catch (RuntimeException ex) {
            mostrarError(
                    "No se pudo actualizar el vehículo:\n"
                    + ex.getMessage()
            );
        }
    }

    // ELIMINAR VEHÍCULO
    private void eliminarVehiculo() {

        int filaSeleccionada = tablaVehiculos.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarMensaje("Seleccione un vehículo de la tabla.");
            return;
        }

        int fila = tablaVehiculos.convertRowIndexToModel(
                filaSeleccionada
        );

        String placa = modeloTabla.getValueAt(fila, 0).toString();

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar el vehículo con placa "
                + placa + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                vehiculoController.eliminarVehiculo(placa);

                cargarVehiculos();
                limpiarCampos();

                mostrarMensaje("Vehículo eliminado correctamente.");

            } catch (RuntimeException ex) {
                mostrarError(
                        "No se pudo eliminar el vehículo:\n"
                        + ex.getMessage()
                );
            }
        }
    }

    // LIMPIAR CAMPOS
    public void limpiarCampos() {

        txtPlaca.setEditable(true);

        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtKilometraje.setText("");
        txtPrecio.setText("");
        txtProximoMantenimiento.setText("");

        cmbTipo.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);

        tablaVehiculos.clearSelection();

        txtPlaca.requestFocusInWindow();
    }

    // MENSAJES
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
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public JTable getTablaVehiculos() {
        return tablaVehiculos;
    }
}
