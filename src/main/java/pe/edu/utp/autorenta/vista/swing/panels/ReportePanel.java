
package pe.edu.utp.autorenta.vista.swing.panels;

// @author Marlee Lucero Romero Pequeña

import pe.edu.utp.autorenta.application.controller.AlquilerController;
import pe.edu.utp.autorenta.application.controller.ClienteController;
import pe.edu.utp.autorenta.application.controller.CoberturaController;
import pe.edu.utp.autorenta.application.controller.MantenimientoController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.domain.model.Mantenimiento;
import pe.edu.utp.autorenta.domain.model.Pago;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.util.FechaUtil;
import pe.edu.utp.autorenta.util.FormatoUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReportePanel extends JPanel {

    private final VehiculoController vehiculoController;
    private final ClienteController clienteController;
    private final AlquilerController alquilerController;
    private final MantenimientoController mantenimientoController;
    private final CoberturaController coberturaController;

    private JComboBox<String> cmbReporte;
    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JLabel lblVehiculos;
    private JLabel lblClientes;
    private JLabel lblContratos;
    private JLabel lblMantenimientos;
    private JLabel lblIngresos;

    public ReportePanel(
            VehiculoController vehiculoController,
            ClienteController clienteController,
            AlquilerController alquilerController,
            MantenimientoController mantenimientoController,
            CoberturaController coberturaController) {

        this.vehiculoController = Objects.requireNonNull(
                vehiculoController, "El controlador de vehículos es obligatorio.");

        this.clienteController = Objects.requireNonNull(
                clienteController, "El controlador de clientes es obligatorio.");

        this.alquilerController = Objects.requireNonNull(
                alquilerController, "El controlador de alquileres es obligatorio.");

        this.mantenimientoController = Objects.requireNonNull(
                mantenimientoController, "El controlador de mantenimiento es obligatorio.");

        this.coberturaController = Objects.requireNonNull(
                coberturaController, "El controlador de coberturas es obligatorio.");

        inicializarComponentes();
        actualizarReportes();
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout(15, 15));
        setBackground(ConfiguracionApp.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("REPORTES DEL SISTEMA");
        titulo.setFont(ConfiguracionApp.FUENTE_TITULO);
        titulo.setForeground(ConfiguracionApp.COLOR_PRIMARIO);

        JLabel subtitulo = new JLabel(
                "Consulta y visualiza la información registrada en el sistema");

        subtitulo.setFont(ConfiguracionApp.FUENTE_NORMAL);
        subtitulo.setForeground(ConfiguracionApp.COLOR_TEXTO);

        JPanel panelTitulos = new JPanel();
        panelTitulos.setLayout(
                new BoxLayout(panelTitulos, BoxLayout.Y_AXIS));
        panelTitulos.setOpaque(false);
        panelTitulos.add(titulo);
        panelTitulos.add(Box.createVerticalStrut(5));
        panelTitulos.add(subtitulo);

        JButton btnActualizar = crearBoton(
                "Actualizar reportes",
                ConfiguracionApp.COLOR_PRIMARIO);

        btnActualizar.addActionListener(
                e -> actualizarReportes());

        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setOpaque(false);
        panelSuperior.add(panelTitulos, BorderLayout.WEST);
        panelSuperior.add(btnActualizar, BorderLayout.EAST);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelResumen = new JPanel(
                new GridLayout(1, 5, 12, 12));

        panelResumen.setOpaque(false);

        lblVehiculos = crearTarjeta(panelResumen, "VEHÍCULOS");
        lblClientes = crearTarjeta(panelResumen, "CLIENTES");
        lblContratos = crearTarjeta(panelResumen, "CONTRATOS");
        lblMantenimientos = crearTarjeta(
                panelResumen, "MANTENIMIENTOS");
        lblIngresos = crearTarjeta(
                panelResumen, "INGRESOS REGISTRADOS");

        JLabel lblSeleccion = new JLabel("Seleccionar reporte:");
        lblSeleccion.setFont(ConfiguracionApp.FUENTE_SUBTITULO);
        lblSeleccion.setForeground(ConfiguracionApp.COLOR_TEXTO);

        cmbReporte = new JComboBox<>(new String[]{
            "Vehículos",
            "Clientes",
            "Contratos",
            "Mantenimientos",
            "Pagos",
            "Coberturas"
        });

        cmbReporte.setFont(ConfiguracionApp.FUENTE_NORMAL);
        cmbReporte.setPreferredSize(new Dimension(220, 34));
        cmbReporte.setBackground(Color.WHITE);

        cmbReporte.addActionListener(
                e -> cargarReporteSeleccionado());

        JPanel panelSelector = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));

        panelSelector.setOpaque(false);
        panelSelector.add(lblSeleccion);
        panelSelector.add(cmbReporte);

        JPanel panelSuperiorContenido = new JPanel(
                new BorderLayout(10, 15));

        panelSuperiorContenido.setOpaque(false);
        panelSuperiorContenido.add(
                panelResumen, BorderLayout.NORTH);
        panelSuperiorContenido.add(
                panelSelector, BorderLayout.SOUTH);

        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        configurarTabla(tabla);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBackground(Color.WHITE);
        scroll.getViewport().setBackground(Color.WHITE);

        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(215, 225, 235)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JPanel panelTabla = new JPanel(new BorderLayout(5, 8));
        panelTabla.setBackground(Color.WHITE);

        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(215, 225, 235)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblTituloTabla = new JLabel(
                "INFORMACIÓN DEL REPORTE");

        lblTituloTabla.setFont(
                ConfiguracionApp.FUENTE_SUBTITULO);

        lblTituloTabla.setForeground(
                ConfiguracionApp.COLOR_PRIMARIO);

        panelTabla.add(lblTituloTabla, BorderLayout.NORTH);
        panelTabla.add(scroll, BorderLayout.CENTER);

        JPanel panelContenido = new JPanel(
                new BorderLayout(15, 15));

        panelContenido.setOpaque(false);
        panelContenido.add(
                panelSuperiorContenido, BorderLayout.NORTH);
        panelContenido.add(
                panelTabla, BorderLayout.CENTER);

        add(panelContenido, BorderLayout.CENTER);
    }

    private void configurarTabla(JTable tabla) {

        tabla.setFont(ConfiguracionApp.FUENTE_NORMAL);
        tabla.setRowHeight(30);
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(ConfiguracionApp.COLOR_TEXTO);
        tabla.setSelectionBackground(new Color(214, 234, 248));
        tabla.setSelectionForeground(ConfiguracionApp.COLOR_TEXTO);
        tabla.setGridColor(new Color(225, 230, 235));
        tabla.setShowVerticalLines(false);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setFont(ConfiguracionApp.FUENTE_BOTON);
        encabezado.setBackground(ConfiguracionApp.COLOR_PRIMARIO);
        encabezado.setForeground(Color.WHITE);
        encabezado.setPreferredSize(new Dimension(0, 35));
        encabezado.setReorderingAllowed(false);
    }

    private JLabel crearTarjeta(
            JPanel panel,
            String titulo) {

        JPanel tarjeta = new JPanel(
                new BorderLayout(5, 10));

        tarjeta.setBackground(Color.WHITE);

        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(215, 225, 235)),
                BorderFactory.createEmptyBorder(15, 8, 15, 8)
        ));

        JLabel lblTitulo = new JLabel(
                titulo, SwingConstants.CENTER);

        lblTitulo.setFont(
                new Font("Arial", Font.BOLD, 11));

        lblTitulo.setForeground(
                ConfiguracionApp.COLOR_TEXTO);

        JLabel lblValor = new JLabel(
                "0", SwingConstants.CENTER);

        lblValor.setFont(
                new Font("Arial", Font.BOLD, 20));

        lblValor.setForeground(
                ConfiguracionApp.COLOR_PRIMARIO);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(lblValor, BorderLayout.CENTER);

        panel.add(tarjeta);

        return lblValor;
    }

    private JButton crearBoton(
            String texto,
            Color color) {

        JButton boton = new JButton(texto);

        boton.setFont(ConfiguracionApp.FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(
                10, 16, 10, 16));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);

        return boton;
    }

    private void actualizarReportes() {

        try {
            List<Vehiculo> vehiculos =
                    vehiculoController.listarTodos();

            List<Cliente> clientes =
                    clienteController.listarTodos();

            List<ContratoAlquiler> contratos =
                    alquilerController.listarContratos();

            List<Mantenimiento> mantenimientos =
                    mantenimientoController.listarHistorialMantenimientos();

            double ingresos = calcularIngresos(contratos);

            lblVehiculos.setText(
                    String.valueOf(vehiculos.size()));

            lblClientes.setText(
                    String.valueOf(clientes.size()));

            lblContratos.setText(
                    String.valueOf(contratos.size()));

            lblMantenimientos.setText(
                    String.valueOf(mantenimientos.size()));

            lblIngresos.setText(
                    FormatoUtil.formatearMoneda(ingresos));

            cargarReporteSeleccionado();

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudieron actualizar los reportes.", e);
        }
    }

    private double calcularIngresos(
            List<ContratoAlquiler> contratos) {

        double total = 0;

        for (ContratoAlquiler contrato : contratos) {

            List<Pago> pagos =
                    alquilerController.listarPagosDeContrato(
                            contrato.getIdContrato());

            for (Pago pago : pagos) {
                total += pago.getMonto();
            }
        }

        return total;
    }

    private void cargarReporteSeleccionado() {

        if (cmbReporte == null || modeloTabla == null) {
            return;
        }

        String opcion =
                (String) cmbReporte.getSelectedItem();

        if (opcion == null) {
            return;
        }

        try {
            modeloTabla.setRowCount(0);
            modeloTabla.setColumnCount(0);

            switch (opcion) {

                case "Vehículos":
                    cargarVehiculos();
                    break;

                case "Clientes":
                    cargarClientes();
                    break;

                case "Contratos":
                    cargarContratos();
                    break;

                case "Mantenimientos":
                    cargarMantenimientos();
                    break;

                case "Pagos":
                    cargarPagos();
                    break;

                case "Coberturas":
                    cargarCoberturas();
                    break;

                default:
                    break;
            }

        } catch (RuntimeException e) {
            mostrarError(
                    "No se pudo cargar el reporte de "
                    + opcion + ".", e);
        }
    }

    private void configurarColumnas(String... columnas) {
        modeloTabla.setColumnIdentifiers(columnas);
    }

    private void cargarVehiculos() {

        configurarColumnas(
                "Placa",
                "Marca",
                "Modelo",
                "Tipo",
                "Estado",
                "Kilometraje",
                "Precio por día"
        );

        for (Vehiculo v : vehiculoController.listarTodos()) {

            modeloTabla.addRow(new Object[]{
                v.getPlaca(),
                v.getMarca(),
                v.getModelo(),
                v.getTipo(),
                v.getEstado(),
                FormatoUtil.formatearDecimal(
                        v.getKilometraje()),
                FormatoUtil.formatearMoneda(
                        v.getPrecioBasePorDia())
            });
        }
    }

    private void cargarClientes() {

        configurarColumnas(
                "Código",
                "Nombre",
                "DNI",
                "Teléfono"
        );

        for (Cliente c : clienteController.listarTodos()) {

            modeloTabla.addRow(new Object[]{
                c.getIdCliente(),
                c.getNombre(),
                c.getDni(),
                c.getTelefono()
            });
        }
    }

    private void cargarContratos() {

        configurarColumnas(
                "Código",
                "Cliente",
                "Placa",
                "Marca",
                "Modelo",
                "Fecha inicio",
                "Fecha fin",
                "Tipo",
                "Estado",
                "Monto total"
        );

        for (ContratoAlquiler c :
                alquilerController.listarContratos()) {

            Cliente cliente = c.getCliente();
            Vehiculo vehiculo = c.getVehiculo();

            modeloTabla.addRow(new Object[]{
                c.getIdContrato(),

                cliente != null
                        ? cliente.getNombre()
                        : "No disponible",

                vehiculo != null
                        ? vehiculo.getPlaca()
                        : "No disponible",

                vehiculo != null
                        ? vehiculo.getMarca()
                        : "No disponible",

                vehiculo != null
                        ? vehiculo.getModelo()
                        : "No disponible",

                formatearFecha(c.getFechaInicio()),
                formatearFecha(c.getFechaFin()),

                c.getTipoContrato(),
                c.getEstadoContrato(),

                FormatoUtil.formatearMoneda(
                        c.getMontoTotal())
            });
        }
    }

    private void cargarMantenimientos() {

        configurarColumnas(
                "Código",
                "Placa",
                "Fecha",
                "Tipo",
                "Estado",
                "Costo",
                "Descripción"
        );

        for (Mantenimiento m :
                mantenimientoController.listarHistorialMantenimientos()) {

            modeloTabla.addRow(new Object[]{
                m.getIdMantenimiento(),
                m.getPlaca(),
                formatearFecha(m.getFecha()),
                m.getTipo(),
                m.getEstado(),
                FormatoUtil.formatearMoneda(
                        m.getCosto()),
                m.getDescripcion()
            });
        }
    }

    private void cargarPagos() {

        configurarColumnas(
                "Código",
                "Contrato",
                "Cliente",
                "Fecha",
                "Monto",
                "Método de pago"
        );

        List<ContratoAlquiler> contratos =
                alquilerController.listarContratos();

        for (ContratoAlquiler contrato : contratos) {

            List<Pago> pagos =
                    alquilerController.listarPagosDeContrato(
                            contrato.getIdContrato());

            String nombreCliente =
                    contrato.getCliente() != null
                            ? contrato.getCliente().getNombre()
                            : "No disponible";

            for (Pago pago : pagos) {

                modeloTabla.addRow(new Object[]{
                    pago.getIdPago(),
                    pago.getIdContrato(),
                    nombreCliente,
                    formatearFecha(pago.getFecha()),
                    FormatoUtil.formatearMoneda(
                            pago.getMonto()),
                    pago.getMetodo()
                });
            }
        }
    }

    private void cargarCoberturas() {

        configurarColumnas(
                "Código",
                "Tipo",
                "Nombre",
                "Costo por día"
        );

        List<CoberturaSeguro> coberturas =
                coberturaController.listarCoberturas();

        for (CoberturaSeguro c : coberturas) {

            modeloTabla.addRow(new Object[]{
                c.getIdCobertura(),
                c.getTipo(),
                c.getNombre(),
                FormatoUtil.formatearMoneda(
                        c.getCostoPorDia())
            });
        }
    }

    private String formatearFecha(Object fecha) {

        if (fecha == null) {
            return "";
        }

        if (fecha instanceof LocalDate) {
            return FechaUtil.formatearFecha(
                    (LocalDate) fecha);
        }

        return fecha.toString();
    }

    private void mostrarError(
            String mensaje,
            Exception e) {

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\nDetalle: " + e.getMessage(),
                "Error en reportes",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
