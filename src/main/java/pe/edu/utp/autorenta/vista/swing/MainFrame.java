
package pe.edu.utp.autorenta.vista.swing;

// @author Marlee Lucero Romero Pequeña

import pe.edu.utp.autorenta.config.ConfiguracionApp;
import pe.edu.utp.autorenta.domain.enums.RolUsuario;
import pe.edu.utp.autorenta.vista.swing.panels.VehiculoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ClientePanel;
import pe.edu.utp.autorenta.vista.swing.panels.ConductorPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ContratoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.MantenimientoPanel;
import pe.edu.utp.autorenta.vista.swing.panels.CoberturaPanel;
import pe.edu.utp.autorenta.vista.swing.panels.ReportePanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class MainFrame extends JFrame {

    // ================= ATRIBUTOS =================

    private JPanel panelContenido;
    private CardLayout cardLayout;

    private final Runnable accionCerrarSesion;
    private final RolUsuario rolUsuario;

    // Botón actualmente seleccionado.
    private JButton botonActivo;

    // Colores principales.
    private final Color azulOscuro = new Color(20, 42, 68);
    private final Color azulPrincipal = new Color(32, 75, 115);
    private final Color azulClaro = new Color(230, 240, 249);
    private final Color fondo = new Color(245, 248, 252);
    private final Color texto = new Color(45, 58, 73);
    private final Color blanco = Color.WHITE;
    private final Color borde = new Color(225, 232, 239);
    private final Color azulSeleccionado = new Color(214, 231, 245);

    // ================= CONSTRUCTORES =================

    // Constructor de compatibilidad.
    public MainFrame(String nombreUsuario) {
        this(nombreUsuario, RolUsuario.ADMINISTRADOR, () -> {});
    }

    // Mantiene compatibilidad con el constructor anterior.
    public MainFrame(String nombreUsuario, Runnable accionCerrarSesion) {
        this(nombreUsuario, RolUsuario.ADMINISTRADOR, accionCerrarSesion);
    }

    // Constructor principal.
    public MainFrame(
            String nombreUsuario,
            RolUsuario rolUsuario,
            Runnable accionCerrarSesion) {

        if (rolUsuario == null) {
            throw new IllegalArgumentException(
                    "El rol del usuario no puede ser nulo."
            );
        }

        this.rolUsuario = rolUsuario;
        this.accionCerrarSesion = accionCerrarSesion != null
                ? accionCerrarSesion
                : () -> {};

        configurarVentana();
        inicializarComponentes(nombreUsuario);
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

        // Encabezado superior.
        JPanel panelEncabezado = crearEncabezado(nombreUsuario);

        // Menú lateral.
        JPanel panelMenu = crearMenuLateral();

        // Panel central con CardLayout.
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(fondo);

        // Registrar módulos.
        panelContenido.add(
                crearPanelInicio(nombreUsuario),
                "Inicio"
        );

        panelContenido.add(new VehiculoPanel(), "Vehículos");
        panelContenido.add(new ClientePanel(), "Clientes");
        panelContenido.add(new ConductorPanel(), "Conductores");
        panelContenido.add(new ContratoPanel(), "Contratos");
        panelContenido.add(new MantenimientoPanel(), "Mantenimientos");
        panelContenido.add(new CoberturaPanel(), "Coberturas");
        panelContenido.add(new ReportePanel(), "Reportes");

        panelPrincipal.add(panelEncabezado, BorderLayout.NORTH);
        panelPrincipal.add(panelMenu, BorderLayout.WEST);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        setContentPane(panelPrincipal);

        cardLayout.show(panelContenido, "Inicio");
    }

    // ================= ENCABEZADO =================

    private JPanel crearEncabezado(String nombreUsuario) {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(azulOscuro);
        encabezado.setBorder(
                new EmptyBorder(16, 25, 16, 25)
        );

        // Nombre del sistema.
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

        // Información de usuario.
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

        // Título del menú.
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

        // Opciones del menú.
        JPanel opciones = new JPanel(
                new GridLayout(0, 1, 0, 9)
        );
        opciones.setOpaque(false);

        agregarBotonMenu(opciones, "⌂   Inicio", "Inicio");
        agregarBotonMenu(opciones, "🚗   Vehículos", "Vehículos");
        agregarBotonMenu(opciones, "👥   Clientes", "Clientes");
        agregarBotonMenu(opciones, "♟   Conductores", "Conductores");
        agregarBotonMenu(opciones, "▤   Contratos", "Contratos");
        agregarBotonMenu(opciones, "⚙   Mantenimientos", "Mantenimientos");
        agregarBotonMenu(opciones, "✚   Coberturas", "Coberturas");
        agregarBotonMenu(opciones, "▥   Reportes", "Reportes");

        // Separador y cierre de sesión.
        JPanel parteInferior = new JPanel();
        parteInferior.setOpaque(false);
        parteInferior.setLayout(
                new BoxLayout(parteInferior, BoxLayout.Y_AXIS)
        );

        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(210, 220, 230));

        JButton botonCerrar = crearBotonMenu(
                "⇥   Cerrar sesión",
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

        // Estilo inicial de Inicio.
        if ("Inicio".equals(nombrePanel)) {
            botonActivo = boton;
            boton.setBackground(azulSeleccionado);
            boton.setForeground(azulPrincipal);
        }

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

    // Resalta la opción seleccionada.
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

    private void ejecutarOpcion(String nombrePanel) {

        // Los dos roles tienen acceso a todos los módulos.
        cardLayout.show(panelContenido, nombrePanel);
    }

    // ================= PANTALLA DE INICIO =================

    private JPanel crearPanelInicio(String nombreUsuario) {

        JPanel panel = new JPanel(new BorderLayout(20, 22));
        panel.setBackground(fondo);
        panel.setBorder(
                new EmptyBorder(25, 28, 23, 28)
        );

        // Encabezado de bienvenida.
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

        // Banner.
        JPanel banner = crearBanner(nombreUsuario);

        // Tarjetas informativas.
        JPanel panelTarjetas = new JPanel(
                new GridLayout(1, 4, 13, 0)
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
                        "👥"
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

        panelTarjetas.add(
                crearTarjeta(
                        "MANTENIMIENTOS",
                        "Control preventivo",
                        "Registra y consulta el mantenimiento de la flota.",
                        "⚙"
                )
        );

        // Zona central.
        JPanel centro = new JPanel(
                new BorderLayout(0, 22)
        );
        centro.setOpaque(false);

        centro.add(banner, BorderLayout.NORTH);
        centro.add(panelTarjetas, BorderLayout.CENTER);

        // Pie de pantalla.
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

            // Sombra.
            g2.setColor(new Color(10, 25, 42, 75));
            g2.fillOval(x + 15, y + 48, 220, 22);

            // Techo.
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

            // Detalle lateral.
            g2.setColor(new Color(120, 170, 205));
            g2.fillRoundRect(
                    x + 20, y + 18, 225, 5, 5, 5
            );

            // Faros.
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

            // Centros.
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

            dispose();

            accionCerrarSesion.run();
        }
    }
}
