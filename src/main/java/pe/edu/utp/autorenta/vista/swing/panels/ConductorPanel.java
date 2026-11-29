/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

// IMPORTACIONES DE CONFIGURACIÓN, MODELO, DAO Y VALIDACIONES
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.config.ConexionBD;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;
import pe.edu.utp.autorenta.persistence.dao.impl.ConductorDAOImpl;
import pe.edu.utp.autorenta.util.Validador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// PANEL PRINCIPAL PARA LA GESTIÓN DE CONDUCTORES
public class ConductorPanel extends JPanel {

    // CAMPOS DEL FORMULARIO
    private JTextField txtDni;
    private JTextField txtNombre;
    private JTextField txtLicencia;
    private JTextField txtVencimiento;

    // COMPONENTES DE LA TABLA
    private JTable tablaConductores;
    private DefaultTableModel modeloTabla;

    // BOTONES PARA LAS OPERACIONES CRUD
    private JButton btnAgregar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    // OBJETO PARA ACCEDER A LAS OPERACIONES DE CONDUCTORES
    private final ConductorDAO conductorDAO;

    // FORMATO UTILIZADO PARA INGRESAR Y MOSTRAR FECHAS
    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    // CONSTRUCTOR DEL PANEL
    public ConductorPanel() {
        conductorDAO = new ConductorDAOImpl(new ConexionBD());

        configurarPanel();
        inicializarComponentes();
        cargarConductores();
    }

    // CONFIGURAR LA DISTRIBUCIÓN Y APARIENCIA DEL PANEL
    private void configurarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    // CREAR E INICIALIZAR LOS COMPONENTES DE LA INTERFAZ
    private void inicializarComponentes() {

        // TÍTULO DEL MÓDULO
        JLabel lblTitulo = new JLabel("GESTIÓN DE CONDUCTORES");
        lblTitulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        lblTitulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        lblTitulo.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        );

        // FORMULARIO PARA INGRESAR LOS DATOS DEL CONDUCTOR
        JPanel panelFormulario = new JPanel(
                new GridLayout(4, 2, 10, 12)
        );

        panelFormulario.setBackground(ConfiguracionApp.COLOR_BLANCO);
        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Datos del conductor")
        );

        // CREAR LOS CAMPOS DE TEXTO
        txtDni = new JTextField(20);
        txtNombre = new JTextField(20);
        txtLicencia = new JTextField(20);
        txtVencimiento = new JTextField(20);

        // INDICAR EL FORMATO DE LA FECHA
        txtVencimiento.setToolTipText(
                "Formato: dd/MM/aaaa. Puede dejarse vacío."
        );

        // AGREGAR LAS ETIQUETAS Y LOS CAMPOS AL FORMULARIO
        panelFormulario.add(new JLabel("DNI:"));
        panelFormulario.add(txtDni);

        panelFormulario.add(new JLabel("Nombre completo:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Número de licencia:"));
        panelFormulario.add(txtLicencia);

        panelFormulario.add(new JLabel("Vencimiento de licencia:"));
        panelFormulario.add(txtVencimiento);

        // CREAR LOS BOTONES DE OPERACIONES
        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        panelBotones.setBackground(ConfiguracionApp.COLOR_FONDO);

        btnAgregar = new JButton("Agregar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        // ASIGNAR COLORES A LOS BOTONES
        btnAgregar.setBackground(ConfiguracionApp.COLOR_PRIMARIO);
        btnModificar.setBackground(ConfiguracionApp.COLOR_EXITO);
        btnEliminar.setBackground(ConfiguracionApp.COLOR_ERROR);
        btnLimpiar.setBackground(ConfiguracionApp.COLOR_SECUNDARIO);

        btnAgregar.setForeground(Color.WHITE);
        btnModificar.setForeground(Color.WHITE);
        btnEliminar.setForeground(Color.WHITE);
        btnLimpiar.setForeground(Color.WHITE);

        // CONFIGURAR LA APARIENCIA Y EL CURSOR DE LOS BOTONES
        JButton[] botones = {
            btnAgregar, btnModificar, btnEliminar, btnLimpiar
        };

        for (JButton boton : botones) {
            boton.setFocusPainted(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        // ASIGNAR LAS ACCIONES A CADA BOTÓN
        btnAgregar.addActionListener(e -> agregarConductor());
        btnModificar.addActionListener(e -> modificarConductor());
        btnEliminar.addActionListener(e -> eliminarConductor());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        // AGREGAR LOS BOTONES AL PANEL
        for (JButton boton : botones) {
            panelBotones.add(boton);
        }

        // ORGANIZAR EL TÍTULO, FORMULARIO Y BOTONES
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.setBackground(ConfiguracionApp.COLOR_FONDO);
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // DEFINIR LAS COLUMNAS DE LA TABLA
        String[] columnas = {
            "ID", "DNI", "Nombre", "Número de licencia",
            "Vencimiento", "Estado"
        };

        // CREAR EL MODELO DE LA TABLA Y DESHABILITAR LA EDICIÓN DIRECTA
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        // CONFIGURAR LA TABLA DE CONDUCTORES
        tablaConductores = new JTable(modeloTabla);
        tablaConductores.setRowHeight(28);
        tablaConductores.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaConductores.getTableHeader().setFont(
                ConfiguracionApp.FUENTE_BOTON
        );
        tablaConductores.getTableHeader().setReorderingAllowed(false);

        // OCULTAR LA COLUMNA ID SIN ELIMINARLA DEL MODELO
        tablaConductores.removeColumn(
                tablaConductores.getColumnModel().getColumn(0)
        );

        // DETECTAR CUANDO EL USUARIO SELECCIONA UN CONDUCTOR
        tablaConductores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarConductorSeleccionado();
            }
        });

        // AGREGAR LA TABLA A UN PANEL CON DESPLAZAMIENTO
        JScrollPane scroll = new JScrollPane(tablaConductores);
        scroll.setBorder(
                BorderFactory.createTitledBorder("Listado de conductores")
        );

        // INCORPORAR LOS PANELES A LA VENTANA PRINCIPAL
        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    // VALIDAR Y CONVERTIR LA FECHA DE VENCIMIENTO INGRESADA
    private LocalDate obtenerFechaVencimiento() {

        String fecha = txtVencimiento.getText().trim();

        // PERMITIR QUE LA FECHA QUEDE VACÍA
        if (fecha.isEmpty()) {
            return null;
        }

        // CONVERTIR EL TEXTO A UNA FECHA
        try {
            return LocalDate.parse(fecha, formatoFecha);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "La fecha debe tener el formato dd/MM/aaaa y ser válida."
            );
        }
    }

    // VALIDAR LOS DATOS INGRESADOS EN EL FORMULARIO
    private boolean validarDatos() {

        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String licencia = txtLicencia.getText().trim();

        // VALIDAR EL DNI
        if (!Validador.esDniValido(dni)) {
            mostrarMensaje("El DNI debe tener exactamente 8 dígitos.");
            txtDni.requestFocus();
            return false;
        }

        // VALIDAR EL NOMBRE
        if (!Validador.esTextoValido(nombre)) {
            mostrarMensaje("Ingrese el nombre del conductor.");
            txtNombre.requestFocus();
            return false;
        }

        // VALIDAR EL NÚMERO DE LICENCIA
        if (!Validador.esTextoValido(licencia)) {
            mostrarMensaje("Ingrese el número de licencia.");
            txtLicencia.requestFocus();
            return false;
        }

        // VALIDAR EL FORMATO DE LA FECHA
        try {
            obtenerFechaVencimiento();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
            txtVencimiento.requestFocus();
            return false;
        }

        return true;
    }

    // VERIFICAR QUE EL DNI Y LA LICENCIA NO ESTÉN DUPLICADOS
    private boolean datosDuplicados(String dni, String licencia, int idActual) {

        // BUSCAR SI EXISTE OTRO CONDUCTOR CON EL MISMO DNI
        var conductorDni = conductorDAO.buscarPorDni(dni);

        if (conductorDni.isPresent()
                && conductorDni.get().getIdConductor() != idActual) {
            mostrarMensaje("Ya existe un conductor con ese DNI.");
            txtDni.requestFocus();
            return true;
        }

        // BUSCAR SI EXISTE OTRO CONDUCTOR CON LA MISMA LICENCIA
        var conductorLicencia =
                conductorDAO.buscarPorNroLicencia(licencia);

        if (conductorLicencia.isPresent()
                && conductorLicencia.get().getIdConductor() != idActual) {
            mostrarMensaje("Ya existe un conductor con esa licencia.");
            txtLicencia.requestFocus();
            return true;
        }

        return false;
    }

    // REGISTRAR UN NUEVO CONDUCTOR EN LA BASE DE DATOS
    private void agregarConductor() {

        // COMPROBAR QUE LOS DATOS SEAN VÁLIDOS
        if (!validarDatos()) {
            return;
        }

        try {
            String dni = txtDni.getText().trim();
            String nombre = txtNombre.getText().trim();
            String licencia = txtLicencia.getText().trim();

            // EVITAR EL REGISTRO DE DATOS DUPLICADOS
            if (datosDuplicados(dni, licencia, -1)) {
                return;
            }

            // CREAR EL OBJETO CONDUCTOR CON LOS DATOS DEL FORMULARIO
            Conductor conductor = new Conductor(
                    dni,
                    nombre,
                    licencia,
                    obtenerFechaVencimiento()
            );

            // GUARDAR EL CONDUCTOR UTILIZANDO EL DAO
            conductorDAO.guardar(conductor);

            // ACTUALIZAR LA TABLA Y LIMPIAR EL FORMULARIO
            cargarConductores();
            limpiarCampos();

            mostrarMensaje("Conductor registrado correctamente.");

        } catch (RuntimeException ex) {
            mostrarError("No se pudo registrar el conductor.", ex);
        }
    }

    // CARGAR LOS CONDUCTORES REGISTRADOS EN LA BASE DE DATOS
    private void cargarConductores() {

        try {
            modeloTabla.setRowCount(0);

            // RECORRER LA LISTA DE CONDUCTORES
            for (Conductor conductor : conductorDAO.listarTodos()) {

                LocalDate vencimiento =
                        conductor.getFechaVencimientoLicencia();

                // CONVERTIR LA FECHA A TEXTO PARA MOSTRARLA EN LA TABLA
                String fecha = vencimiento == null
                        ? "No registrada"
                        : vencimiento.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        );

                // DETERMINAR EL ESTADO DE LA LICENCIA
                String estado;

                if (vencimiento == null) {
                    estado = "Sin fecha";
                } else if (conductor.licenciaVigente(LocalDate.now())) {
                    estado = "Vigente";
                } else {
                    estado = "Vencida";
                }

                // AGREGAR LOS DATOS DEL CONDUCTOR A LA TABLA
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

    // CARGAR EN EL FORMULARIO LOS DATOS DEL CONDUCTOR SELECCIONADO
    private void cargarConductorSeleccionado() {

        int fila = tablaConductores.getSelectedRow();

        if (fila == -1) {
            return;
        }

        // CONVERTIR EL ÍNDICE DE LA TABLA AL ÍNDICE DEL MODELO
        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        // COLOCAR LOS DATOS SELECCIONADOS EN LOS CAMPOS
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
    }

    // MODIFICAR LOS DATOS DEL CONDUCTOR SELECCIONADO
    private void modificarConductor() {

        int fila = tablaConductores.getSelectedRow();

        // COMPROBAR QUE SE HAYA SELECCIONADO UN CONDUCTOR
        if (fila == -1) {
            mostrarMensaje("Seleccione un conductor de la tabla.");
            return;
        }

        // VALIDAR LOS DATOS MODIFICADOS
        if (!validarDatos()) {
            return;
        }

        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        // OBTENER EL ID DEL CONDUCTOR SELECCIONADO
        int idConductor = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        try {
            String dni = txtDni.getText().trim();
            String nombre = txtNombre.getText().trim();
            String licencia = txtLicencia.getText().trim();

            // COMPROBAR QUE NO SE REPITAN EL DNI NI LA LICENCIA
            if (datosDuplicados(dni, licencia, idConductor)) {
                return;
            }

            // CREAR EL OBJETO CON LOS DATOS ACTUALIZADOS
            Conductor conductor = new Conductor(
                    idConductor,
                    dni,
                    nombre,
                    licencia,
                    obtenerFechaVencimiento()
            );

            // ACTUALIZAR EL REGISTRO EN LA BASE DE DATOS
            conductorDAO.actualizar(conductor);

            // REFRESCAR LA TABLA Y LIMPIAR EL FORMULARIO
            cargarConductores();
            limpiarCampos();

            mostrarMensaje("Conductor modificado correctamente.");

        } catch (RuntimeException ex) {
            mostrarError("No se pudo modificar el conductor.", ex);
        }
    }

    // ELIMINAR EL CONDUCTOR SELECCIONADO
    private void eliminarConductor() {

        int fila = tablaConductores.getSelectedRow();

        // VERIFICAR QUE EXISTA UNA FILA SELECCIONADA
        if (fila == -1) {
            mostrarMensaje("Seleccione un conductor de la tabla.");
            return;
        }

        int filaModelo = tablaConductores.convertRowIndexToModel(fila);

        // OBTENER EL IDENTIFICADOR DEL CONDUCTOR
        int idConductor = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        // SOLICITAR CONFIRMACIÓN ANTES DE ELIMINAR
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este conductor?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        // EJECUTAR LA ELIMINACIÓN SI EL USUARIO CONFIRMA
        if (respuesta == JOptionPane.YES_OPTION) {

            try {
                conductorDAO.eliminar(idConductor);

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

    // LIMPIAR TODOS LOS CAMPOS DEL FORMULARIO
    public void limpiarCampos() {

        txtDni.setText("");
        txtNombre.setText("");
        txtLicencia.setText("");
        txtVencimiento.setText("");

        tablaConductores.clearSelection();
        txtDni.requestFocusInWindow();
    }

    // MOSTRAR MENSAJES INFORMATIVOS AL USUARIO
    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "AutoRenta Express",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // MOSTRAR MENSAJES DE ERROR CON EL DETALLE DE LA EXCEPCIÓN
    private void mostrarError(String mensaje, RuntimeException ex) {
        JOptionPane.showMessageDialog(
                this,
                mensaje + "\nDetalle: " + ex.getMessage(),
                "Error de AutoRenta Express",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // PERMITIR EL ACCESO A LA TABLA DESDE OTRAS CLASES
    public JTable getTablaConductores() {
        return tablaConductores;
    }
}
