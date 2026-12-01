
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;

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

import pe.edu.utp.autorenta.application.controller.CoberturaController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.enums.TipoCobertura;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;

public class CoberturaPanel extends JPanel {

    private final CoberturaController coberturaController;

    private JComboBox<TipoCobertura> cmbTipo;
    private JTextField txtNombre;
    private JTextField txtCosto;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnRecargar;

    private int idSeleccionado = -1;

    public CoberturaPanel(CoberturaController coberturaController) {

        if (coberturaController == null) {
            throw new IllegalArgumentException(
                    "El CoberturaController no puede ser nulo."
            );
        }

        this.coberturaController = coberturaController;

        inicializarComponentes();
        cargarCoberturas();
    }

    // ================= INTERFAZ =================

    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel(
                "GESTIÓN DE COBERTURAS Y EXTRAS"
        );

        titulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        titulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        JPanel panelSuperior = new JPanel(
                new BorderLayout(10, 10)
        );

        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);
        panelSuperior.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(
                new GridLayout(3, 2, 10, 10)
        );

        formulario.setBackground(ConfiguracionApp.COLOR_BLANCO);
        formulario.setBorder(
                BorderFactory.createTitledBorder(
                        "Datos de la cobertura"
                )
        );

        cmbTipo = new JComboBox<>(TipoCobertura.values());
        txtNombre = new JTextField();
        txtCosto = new JTextField();

        JLabel lblTipo = new JLabel("Tipo de cobertura:");
        JLabel lblNombre = new JLabel("Nombre:");
        JLabel lblCosto = new JLabel("Costo por día (S/):");

        lblTipo.setFont(ConfiguracionApp.FUENTE_NORMAL);
        lblNombre.setFont(ConfiguracionApp.FUENTE_NORMAL);
        lblCosto.setFont(ConfiguracionApp.FUENTE_NORMAL);

        cmbTipo.setFont(ConfiguracionApp.FUENTE_NORMAL);
        txtNombre.setFont(ConfiguracionApp.FUENTE_NORMAL);
        txtCosto.setFont(ConfiguracionApp.FUENTE_NORMAL);

        txtNombre.setToolTipText(
                "Ingrese el nombre de la cobertura."
        );

        txtCosto.setToolTipText(
                "Ingrese un costo numérico. Puede usar punto o coma decimal."
        );

        formulario.add(lblTipo);
        formulario.add(cmbTipo);
        formulario.add(lblNombre);
        formulario.add(txtNombre);
        formulario.add(lblCosto);
        formulario.add(txtCosto);

        panelSuperior.add(formulario, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        // Tabla de coberturas.
        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Tipo",
                    "Nombre",
                    "Costo por día (S/)"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabla.setRowHeight(28);
        tabla.setFont(ConfiguracionApp.FUENTE_NORMAL);
        tabla.setBackground(ConfiguracionApp.COLOR_BLANCO);
        tabla.setForeground(ConfiguracionApp.COLOR_TEXTO);
        tabla.setGridColor(new Color(220, 225, 230));

        tabla.getTableHeader().setFont(
                ConfiguracionApp.FUENTE_BOTON
        );

        tabla.getTableHeader().setBackground(
                ConfiguracionApp.COLOR_PRIMARIO
        );

        tabla.getTableHeader().setForeground(
                ConfiguracionApp.COLOR_BLANCO
        );

        tabla.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tabla);

        scrollTabla.getViewport().setBackground(
                ConfiguracionApp.COLOR_BLANCO
        );

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder(
                        "Listado de coberturas"
                )
        );

        add(scrollTabla, BorderLayout.CENTER);

        // Botones.
        JPanel panelBotones = new JPanel();

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnRegistrar = new JButton("Registrar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        btnRecargar = new JButton("Recargar");

        configurarBoton(
                btnRegistrar,
                ConfiguracionApp.COLOR_PRIMARIO
        );

        configurarBoton(
                btnActualizar,
                ConfiguracionApp.COLOR_SECUNDARIO
        );

        configurarBoton(
                btnEliminar,
                ConfiguracionApp.COLOR_ERROR
        );

        configurarBoton(
                btnLimpiar,
                new Color(127, 140, 141)
        );

        configurarBoton(
                btnRecargar,
                ConfiguracionApp.COLOR_EXITO
        );

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnRecargar);

        add(panelBotones, BorderLayout.SOUTH);

        restablecerBotones();

        // Eventos.
        btnRegistrar.addActionListener(
                e -> registrarCobertura()
        );

        btnActualizar.addActionListener(
                e -> actualizarCobertura()
        );

        btnEliminar.addActionListener(
                e -> eliminarCobertura()
        );

        btnLimpiar.addActionListener(
                e -> limpiarFormulario()
        );

        btnRecargar.addActionListener(
                e -> cargarCoberturas()
        );

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarCobertura();
            }
        });
    }

    // ================= ESTILO DE BOTONES =================

    private void configurarBoton(JButton boton, Color color) {

        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(ConfiguracionApp.COLOR_BLANCO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // ================= ESTADO DE BOTONES =================

    private void restablecerBotones() {

        btnRegistrar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private void activarBotonesSeleccion() {

        btnRegistrar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    // ================= VALIDAR DATOS =================

    private boolean validarNombre() {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            mostrarError("Ingresa el nombre de la cobertura.");
            txtNombre.requestFocusInWindow();
            return false;
        }

        return true;
    }

    private Double obtenerCosto() {

        String costoTexto = txtCosto.getText()
                .trim()
                .replace(",", ".");

        if (costoTexto.isEmpty()) {
            mostrarError("Ingresa el costo por día.");
            txtCosto.requestFocusInWindow();
            return null;
        }

        try {

            double costo = Double.parseDouble(costoTexto);

            if (!Double.isFinite(costo) || costo < 0) {
                mostrarError(
                        "El costo debe ser un número válido y no negativo."
                );

                txtCosto.requestFocusInWindow();
                return null;
            }

            return costo;

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingresa un costo numérico válido."
            );

            txtCosto.requestFocusInWindow();
            return null;
        }
    }

    // ================= CARGAR COBERTURAS =================

    private void cargarCoberturas() {

        try {

            // Primero se consulta la información.
            List<CoberturaSeguro> coberturas =
                    coberturaController.listarCoberturas();

            // La tabla se limpia solo si la consulta fue exitosa.
            modeloTabla.setRowCount(0);

            for (CoberturaSeguro cobertura : coberturas) {

                modeloTabla.addRow(new Object[]{
                    cobertura.getIdCobertura(),
                    cobertura.getTipo().getEtiqueta(),
                    cobertura.getNombre(),
                    cobertura.getCostoPorDia()
                });
            }

        } catch (RuntimeException ex) {

            mostrarError(
                    "No se pudieron cargar las coberturas:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= REGISTRAR =================

    private void registrarCobertura() {

        TipoCobertura tipo =
                (TipoCobertura) cmbTipo.getSelectedItem();

        if (tipo == null) {
            mostrarError("Selecciona un tipo de cobertura.");
            cmbTipo.requestFocusInWindow();
            return;
        }

        if (!validarNombre()) {
            return;
        }

        Double costo = obtenerCosto();

        if (costo == null) {
            return;
        }

        try {

            String nombre = txtNombre.getText().trim();

            CoberturaSeguro cobertura =
                    new CoberturaSeguro(tipo, nombre, costo);

            coberturaController.registrarCobertura(cobertura);

            JOptionPane.showMessageDialog(
                    this,
                    "Cobertura registrada correctamente.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarFormulario();
            cargarCoberturas();

        } catch (RuntimeException ex) {

            mostrarError(
                    "No se pudo registrar la cobertura:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= SELECCIONAR =================

    private void seleccionarCobertura() {

        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            limpiarFormulario();
            return;
        }

        try {

            int filaModelo = tabla.convertRowIndexToModel(fila);

            idSeleccionado = Integer.parseInt(
                    modeloTabla.getValueAt(filaModelo, 0).toString()
            );

            Optional<CoberturaSeguro> resultado =
                    coberturaController.buscarCoberturaPorId(
                            idSeleccionado
                    );

            if (resultado.isEmpty()) {

                mostrarError(
                        "No se encontró la cobertura seleccionada."
                );

                limpiarFormulario();
                cargarCoberturas();
                return;
            }

            CoberturaSeguro cobertura = resultado.get();

            cmbTipo.setSelectedItem(cobertura.getTipo());
            txtNombre.setText(cobertura.getNombre());

            txtCosto.setText(
                    String.valueOf(cobertura.getCostoPorDia())
            );

            // Se conserva el tipo seleccionado durante la actualización.
            cmbTipo.setEnabled(false);

            activarBotonesSeleccion();

        } catch (RuntimeException ex) {

            mostrarError(
                    "No se pudo seleccionar la cobertura:\n"
                    + ex.getMessage()
            );

            limpiarFormulario();
        }
    }

    // ================= ACTUALIZAR =================

    private void actualizarCobertura() {

        if (idSeleccionado == -1) {
            mostrarError("Selecciona una cobertura de la tabla.");
            return;
        }

        if (!validarNombre()) {
            return;
        }

        Double costo = obtenerCosto();

        if (costo == null) {
            return;
        }

        try {

            Optional<CoberturaSeguro> resultado =
                    coberturaController.buscarCoberturaPorId(
                            idSeleccionado
                    );

            if (resultado.isEmpty()) {

                mostrarError("La cobertura ya no existe.");

                limpiarFormulario();
                cargarCoberturas();
                return;
            }

            CoberturaSeguro cobertura = resultado.get();

            cobertura.setNombre(txtNombre.getText().trim());
            cobertura.setCostoPorDia(costo);

            coberturaController.actualizarCobertura(cobertura);

            JOptionPane.showMessageDialog(
                    this,
                    "Cobertura actualizada correctamente.",
                    "Actualización exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarFormulario();
            cargarCoberturas();

        } catch (RuntimeException ex) {

            mostrarError(
                    "No se pudo actualizar la cobertura:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= ELIMINAR =================

    private void eliminarCobertura() {

        if (idSeleccionado == -1) {
            mostrarError("Selecciona una cobertura de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de eliminar esta cobertura?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            coberturaController.eliminarCobertura(
                    idSeleccionado
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Cobertura eliminada correctamente.",
                    "Eliminación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarFormulario();
            cargarCoberturas();

        } catch (RuntimeException ex) {

            mostrarError(
                    "No se pudo eliminar la cobertura.\n"
                    + "Es posible que esté asociada a un contrato.\n\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= LIMPIAR FORMULARIO =================

    private void limpiarFormulario() {

        idSeleccionado = -1;

        cmbTipo.setEnabled(true);
        cmbTipo.setSelectedIndex(0);

        txtNombre.setText("");
        txtCosto.setText("");

        restablecerBotones();

        if (tabla.getSelectedRow() != -1) {
            tabla.clearSelection();
        }
    }

    // ================= MENSAJES =================

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Módulo de Coberturas",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public JTable getTabla() {
        return tabla;
    }
}
