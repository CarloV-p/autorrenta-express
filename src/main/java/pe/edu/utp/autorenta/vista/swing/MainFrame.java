
package pe.edu.utp.autorenta.vista.swing;

// @author Marlee Lucero Romero Pequeña

// Controladores encargados de comunicar la interfaz con la lógica de aplicación.
import pe.edu.utp.autorenta.application.controller.AlquilerController;
import pe.edu.utp.autorenta.application.controller.ClienteController;
import pe.edu.utp.autorenta.application.controller.CoberturaController;
import pe.edu.utp.autorenta.application.controller.ConductorController;
import pe.edu.utp.autorenta.application.controller.MantenimientoController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;

// Configuración general y enumeraciones del sistema.
import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.enums.RolUsuario;

// Paneles que conforman los módulos de la aplicación.
import pe.edu.utp.autorenta.vista.swing.panels.VehiculoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ClientePanel;
import pe.edu.utp.autorenta.vista.swing.panels.ConductorPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ContratoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.MantenimientoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.CoberturaPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ReportePanel;

// Bibliotecas gráficas de Java Swing y AWT.
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;

/**
 * Ventana principal de AutoRenta Express.
 *
 * Centraliza la navegación entre los módulos del sistema,
 * muestra los datos del usuario autenticado y controla
 * las opciones disponibles según su rol.
 */
public class MainFrame extends JFrame {

    // ================= ATRIBUTOS =================

    private JPanel panelContenido;
    private CardLayout cardLayout;

    private final Runnable accionCerrarSesion;
    private final RolUsuario rolUsuario;

    // Controladores recibidos desde Main mediante inyección de dependencias.
    private final VehiculoController vehiculoController;
    private final ClienteController clienteController;
    private final ConductorController conductorController;
    private final AlquilerController alquilerController;
    private final CoberturaController coberturaController;
    private final MantenimientoController mantenimientoController;

    // Guarda el botón actualmente seleccionado en el menú.
    private JButton botonActivo;

    // ================= PALETA DE COLORES =================

    private final Color azulOscuro = new Color(20, 42, 68);
    private final Color azulPrincipal = new Color(32, 75, 115);
    private final Color azulClaro = new Color(230, 240, 249);
    private final Color fondo = new Color(245, 248, 252);
    private final Color texto = new Color(45, 58, 73);
    private final Color blanco = Color.WHITE;
    private final Color borde = new Color(225, 232, 239);
    private final Color azulSeleccionado = new Color(214, 231, 245);

    // ================= CONSTRUCTOR =================

    public MainFrame(
            String nombreUsuario,
            RolUsuario rolUsuario,
            Runnable accionCerrarSesion,
            VehiculoController vehiculoController,
            ClienteController clienteController,
            ConductorController conductorController,
            AlquilerController alquilerController,
            CoberturaController coberturaController,
            MantenimientoController mantenimientoController) {

        if (rolUsuario == null) {
            throw new IllegalArgumentException(
                    "El rol del usuario no puede ser nulo."
            );
        }

        this.rolUsuario = rolUsuario;

        this.accionCerrarSesion = accionCerrarSesion != null
                ? accionCerrarSesion
                : () -> {};

        this.vehiculoController = Objects.requireNonNull(
                vehiculoController,
                "El VehiculoController no puede ser nulo."
        );

        this.clienteController = Objects.requireNonNull(
                clienteController,
                "El ClienteController no puede ser nulo."
        );

        this.conductorController = Objects.requireNonNull(
                conductorController,
                "El ConductorController no puede ser nulo."
        );

        this.alquilerController = Objects.requireNonNull(
                alquilerController,
                "El AlquilerController no puede ser nulo."
        );

        this.coberturaController = Objects.requireNonNull(
                coberturaController,
                "El CoberturaController no puede ser nulo."
        );

        this.mantenimientoController = Objects.requireNonNull(
                mantenimientoController,
                "El MantenimientoController no puede ser nulo."
        );

        configurarVentana();
        inicializarComponentes(nombreUsuario);
    }

    // ================= CONTROL DE ROLES =================

    /**
     * Comprueba si el usuario autenticado tiene el rol administrador.
     *
     * Este método permite centralizar las restricciones de acceso
     * a los módulos exclusivos del administrador.
     */
    private boolean esAdministrador() {
        return rolUsuario == RolUsuario.ADMINISTRADOR;
    }

    // ================= CONFIGURACIÓN DE VENTANA =================

    private void configurarVentana() {

        setTitle(ConfiguracionApp.obtenerNombreAplicacion());
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // ================= COMPONENTES PRINCIPALES =================

    private void inicializarComponentes(String nombreUsuario) {

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(fondo);

        JPanel panelEncabezado = crearEncabezado(nombreUsuario);
        JPanel panelMenu = crearMenuLateral();

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(fondo);

        // Los módulos comunes están disponibles para ambos roles.
        panelContenido.add(
                crearPanelInicio(nombreUsuario),
                "Inicio"
        );

        panelContenido.add(
                new VehiculoPanel(vehiculoController),
                "Vehículos"
        );

        panelContenido.add(
                new ClientePanel(clienteController),
                "Clientes"
        );

        panelContenido.add(
                new ConductorPanel(conductorController),
                "Conductores"
        );

        panelContenido.add(
                new ContratoPanel(
                        alquilerController,
                        clienteController,
                        vehiculoController
                ),
                "Contratos"
        );

        panelContenido.add(
                new CoberturaPanel(coberturaController),
                "Coberturas"
        );

        /*
         * Los módulos de Mantenimientos y Reportes se registran
         * únicamente cuando el usuario tiene rol Administrador.
         */
        if (esAdministrador()) {

            panelContenido.add(
                    new MantenimientoPanel(
                            mantenimientoController,
                            vehiculoController
                    ),
                    "Mantenimientos"
            );

            panelContenido.add(
                    new ReportePanel(
                            vehiculoController,
                            clienteController,
                            alquilerController,
                            mantenimientoController,
                            coberturaController
                    ),
                    "Reportes"
            );
        }

        panelPrincipal.add(panelEncabezado, BorderLayout.NORTH);
        panelPrincipal.add(panelMenu, BorderLayout.WEST);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        setContentPane(panelPrincipal);

        // La aplicación siempre inicia mostrando la pantalla de inicio.
        cardLayout.show(panelContenido, "Inicio");
    }

    // ================= ENCABEZADO =================

    private JPanel crearEncabezado(String nombreUsuario) {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(azulOscuro);
        encabezado.setBorder(
                new EmptyBorder(16, 25, 16, 25)
        );

        JPanel panelMarca = new JPanel();
        panelMarca.setOpaque(false);
        panelMarca.setLayout(
                new BoxLayout(panelMarca, BoxLayout.Y_AXIS)
        );

        JLabel titulo = new JLabel("AUTORENTA EXPRESS");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 23));
        titulo.setForeground(blanco);

        JLabel subtitulo = new JLabel(
                "SISTEMA DE GESTIÓN DE ALQUILER DE VEHÍCULOS"
        );

        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        subtitulo.setForeground(new Color(185, 207, 226));

        panelMarca.add(titulo);
        panelMarca.add(Box.createVerticalStrut(3));
        panelMarca.add(subtitulo);

        JPanel panelUsuario = new JPanel();
        panelUsuario.setOpaque(false);
        panelUsuario.setLayout(
                new BoxLayout(panelUsuario, BoxLayout.Y_AXIS)
        );

        JLabel lblUsuario = new JLabel(
                "Usuario: " + nombreUsuario
        );

        lblUsuario.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        lblUsuario.setForeground(blanco);
        lblUsuario.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel lblRol = new JLabel(
                "Rol: " + rolUsuario.getEtiqueta()
        );

        lblRol.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );
        lblRol.setForeground(new Color(190, 218, 240));
        lblRol.setAlignmentX(Component.RIGHT_ALIGNMENT);

        panelUsuario.add(lblUsuario);
        panelUsuario.add(Box.createVerticalStrut(4));
        panelUsuario.add(lblRol);

        encabezado.add(panelMarca, BorderLayout.WEST);
        encabezado.add(panelUsuario, BorderLayout.EAST);

        return encabezado;
    }

    // ================= MENÚ LATERAL =================

    private JPanel crearMenuLateral() {

        JPanel panelMenu = new JPanel(new BorderLayout(0, 18));

        panelMenu.setPreferredSize(new Dimension(225, 0));
        panelMenu.setBackground(new Color(235, 241, 247));
        panelMenu.setBorder(
                new EmptyBorder(22, 13, 18, 13)
        );

        JPanel encabezadoMenu = new JPanel();
        encabezadoMenu.setOpaque(false);
        encabezadoMenu.setLayout(
                new BoxLayout(encabezadoMenu, BoxLayout.Y_AXIS)
        );

        JLabel tituloMenu = new JLabel("MENÚ PRINCIPAL");
        tituloMenu.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        tituloMenu.setForeground(azulOscuro);

        JLabel descripcionMenu = new JLabel("Navegación del sistema");
        descripcionMenu.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );
        descripcionMenu.setForeground(new Color(115, 130, 145));

        encabezadoMenu.add(tituloMenu);
        encabezadoMenu.add(Box.createVerticalStrut(5));
        encabezadoMenu.add(descripcionMenu);

        // El número de filas se ajusta al rol para evitar espacios innecesarios.
        int cantidadOpciones = esAdministrador() ? 8 : 6;

        JPanel opciones = new JPanel(
                new GridLayout(cantidadOpciones, 1, 0, 9)
        );
        opciones.setOpaque(false);

        agregarBotonMenu(opciones, "🏠   Inicio", "Inicio");
        agregarBotonMenu(opciones, "🚗   Vehículos", "Vehículos");
        agregarBotonMenu(opciones, "👤   Clientes", "Clientes");
        agregarBotonMenu(opciones, "🪪   Conductores", "Conductores");
        agregarBotonMenu(opciones, "📄   Contratos", "Contratos");
        agregarBotonMenu(opciones, "🛡   Coberturas", "Coberturas");

        // Estas opciones son exclusivas del administrador.
        if (esAdministrador()) {
            agregarBotonMenu(
                    opciones,
                    "🛠   Mantenimientos",
                    "Mantenimientos"
            );

            agregarBotonMenu(
                    opciones,
                    "📊   Reportes",
                    "Reportes"
            );
        }

        JPanel parteInferior = new JPanel();
        parteInferior.setOpaque(false);
        parteInferior.setLayout(
                new BoxLayout(parteInferior, BoxLayout.Y_AXIS)
        );

        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(210, 220, 230));

        JButton botonCerrar = crearBotonMenu(
                "↪   Cerrar sesión",
                null
        );

        parteInferior.add(separador);
        parteInferior.add(Box.createVerticalStrut(12));
        parteInferior.add(botonCerrar);

        panelMenu.add(encabezadoMenu, BorderLayout.NORTH);
        panelMenu.add(opciones, BorderLayout.CENTER);
        panelMenu.add(parteInferior, BorderLayout.SOUTH);

        return panelMenu;
    }

    // ================= BOTONES DEL MENÚ =================

    private void agregarBotonMenu(
            JPanel panelMenu,
            String textoBoton,
            String nombrePanel) {

        JButton boton = crearBotonMenu(
                textoBoton,
                nombrePanel
        );

        panelMenu.add(boton);
    }

    private JButton crearBotonMenu(
            String textoBoton,
            String nombrePanel) {

        JButton boton = new JButton(textoBoton);

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        boton.setForeground(azulOscuro);
        boton.setBackground(blanco);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        boton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borde),
                        new EmptyBorder(11, 12, 11, 8)
                )
        );

        if ("Inicio".equals(nombrePanel)) {
            botonActivo = boton;
            boton.setBackground(azulSeleccionado);
            boton.setForeground(azulPrincipal);
        }

        // Efecto visual al pasar el cursor por los botones.
        boton.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (boton != botonActivo) {
                    boton.setBackground(azulClaro);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (boton != botonActivo) {
                    boton.setBackground(blanco);
                }
            }
        });

        boton.addActionListener(e -> {

            if (nombrePanel == null) {
                cerrarSesion();
            } else {
                seleccionarBoton(boton);
                ejecutarOpcion(nombrePanel);
            }
        });

        return boton;
    }

    private void seleccionarBoton(JButton boton) {

        if (botonActivo != null) {
            botonActivo.setBackground(blanco);
            botonActivo.setForeground(azulOscuro);
        }

        botonActivo = boton;

        botonActivo.setBackground(azulSeleccionado);
        botonActivo.setForeground(azulPrincipal);
    }

    // ================= NAVEGACIÓN =================

    /**
     * Muestra el módulo seleccionado.
     *
     * También comprueba los permisos antes de cambiar de pantalla,
     * evitando el acceso a módulos restringidos para el agente.
     */
    private void ejecutarOpcion(String nombrePanel) {

        if (nombrePanel == null) {
            return;
        }

        // El agente no puede ingresar a Mantenimientos ni Reportes.
        if (!esAdministrador()
                && ("Mantenimientos".equals(nombrePanel)
                || "Reportes".equals(nombrePanel))) {

            JOptionPane.showMessageDialog(
                    this,
                    "No tienes permisos para acceder a este módulo.",
                    "Acceso restringido",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        cardLayout.show(panelContenido, nombrePanel);
    }

    // ================= PANTALLA DE INICIO =================

    private JPanel crearPanelInicio(String nombreUsuario) {

        JPanel panel = new JPanel(new BorderLayout(20, 22));
        panel.setBackground(fondo);
        panel.setBorder(
                new EmptyBorder(25, 28, 23, 28)
        );

        JPanel panelSuperior = new JPanel();
        panelSuperior.setOpaque(false);
        panelSuperior.setLayout(
                new BoxLayout(panelSuperior, BoxLayout.Y_AXIS)
        );

        JLabel titulo = new JLabel(
                "¡Bienvenido a AutoRenta Express!"
        );

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );
        titulo.setForeground(azulOscuro);

        JLabel subtitulo = new JLabel(
                "Sistema de gestión y administración de alquiler de vehículos"
        );

        subtitulo.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );
        subtitulo.setForeground(new Color(105, 120, 135));

        panelSuperior.add(titulo);
        panelSuperior.add(Box.createVerticalStrut(7));
        panelSuperior.add(subtitulo);

        JPanel banner = crearBanner(nombreUsuario);

        // El administrador visualiza cuatro tarjetas y el agente tres.
        int cantidadTarjetas = esAdministrador() ? 4 : 3;

        JPanel panelTarjetas = new JPanel(
                new GridLayout(1, cantidadTarjetas, 13, 0)
        );
        panelTarjetas.setOpaque(false);

        panelTarjetas.add(
                crearTarjeta(
                        "VEHÍCULOS",
                        "Gestión de flota",
                        "Registra y administra los vehículos disponibles.",
                        "🚗"
                )
        );

        panelTarjetas.add(
                crearTarjeta(
                        "CLIENTES",
                        "Atención al cliente",
                        "Consulta y administra la información de clientes.",
                        "👤"
                )
        );

        panelTarjetas.add(
                crearTarjeta(
                        "CONTRATOS",
                        "Alquileres",
                        "Gestiona contratos y operaciones de alquiler.",
                        "📄"
                )
        );

        // La tarjeta de mantenimiento es exclusiva del administrador.
        if (esAdministrador()) {
            panelTarjetas.add(
                    crearTarjeta(
                            "MANTENIMIENTOS",
                            "Control preventivo",
                            "Registra y consulta el mantenimiento de la flota.",
                            "🛠"
                    )
            );
        }

        JPanel centro = new JPanel(
                new BorderLayout(0, 22)
        );
        centro.setOpaque(false);

        centro.add(banner, BorderLayout.NORTH);
        centro.add(panelTarjetas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);

        JLabel informacion = new JLabel(
                "Seleccione una opción del menú lateral para comenzar."
        );

        informacion.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );
        informacion.setForeground(new Color(110, 125, 140));

        JLabel estado = new JLabel("● Sistema activo");
        estado.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );
        estado.setForeground(new Color(45, 145, 100));

        pie.add(informacion, BorderLayout.WEST);
        pie.add(estado, BorderLayout.EAST);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);

        return panel;
    }

    // ================= BANNER DE BIENVENIDA =================

    private JPanel crearBanner(String nombreUsuario) {

        JPanel banner = new JPanel(new BorderLayout(15, 10)) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                GradientPaint degradado = new GradientPaint(
                        0, 0, azulOscuro,
                        getWidth(), getHeight(), azulPrincipal
                );

                g2.setPaint(degradado);

                g2.fill(
                        new RoundRectangle2D.Float(
                                0, 0,
                                getWidth(), getHeight(),
                                25, 25
                        )
                );

                g2.dispose();
            }
        };

        banner.setOpaque(false);
        banner.setBorder(
                new EmptyBorder(23, 27, 22, 20)
        );

        JPanel textoBanner = new JPanel();
        textoBanner.setOpaque(false);
        textoBanner.setLayout(
                new BoxLayout(textoBanner, BoxLayout.Y_AXIS)
        );

        JLabel tituloBanner = new JLabel(
                "Tu flota, bajo control"
        );

        tituloBanner.setFont(
                new Font("Segoe UI", Font.BOLD, 24)
        );
        tituloBanner.setForeground(blanco);

        JLabel descripcionBanner = new JLabel(
                "<html>Administra vehículos, clientes, contratos y servicios"
                + "<br>desde una sola plataforma.</html>"
        );

        descripcionBanner.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );
        descripcionBanner.setForeground(
                new Color(225, 237, 247)
        );

        JLabel usuarioBanner = new JLabel(
                "Sesión iniciada: " + nombreUsuario
                + "   |   " + rolUsuario.getEtiqueta()
        );

        usuarioBanner.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        usuarioBanner.setForeground(
                new Color(190, 218, 240)
        );

        textoBanner.add(tituloBanner);
        textoBanner.add(Box.createVerticalStrut(11));
        textoBanner.add(descripcionBanner);
        textoBanner.add(Box.createVerticalStrut(17));
        textoBanner.add(usuarioBanner);

        banner.add(textoBanner, BorderLayout.WEST);
        banner.add(new IlustracionVehiculo(), BorderLayout.EAST);

        return banner;
    }

    // ================= TARJETAS INFORMATIVAS =================

    private JPanel crearTarjeta(
            String etiqueta,
            String titulo,
            String descripcion,
            String icono) {

        JPanel tarjeta = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(blanco);

                g2.fill(
                        new RoundRectangle2D.Float(
                                0, 0,
                                getWidth() - 1,
                                getHeight() - 1,
                                16, 16
                        )
                );

                g2.setColor(borde);

                g2.draw(
                        new RoundRectangle2D.Float(
                                0, 0,
                                getWidth() - 1,
                                getHeight() - 1,
                                16, 16
                        )
                );

                g2.dispose();
            }
        };

        tarjeta.setOpaque(false);
        tarjeta.setLayout(
                new BoxLayout(tarjeta, BoxLayout.Y_AXIS)
        );

        tarjeta.setBorder(
                new EmptyBorder(17, 13, 17, 13)
        );

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 27)
        );
        lblIcono.setForeground(azulPrincipal);
        lblIcono.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );
        lblEtiqueta.setForeground(
                new Color(110, 130, 150)
        );
        lblEtiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(
                new Font("Segoe UI", Font.BOLD, 15)
        );
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel(
                "<html><div style='width:145px;'>"
                + descripcion
                + "</div></html>"
        );

        lblDescripcion.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );
        lblDescripcion.setForeground(texto);
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        tarjeta.add(lblIcono);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(lblEtiqueta);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(lblDescripcion);

        return tarjeta;
    }

    // ================= ILUSTRACIÓN DEL AUTOMÓVIL =================

    private class IlustracionVehiculo extends JPanel {

        public IlustracionVehiculo() {
            setOpaque(false);
            setPreferredSize(new Dimension(280, 155));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int x = 15;
            int y = 75;

            // Sombra del automóvil.
            g2.setColor(new Color(10, 25, 42, 75));
            g2.fillOval(x + 15, y + 48, 220, 22);

            // Techo del vehículo.
            Polygon techo = new Polygon();

            techo.addPoint(x + 55, y + 15);
            techo.addPoint(x + 85, y - 15);
            techo.addPoint(x + 165, y - 15);
            techo.addPoint(x + 195, y + 15);

            g2.setColor(new Color(115, 181, 218));
            g2.fillPolygon(techo);

            // Ventanas.
            Polygon ventana = new Polygon();

            ventana.addPoint(x + 90, y - 9);
            ventana.addPoint(x + 160, y - 9);
            ventana.addPoint(x + 184, y + 13);
            ventana.addPoint(x + 70, y + 13);

            g2.setColor(new Color(27, 57, 85));
            g2.fillPolygon(ventana);

            // Carrocería.
            g2.setColor(new Color(220, 235, 245));
            g2.fillRoundRect(
                    x + 15, y + 12, 235, 48, 25, 25
            );

            g2.setColor(new Color(120, 170, 205));
            g2.fillRoundRect(
                    x + 20, y + 18, 225, 5, 5, 5
            );

            // Luces.
            g2.setColor(new Color(255, 225, 130));
            g2.fillRoundRect(
                    x + 237, y + 29, 12, 10, 5, 5
            );

            g2.setColor(new Color(220, 90, 90));
            g2.fillRoundRect(
                    x + 16, y + 29, 10, 10, 5, 5
            );

            // Ruedas.
            g2.setColor(new Color(25, 32, 42));
            g2.fillOval(x + 48, y + 45, 43, 43);
            g2.fillOval(x + 175, y + 45, 43, 43);

            // Centros de las ruedas.
            g2.setColor(new Color(180, 200, 215));
            g2.fillOval(x + 60, y + 57, 19, 19);
            g2.fillOval(x + 187, y + 57, 19, 19);

            g2.setColor(new Color(90, 115, 135));
            g2.fillOval(x + 66, y + 63, 7, 7);
            g2.fillOval(x + 193, y + 63, 7, 7);

            g2.dispose();
        }
    }

    // ================= CERRAR SESIÓN =================

    private void cerrarSesion() {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar la sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {

            // Cierra la ventana principal y ejecuta el retorno al login.
            dispose();

            accionCerrarSesion.run();
        }
    }
}
