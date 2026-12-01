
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
import pe.edu.utp.autorenta.application.service.ContratoService;
import pe.edu.utp.autorenta.application.service.MantenimientoService;
import pe.edu.utp.autorenta.application.service.PagoService;
import pe.edu.utp.autorenta.application.service.TarifaService;
import pe.edu.utp.autorenta.application.service.ValidacionLicenciaService;
import pe.edu.utp.autorenta.application.service.VehiculoService;

import pe.edu.utp.autorenta.config.ConexionBD;

import pe.edu.utp.autorenta.domain.model.PoliticaDeposito;

import pe.edu.utp.autorenta.persistence.dao.UsuarioDAO;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;
import pe.edu.utp.autorenta.persistence.dao.MantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.AlertaMantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.ClienteDAO;
import pe.edu.utp.autorenta.persistence.dao.CoberturaDAO;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;
import pe.edu.utp.autorenta.persistence.dao.ContratoDAO;
import pe.edu.utp.autorenta.persistence.dao.PagoDAO;

import pe.edu.utp.autorenta.persistence.dao.impl.UsuarioDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.VehiculoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.MantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.AlertaMantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ClienteDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.CoberturaDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ConductorDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ContratoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.PagoDAOImpl;

import pe.edu.utp.autorenta.patrones.estructural.adapter.ReniecLicenciaAdapter;
import pe.edu.utp.autorenta.patrones.estructural.adapter.ValidadorLicencia;
import pe.edu.utp.autorenta.patrones.comportamiento.observer.AlertaMantenimientoObserver;

import pe.edu.utp.autorenta.vista.swing.LoginFrame;
import pe.edu.utp.autorenta.vista.swing.MainFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciarAplicacion);
    }

    private static void iniciarAplicacion() {

        try {
            // Inicializar la base de datos.
            ConexionBD conexion = new ConexionBD();
            conexion.inicializarEsquema();

            // Política compartida por los servicios.
            PoliticaDeposito politicaDeposito =
                    PoliticaDeposito.porDefecto();

            // AUTENTICACIÓN
            UsuarioDAO usuarioDAO =
                    new UsuarioDAOImpl(conexion);

            AutenticacionService autenticacionService =
                    new AutenticacionService(usuarioDAO);

            // VEHÍCULOS
            VehiculoDAO vehiculoDAO =
                    new VehiculoDAOImpl(conexion);

            VehiculoService vehiculoService =
                    new VehiculoService(vehiculoDAO);

            // CLIENTES
            ClienteDAO clienteDAO =
                    new ClienteDAOImpl(conexion);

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

            // CONTRATOS
            ContratoDAO contratoDAO =
                    new ContratoDAOImpl(
                            conexion,
                            clienteDAO,
                            vehiculoDAO,
                            conductorDAO,
                            coberturaDAO
                    );

            ContratoService contratoService =
                    new ContratoService(
                            contratoDAO,
                            vehiculoDAO
                    );

            // PAGOS
            PagoDAO pagoDAO =
                    new PagoDAOImpl(conexion);

            PagoService pagoService =
                    new PagoService(
                            pagoDAO,
                            contratoDAO
                    );

            // TARIFAS
            TarifaService tarifaService =
                    new TarifaService(politicaDeposito);

            // VALIDACIÓN DE LICENCIAS
            ValidadorLicencia validadorLicencia =
                    new ReniecLicenciaAdapter();

            ValidacionLicenciaService validacionLicenciaService =
                    new ValidacionLicenciaService(
                            validadorLicencia
                    );

            // MANTENIMIENTO
            MantenimientoDAO mantenimientoDAO =
                    new MantenimientoDAOImpl(conexion);

            AlertaMantenimientoDAO alertaDAO =
                    new AlertaMantenimientoDAOImpl(conexion);

            MantenimientoService mantenimientoService =
                    new MantenimientoService(
                            mantenimientoDAO,
                            vehiculoDAO,
                            vehiculoService,
                            alertaDAO,
                            politicaDeposito
                    );

            // Registrar el observador de alertas.
            mantenimientoService.agregarObservador(
                    new AlertaMantenimientoObserver(alertaDAO)
            );

            MantenimientoController mantenimientoController =
                    new MantenimientoController(
                            mantenimientoService,
                            alertaDAO
                    );

            // CONTROLADOR DE VEHÍCULOS
            VehiculoController vehiculoController =
                    new VehiculoController(
                            vehiculoService,
                            mantenimientoService
                    );

            // FACHADA PRINCIPAL DE ALQUILERES
            RentaVehiculoFacade rentaFacade =
                    new RentaVehiculoFacade(
                            contratoService,
                            vehiculoService,
                            clienteService,
                            conductorService,
                            pagoService,
                            validacionLicenciaService,
                            tarifaService,
                            mantenimientoService,
                            contratoDAO,
                            coberturaDAO
                    );

            AlquilerController alquilerController =
                    new AlquilerController(
                            rentaFacade,
                            tarifaService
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
                        "Ingrese su usuario y contrasena.",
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
                            "Usuario o contrasena incorrectos, "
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
