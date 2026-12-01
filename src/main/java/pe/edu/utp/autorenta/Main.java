
package pe.edu.utp.autorenta;

// @author Valdivia Paricahua Carlo Alexander
// @author Chirme Ccolque Edwards Alex
// @author Romero Pequeña Marlee Lucero
// @author Burgos Huanca Luis Joseph
// @author Chamorro Casani Oscar Gonzalo

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import pe.edu.utp.autorenta.application.controller.AlquilerController;
import pe.edu.utp.autorenta.application.controller.ClienteController;
import pe.edu.utp.autorenta.application.controller.CoberturaController;
import pe.edu.utp.autorenta.application.controller.ConductorController;
import pe.edu.utp.autorenta.application.controller.MantenimientoController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;

import pe.edu.utp.autorenta.application.facade.RentaVehiculoFacade;

import pe.edu.utp.autorenta.application.service.AutenticacionService;
import pe.edu.utp.autorenta.application.service.ClienteService;
import pe.edu.utp.autorenta.application.service.CoberturaService;
import pe.edu.utp.autorenta.application.service.ConductorService;
import pe.edu.utp.autorenta.application.service.MantenimientoService;

import pe.edu.utp.autorenta.config.ConexionBD;

import pe.edu.utp.autorenta.persistence.dao.UsuarioDAO;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;
import pe.edu.utp.autorenta.persistence.dao.MantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.AlertaMantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.ClienteDAO;
import pe.edu.utp.autorenta.persistence.dao.CoberturaDAO;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;

import pe.edu.utp.autorenta.persistence.dao.impl.UsuarioDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.VehiculoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.MantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.AlertaMantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ClienteDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.CoberturaDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ConductorDAOImpl;

import pe.edu.utp.autorenta.vista.swing.LoginFrame;
import pe.edu.utp.autorenta.vista.swing.MainFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciarAplicacion);
    }

    private static void iniciarAplicacion() {

        try {

            // Una única conexión compartida por los componentes.
            ConexionBD conexion = new ConexionBD();
            conexion.inicializarEsquema();

            // AUTENTICACIÓN
            UsuarioDAO usuarioDAO = new UsuarioDAOImpl(conexion);

            AutenticacionService autenticacionService =
                    new AutenticacionService(usuarioDAO);

            // VEHÍCULOS
            VehiculoDAO vehiculoDAO = new VehiculoDAOImpl(conexion);

            // MANTENIMIENTO
            MantenimientoDAO mantenimientoDAO =
                    new MantenimientoDAOImpl(conexion);

            AlertaMantenimientoDAO alertaDAO =
                    new AlertaMantenimientoDAOImpl(conexion);

            MantenimientoService mantenimientoService =
                    new MantenimientoService(
                            mantenimientoDAO,
                            vehiculoDAO,
                            alertaDAO
                    );

            MantenimientoController mantenimientoController =
                    new MantenimientoController(
                            mantenimientoService,
                            alertaDAO
                    );

            VehiculoController vehiculoController =
                    new VehiculoController(
                            vehiculoDAO,
                            mantenimientoService
                    );

            // CLIENTES
            ClienteDAO clienteDAO = new ClienteDAOImpl(conexion);

            ClienteService clienteService =
                    new ClienteService(clienteDAO);

            ClienteController clienteController =
                    new ClienteController(clienteService);

            // CONDUCTORES
            ConductorDAO conductorDAO =
                    new ConductorDAOImpl(conexion);

            ConductorService conductorService =
                    new ConductorService(conductorDAO);

            ConductorController conductorController =
                    new ConductorController(
                            conductorService,
                            conductorDAO
                    );

            // COBERTURAS
            CoberturaDAO coberturaDAO =
                    new CoberturaDAOImpl(conexion);

            CoberturaService coberturaService =
                    new CoberturaService(coberturaDAO);

            CoberturaController coberturaController =
                    new CoberturaController(coberturaService);

            // ALQUILERES
            RentaVehiculoFacade rentaFacade =
                    new RentaVehiculoFacade(conexion);

            AlquilerController alquilerController =
                    new AlquilerController(
                            rentaFacade,
                            rentaFacade.getTarifaService()
                    );

            // INICIAR SESIÓN
            mostrarLogin(
                    autenticacionService,
                    vehiculoController,
                    clienteController,
                    conductorController,
                    alquilerController,
                    coberturaController,
                    mantenimientoController
            );

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar AutoRenta Express:\n"
                            + ex.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void mostrarLogin(
            AutenticacionService autenticacionService,
            VehiculoController vehiculoController,
            ClienteController clienteController,
            ConductorController conductorController,
            AlquilerController alquilerController,
            CoberturaController coberturaController,
            MantenimientoController mantenimientoController) {

        LoginFrame login = new LoginFrame();

        login.getBtnIngresar().addActionListener(e -> {

            String nombreUsuario = login.obtenerUsuario();
            String contrasena = login.obtenerContrasena();

            if (nombreUsuario == null || nombreUsuario.isBlank()
                    || contrasena == null || contrasena.isBlank()) {

                login.mostrarMensaje(
                        "Ingrese su usuario y contraseña.",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {

                var usuarioAutenticado =
                        autenticacionService.autenticar(
                                nombreUsuario,
                                contrasena
                        );

                if (usuarioAutenticado.isEmpty()) {

                    login.mostrarMensaje(
                            "Usuario o contraseña incorrectos, "
                            + "o cuenta desactivada.",
                            JOptionPane.ERROR_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                var usuario = usuarioAutenticado.get();

                if (usuario.getRol() == null) {

                    login.mostrarMensaje(
                            "El usuario no tiene un rol asignado.",
                            JOptionPane.ERROR_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                // Abrir la ventana principal.
                MainFrame ventana = new MainFrame(
                        usuario.getNombreUsuario(),
                        usuario.getRol(),
                        () -> mostrarLogin(
                                autenticacionService,
                                vehiculoController,
                                clienteController,
                                conductorController,
                                alquilerController,
                                coberturaController,
                                mantenimientoController
                        ),
                        vehiculoController,
                        clienteController,
                        conductorController,
                        alquilerController,
                        coberturaController,
                        mantenimientoController
                );

                ventana.setVisible(true);
                login.dispose();

            } catch (RuntimeException ex) {

                login.mostrarMensaje(
                        "Error al validar el acceso: "
                                + ex.getMessage(),
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        login.setVisible(true);
    }
}
