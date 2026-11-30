package pe.edu.utp.autorenta.patrones.comportamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.autorenta.application.controller.AlquilerController;
import pe.edu.utp.autorenta.application.controller.AutenticacionController;
import pe.edu.utp.autorenta.application.controller.MantenimientoController;
import pe.edu.utp.autorenta.application.controller.VehiculoController;
import pe.edu.utp.autorenta.application.facade.RentaVehiculoFacade;
import pe.edu.utp.autorenta.application.service.AutenticacionService;
import pe.edu.utp.autorenta.application.service.ClienteService;
import pe.edu.utp.autorenta.application.service.ConductorService;
import pe.edu.utp.autorenta.application.service.ContratoService;
import pe.edu.utp.autorenta.application.service.MantenimientoService;
import pe.edu.utp.autorenta.application.service.PagoService;
import pe.edu.utp.autorenta.application.service.TarifaService;
import pe.edu.utp.autorenta.application.service.ValidacionLicenciaService;
import pe.edu.utp.autorenta.application.service.VehiculoService;
import pe.edu.utp.autorenta.config.ConexionBD;
import pe.edu.utp.autorenta.domain.enums.EstadoContrato;
import pe.edu.utp.autorenta.domain.enums.EstadoVehiculo;
import pe.edu.utp.autorenta.domain.enums.MetodoPago;
import pe.edu.utp.autorenta.domain.enums.RolUsuario;
import pe.edu.utp.autorenta.domain.enums.TipoCobertura;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.exception.LicenciaInvalidaException;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Cotizacion;
import pe.edu.utp.autorenta.domain.model.PoliticaDeposito;
import pe.edu.utp.autorenta.domain.model.Usuario;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.comportamiento.observer.AlertaMantenimientoObserver;
import pe.edu.utp.autorenta.patrones.creacional.singleton.GestorCentralFlota;
import pe.edu.utp.autorenta.patrones.estructural.adapter.ReniecLicenciaAdapter;
import pe.edu.utp.autorenta.persistence.dao.AlertaMantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.ClienteDAO;
import pe.edu.utp.autorenta.persistence.dao.CoberturaDAO;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;
import pe.edu.utp.autorenta.persistence.dao.ContratoDAO;
import pe.edu.utp.autorenta.persistence.dao.MantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.PagoDAO;
import pe.edu.utp.autorenta.persistence.dao.UsuarioDAO;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;
import pe.edu.utp.autorenta.persistence.dao.impl.AlertaMantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ClienteDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.CoberturaDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ConductorDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.ContratoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.MantenimientoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.PagoDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.UsuarioDAOImpl;
import pe.edu.utp.autorenta.persistence.dao.impl.VehiculoDAOImpl;

// Pruebas unitarias y de integración del Perfil 4: Strategy + Decorator, Observer, Facade y Controladores
// Autor: Chamorro Casani Oscar Gonzalo
class Perfil4PatronesTest {

    private TarifaService tarifaService;
    private VehiculoController vehiculoController;
    private MantenimientoController mantenimientoController;
    private AlquilerController alquilerController;
    private AutenticacionController autenticacionController;
    private ConductorService conductorService;
    private CoberturaDAO coberturaDAO;

    @BeforeEach
    void preparar() throws IOException {
        Path archivo = Files.createTempFile("autorenta-perfil4-test", ".db");
        Files.deleteIfExists(archivo);

        ConexionBD bd = new ConexionBD("jdbc:sqlite:" + archivo);
        bd.inicializarEsquema();

        ClienteDAO clienteDAO = new ClienteDAOImpl(bd);
        VehiculoDAO vehiculoDAO = new VehiculoDAOImpl(bd);
        ConductorDAO conductorDAO = new ConductorDAOImpl(bd);
        coberturaDAO = new CoberturaDAOImpl(bd);
        ContratoDAO contratoDAO = new ContratoDAOImpl(bd, clienteDAO, vehiculoDAO, conductorDAO, coberturaDAO);
        PagoDAO pagoDAO = new PagoDAOImpl(bd);
        MantenimientoDAO mantenimientoDAO = new MantenimientoDAOImpl(bd);
        AlertaMantenimientoDAO alertaDAO = new AlertaMantenimientoDAOImpl(bd);
        UsuarioDAO usuarioDAO = new UsuarioDAOImpl(bd);

        VehiculoService vehiculoService = new VehiculoService(vehiculoDAO);
        vehiculoService.sincronizarFlota();

        ClienteService clienteService = new ClienteService(clienteDAO);
        conductorService = new ConductorService(conductorDAO);
        ContratoService contratoService = new ContratoService(contratoDAO, vehiculoDAO);
        PagoService pagoService = new PagoService(pagoDAO, contratoDAO);
        ValidacionLicenciaService validacionLicenciaService = new ValidacionLicenciaService(new ReniecLicenciaAdapter());
        AutenticacionService autenticacionService = new AutenticacionService(usuarioDAO);

        PoliticaDeposito politicaUnica = GestorCentralFlota.getInstance().getPolitica();
        tarifaService = new TarifaService(politicaUnica);

        MantenimientoService mantenimientoService = new MantenimientoService(
                mantenimientoDAO, vehiculoDAO, vehiculoService, alertaDAO, politicaUnica);
        mantenimientoService.agregarObservador(new AlertaMantenimientoObserver(alertaDAO));

        RentaVehiculoFacade facade = new RentaVehiculoFacade(
                contratoService, vehiculoService, clienteService, conductorService,
                pagoService, validacionLicenciaService, tarifaService, mantenimientoService,
                contratoDAO, coberturaDAO);

        vehiculoController = new VehiculoController(vehiculoService, mantenimientoService);
        mantenimientoController = new MantenimientoController(mantenimientoService, alertaDAO);
        alquilerController = new AlquilerController(facade, tarifaService);
        autenticacionController = new AutenticacionController(autenticacionService);
    }

    @Test
    void strategyYDecoratorCalculanTarifaIntegrada() {
        // ABC-123 cuesta S/ 80 por día; GPS cuesta S/ 8/día; Seguro Todo Riesgo S/ 25/día
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fin = LocalDate.of(2026, 12, 6); // 5 días

        // POR_DIA: (80 * 5) + (8 * 5) + (25 * 5) = 400 + 40 + 125 = 565
        Cotizacion cotPorDia = alquilerController.cotizarAlquiler(
                "ABC-123", inicio, fin, TipoCobro.POR_DIA,
                List.of(TipoCobertura.GPS, TipoCobertura.TODO_RIESGO));
        assertEquals(565.0, cotPorDia.getMontoEstimado(), 0.01);

        // KILOMETRAJE_LIBRE (+25%): (80 * 5 * 1.25) + (8 * 5) = 500 + 40 = 540
        Cotizacion cotKmLibre = alquilerController.cotizarAlquiler(
                "ABC-123", inicio, fin, TipoCobro.KILOMETRAJE_LIBRE,
                List.of(TipoCobertura.GPS));
        assertEquals(540.0, cotKmLibre.getMontoEstimado(), 0.01);

        // MENSUAL_CORPORATIVO (-15%): (80 * 5 * 0.85) = 340
        Cotizacion cotCorp = alquilerController.cotizarAlquiler(
                "ABC-123", inicio, fin, TipoCobro.MENSUAL_CORPORATIVO, List.of());
        assertEquals(340.0, cotCorp.getMontoEstimado(), 0.01);

        // Verificar que la cadena Decorator construye la descripción esperada
        Vehiculo auto = vehiculoController.buscarPorPlaca("ABC-123").orElseThrow();
        CoberturaSeguro gps = coberturaDAO.buscarPorTipo(TipoCobertura.GPS).orElseThrow();
        String descripcion = tarifaService.construirTarifaDecorada(400.0, List.of(gps), 5).getDescripcion();
        assertTrue(descripcion.contains("Tarifa base"));
        assertTrue(descripcion.contains("Dispositivo GPS"));
        assertEquals("ABC-123", auto.getPlaca());
    }

    @Test
    void observerRegistraAlertaSinDuplicar() {
        // ABC-123 inicia en 12000 km con límite en 20000 km
        boolean alerta1 = vehiculoController.actualizarKilometraje("ABC-123", 20500);
        assertTrue(alerta1);
        assertEquals(1, mantenimientoController.listarAlertasActivas().size());

        // Una segunda actualización sobre el límite no debe duplicar la alerta pendiente
        boolean alerta2 = vehiculoController.actualizarKilometraje("ABC-123", 21000);
        assertTrue(alerta2);
        assertEquals(1, mantenimientoController.listarAlertasActivas().size());

        // Al atender la alerta, ya no figuran pendientes
        int idAlerta = mantenimientoController.listarAlertasActivas().get(0).getIdAlerta();
        mantenimientoController.atenderAlerta(idAlerta);
        assertEquals(0, mantenimientoController.listarAlertasActivas().size());
    }

    @Test
    void facadeIntegraFlujoCompletoAlquilerYDevolucion() {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fin = LocalDate.of(2026, 12, 4); // 3 días

        // 1. Registrar alquiler simple (Factory + Adapter + Strategy + Decorator + Singleton + Pago)
        ContratoAlquiler contrato = alquilerController.registrarAlquilerSimple(
                "12345678", "ABC-123", inicio, fin, TipoCobro.POR_DIA,
                List.of("87654321"), List.of(TipoCobertura.GPS), MetodoPago.TARJETA);

        assertTrue(contrato.getIdContrato() > 0);
        assertEquals(EstadoContrato.ACTIVO, contrato.getEstadoContrato());
        assertEquals(EstadoVehiculo.ALQUILADO,
                vehiculoController.buscarPorPlaca("ABC-123").orElseThrow().getEstado());
        assertEquals(1, alquilerController.listarPagosDeContrato(contrato.getIdContrato()).size());

        // 2. Finalizar alquiler superando el límite de mantenimiento (20500 km >= 20000 km)
        ContratoAlquiler finalizado = alquilerController.finalizarAlquiler(
                contrato.getIdContrato(), 20500, MetodoPago.EFECTIVO);

        assertEquals(EstadoContrato.FINALIZADO, finalizado.getEstadoContrato());
        assertEquals(EstadoVehiculo.DISPONIBLE,
                vehiculoController.buscarPorPlaca("ABC-123").orElseThrow().getEstado());
        assertFalse(mantenimientoController.listarAlertasActivas().isEmpty());
    }

    @Test
    void facadeRechazaLicenciaBloqueadaViaAdapter() {
        // En ApiReniecExterna, toda licencia terminada en 0000 figura bloqueada
        Conductor bloqueado = new Conductor("44556677", "Conductor Bloqueado", "Q12340000", LocalDate.of(2030, 12, 31));
        conductorService.registrar(bloqueado);

        assertThrows(LicenciaInvalidaException.class, () ->
                alquilerController.registrarAlquilerSimple(
                        "12345678", "ABC-123",
                        LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                        TipoCobro.POR_DIA, List.of("44556677"), List.of(), MetodoPago.EFECTIVO));
    }

    @Test
    void autenticacionControllerLoginYMensajeUnico() {
        Usuario admin = autenticacionController.iniciarSesion("admin", "admin123");
        assertEquals("admin", admin.getNombreUsuario());
        assertEquals(RolUsuario.ADMINISTRADOR, admin.getRol());

        DatosInvalidosException exUsuario = assertThrows(DatosInvalidosException.class,
                () -> autenticacionController.iniciarSesion("noexiste", "clave"));
        DatosInvalidosException exClave = assertThrows(DatosInvalidosException.class,
                () -> autenticacionController.iniciarSesion("admin", "claveIncorrecta"));

        // Ambos errores deben devolver exactamente el mismo mensaje para no revelar usuarios válidos
        assertEquals(exUsuario.getMessage(), exClave.getMessage());
    }
}
