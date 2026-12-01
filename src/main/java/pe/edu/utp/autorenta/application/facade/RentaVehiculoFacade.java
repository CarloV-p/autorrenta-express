package pe.edu.utp.autorenta.application.facade;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.application.service.ClienteService;
import pe.edu.utp.autorenta.application.service.ConductorService;
import pe.edu.utp.autorenta.application.service.ContratoService;
import pe.edu.utp.autorenta.application.service.MantenimientoService;
import pe.edu.utp.autorenta.application.service.PagoService;
import pe.edu.utp.autorenta.application.service.TarifaService;
import pe.edu.utp.autorenta.application.service.ValidacionLicenciaService;
import pe.edu.utp.autorenta.application.service.VehiculoService;
import pe.edu.utp.autorenta.domain.enums.EstadoContrato;
import pe.edu.utp.autorenta.domain.enums.MetodoPago;
import pe.edu.utp.autorenta.domain.enums.TipoCobertura;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.exception.LicenciaInvalidaException;
import pe.edu.utp.autorenta.domain.exception.VehiculoNoDisponibleException;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.ContratoCorporativo;
import pe.edu.utp.autorenta.domain.model.Cotizacion;
import pe.edu.utp.autorenta.domain.model.Pago;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.creacional.builder.ContratoCorporativoBuilder;
import pe.edu.utp.autorenta.persistence.dao.CoberturaDAO;
import pe.edu.utp.autorenta.persistence.dao.ContratoDAO;

// Patrón GoF: Facade (Orquesta los servicios de los Perfiles 2, 3 y 4: Factory, Builder, Singleton, Adapter, Strategy, Decorator y Observer)
// Principios SOLID: SRP (flujo macro de contratación) y DIP (inyección exclusiva por constructor)
// GRASP: Bajo Acoplamiento, Alta Cohesión e Indirección
// Autor: Chamorro Casani Oscar Gonzalo
public class RentaVehiculoFacade {

    private final ContratoService contratoService;
    private final VehiculoService vehiculoService;
    private final ClienteService clienteService;
    private final ConductorService conductorService;
    private final PagoService pagoService;
    private final ValidacionLicenciaService validacionLicenciaService;
    private final TarifaService tarifaService;
    private final MantenimientoService mantenimientoService;
    private final ContratoDAO contratoDAO;
    private final CoberturaDAO coberturaDAO;

    // Constructor con Inyección de Dependencias estricta (DIP)
    public RentaVehiculoFacade(ContratoService contratoService,
                               VehiculoService vehiculoService,
                               ClienteService clienteService,
                               ConductorService conductorService,
                               PagoService pagoService,
                               ValidacionLicenciaService validacionLicenciaService,
                               TarifaService tarifaService,
                               MantenimientoService mantenimientoService,
                               ContratoDAO contratoDAO,
                               CoberturaDAO coberturaDAO) {
        if (contratoService == null || vehiculoService == null || clienteService == null
                || conductorService == null || pagoService == null || validacionLicenciaService == null
                || tarifaService == null || mantenimientoService == null
                || contratoDAO == null || coberturaDAO == null) {
            throw new DatosInvalidosException("Ninguna dependencia de RentaVehiculoFacade puede ser nula.");
        }
        this.contratoService = contratoService;
        this.vehiculoService = vehiculoService;
        this.clienteService = clienteService;
        this.conductorService = conductorService;
        this.pagoService = pagoService;
        this.validacionLicenciaService = validacionLicenciaService;
        this.tarifaService = tarifaService;
        this.mantenimientoService = mantenimientoService;
        this.contratoDAO = contratoDAO;
        this.coberturaDAO = coberturaDAO;
    }

    public Cotizacion cotizarAlquiler(String placa, LocalDate fechaInicio, LocalDate fechaFin,
                                      TipoCobro tipoCobro, List<TipoCobertura> tiposCobertura) {
        Vehiculo vehiculo = buscarVehiculoEnFlota(placa);
        List<CoberturaSeguro> coberturas = resolverCoberturasPorTipo(tiposCobertura);
        return tarifaService.generarCotizacion(vehiculo, fechaInicio, fechaFin, tipoCobro, coberturas);
    }

    public Cotizacion cotizarAlquiler(Vehiculo vehiculo, LocalDate fechaInicio, LocalDate fechaFin,
                                      TipoCobro tipoCobro, List<CoberturaSeguro> coberturas) {
        return tarifaService.generarCotizacion(vehiculo, fechaInicio, fechaFin, tipoCobro, coberturas);
    }

    // Flujo completo: Adapter (licencias) -> Strategy + Decorator (tarifa) -> Singleton/DAO (contrato) -> Pago con compensación
    public ContratoAlquiler registrarAlquiler(ContratoAlquiler contrato, MetodoPago metodoPago) {
        if (contrato == null) {
            throw new DatosInvalidosException("El contrato a registrar no puede ser nulo.");
        }

        asegurarFlotaSincronizada();
        Vehiculo vehiculoFlota = buscarVehiculoEnFlota(contrato.getVehiculo().getPlaca());

        if (!vehiculoFlota.estaDisponible() || contratoDAO.existeContratoActivoEnRango(
                vehiculoFlota.getPlaca(), contrato.getFechaInicio(), contrato.getFechaFin())) {
            throw new VehiculoNoDisponibleException(vehiculoFlota.getPlaca());
        }

        // 1. Asegurar cliente persistido mediante ClienteService
        Cliente cliente = asegurarClientePersistido(contrato.getCliente());
        contrato.setCliente(cliente);
        contrato.setVehiculo(vehiculoFlota);

        // 2. Validar licencias con Adapter (ValidacionLicenciaService) y asegurar conductores persistidos
        validarYAsegurarConductores(contrato);

        // 3. Sincronizar coberturas con el catálogo
        sincronizarCoberturasConCatalogo(contrato);

        // 4. Calcular monto final aplicando Strategy + Decorator
        contrato.setKilometrajeInicial(vehiculoFlota.getKilometraje());
        
        // Asegura un límite de kilometraje pactado por defecto cuando se cobra POR_DIA (evita kmPactado = 0)
        if (contrato.getTipoCobro() == TipoCobro.POR_DIA && contrato.getKilometrajePactado() <= 0) {
            contrato.setKilometrajePactado(150.0 * contrato.getDiasAlquiler());
        }
        
        tarifaService.calcularMontoContrato(contrato);

        // 5. Reservar en Singleton (GestorCentralFlota) y guardar contrato + estado ALQUILADO en BD
        ContratoAlquiler contratoGuardado = contratoService.registrarContrato(contrato);

        // 6. Registrar pago inicial con compensación si falla para evitar estado inconsistente
        if (contratoGuardado.getMontoTotal() > 0) {
            MetodoPago metodoEfectivo = metodoPago != null ? metodoPago : MetodoPago.EFECTIVO;
            try {
                pagoService.registrarPago(contratoGuardado.getIdContrato(),
                        contratoGuardado.getMontoTotal(), metodoEfectivo);
            } catch (RuntimeException ex) {
                revertirRegistroAlquiler(contratoGuardado, vehiculoFlota);
                throw ex;
            }
        }

        return contratoGuardado;
    }

    // Registra un contrato simple usando Factory Method a través de ContratoService
    public ContratoAlquiler registrarAlquilerSimple(String dniCliente, String placa,
                                                    LocalDate fechaInicio, LocalDate fechaFin,
                                                    TipoCobro tipoCobro, List<String> dnisConductores,
                                                    List<TipoCobertura> tiposCobertura,
                                                    MetodoPago metodoPago) {
        if (dniCliente == null || dniCliente.isBlank()) {
            throw new DatosInvalidosException("El DNI del cliente es obligatorio.");
        }

        Cliente cliente = clienteService.buscarPorDni(dniCliente.trim())
                .orElseThrow(() -> new DatosInvalidosException("No se encontró un cliente con DNI: " + dniCliente));
        Vehiculo vehiculo = buscarVehiculoEnFlota(placa);

        // Crea el contrato mediante el Factory Method correspondiente al TipoVehiculo
        ContratoAlquiler contrato = contratoService.crearContrato(cliente, vehiculo, fechaInicio, fechaFin);
        if (tipoCobro != null) {
            contrato.setTipoCobro(tipoCobro);
        }

        if (dnisConductores != null) {
            for (String dniCond : dnisConductores) {
                if (dniCond != null && !dniCond.isBlank()) {
                    Conductor conductor = conductorService.buscarPorDni(dniCond.trim())
                            .orElseThrow(() -> new DatosInvalidosException("No existe conductor con DNI: " + dniCond));
                    contrato.agregarConductor(conductor);
                }
            }
        }

        for (CoberturaSeguro cobertura : resolverCoberturasPorTipo(tiposCobertura)) {
            contrato.agregarCobertura(cobertura);
        }

        return registrarAlquiler(contrato, metodoPago);
    }

    // Registra un contrato corporativo multitramo usando el Builder a través de ContratoService
    public ContratoCorporativo registrarAlquilerCorporativo(ContratoCorporativoBuilder builder,
                                                            MetodoPago metodoPago) {
        if (builder == null) {
            throw new DatosInvalidosException("El builder del contrato corporativo es obligatorio.");
        }
        ContratoCorporativo contrato = contratoService.crearContratoCorporativo(builder);
        return (ContratoCorporativo) registrarAlquiler(contrato, metodoPago);
    }

    // Finaliza el alquiler, recalcula exceso de km, cobra diferencia, libera en BD/Singleton y dispara Observer
    public ContratoAlquiler finalizarAlquilerYActualizarKilometraje(int idContrato,
                                                                    double kilometrajeDevolucion,
                                                                    MetodoPago metodoPagoDiferencia) {
        ContratoAlquiler contrato = contratoService.buscarPorId(idContrato)
                .orElseThrow(() -> new DatosInvalidosException("No existe el contrato con ID: " + idContrato));

        // Validar kilometraje contra el odómetro actual del vehículo ANTES de modificar el contrato
        String placa = contrato.getVehiculo().getPlaca();
        Vehiculo vehiculo = buscarVehiculoEnFlota(placa);
        if (kilometrajeDevolucion < vehiculo.getKilometraje()) {
            throw new DatosInvalidosException("El kilometraje de devolución (" + kilometrajeDevolucion
                    + ") no puede ser menor al kilometraje actual del vehículo (" + vehiculo.getKilometraje() + ").");
        }

        EstadoContrato estadoPrevio = contrato.getEstadoContrato();
        Double kmFinalPrevio = contrato.getKilometrajeFinal();
        double montoInicial = contrato.getMontoTotal();

        contrato.finalizar(kilometrajeDevolucion);
        double montoFinal = tarifaService.calcularMontoContrato(contrato);
        contratoDAO.actualizar(contrato);

        double diferencia = montoFinal - montoInicial;
        if (diferencia > 0.01) {
            MetodoPago metodo = metodoPagoDiferencia != null ? metodoPagoDiferencia : MetodoPago.EFECTIVO;
            try {
                pagoService.registrarPago(contrato.getIdContrato(), diferencia, metodo);
            } catch (RuntimeException ex) {
                // Compensa el estado del contrato si falla el cobro del recargo
                contrato.setEstadoContrato(estadoPrevio);
                contrato.setKilometrajeFinal(kmFinalPrevio);
                contrato.setMontoTotal(montoInicial);
                contratoDAO.actualizar(contrato);
                throw ex;
            }
        }

        vehiculo.marcarDisponible();
        vehiculoService.actualizar(vehiculo);

        mantenimientoService.actualizarKilometrajeYVerificar(placa, kilometrajeDevolucion);

        contrato.setVehiculo(buscarVehiculoEnFlota(placa));
        return contrato;
    }

    public ContratoAlquiler finalizarAlquilerYActualizarKilometraje(int idContrato, double kilometrajeDevolucion) {
        return finalizarAlquilerYActualizarKilometraje(idContrato, kilometrajeDevolucion, MetodoPago.EFECTIVO);
    }

    public void cancelarAlquiler(int idContrato) {
        ContratoAlquiler contrato = contratoService.buscarPorId(idContrato)
                .orElseThrow(() -> new DatosInvalidosException("No existe el contrato con ID: " + idContrato));

        contrato.cancelar();
        contratoDAO.actualizarEstado(idContrato, EstadoContrato.CANCELADO);

        Vehiculo vehiculo = buscarVehiculoEnFlota(contrato.getVehiculo().getPlaca());
        vehiculo.marcarDisponible();
        vehiculoService.actualizar(vehiculo);
    }

    public List<ContratoAlquiler> listarContratos() {
        return contratoService.listarTodos();
    }

    public List<ContratoAlquiler> listarContratosPorEstado(EstadoContrato estado) {
        if (estado == null) {
            throw new DatosInvalidosException("El estado de contrato es obligatorio.");
        }
        return contratoDAO.listarPorEstado(estado);
    }

    public List<ContratoAlquiler> listarContratosPorCliente(int idCliente) {
        return contratoService.listarPorCliente(idCliente);
    }

    public List<ContratoAlquiler> listarContratosPorVehiculo(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("La placa es obligatoria.");
        }
        return contratoDAO.listarPorVehiculo(placa.trim().toUpperCase());
    }

    public Optional<ContratoAlquiler> buscarContratoPorId(int idContrato) {
        return contratoService.buscarPorId(idContrato);
    }

    public List<Vehiculo> listarVehiculosDisponibles(LocalDate inicio, LocalDate fin) {
        asegurarFlotaSincronizada();
        return vehiculoService.listarDisponiblesEntre(inicio, fin);
    }

    public List<CoberturaSeguro> listarCatalogoCoberturas() {
        return coberturaDAO.listarTodos();
    }

    public List<Pago> listarPagosPorContrato(int idContrato) {
        return pagoService.listarPorContrato(idContrato);
    }

    private void asegurarFlotaSincronizada() {
        if (vehiculoService.listarFlota().isEmpty()) {
            vehiculoService.sincronizarFlota();
        }
    }

    private Vehiculo buscarVehiculoEnFlota(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("La placa del vehículo es obligatoria.");
        }
        asegurarFlotaSincronizada();
        String placaNormalizada = placa.trim().toUpperCase();
        return vehiculoService.listarFlota().stream()
                .filter(v -> v.getPlaca().equals(placaNormalizada))
                .findFirst()
                .orElseThrow(() -> new DatosInvalidosException("No existe el vehículo con placa: " + placa));
    }

    private Cliente asegurarClientePersistido(Cliente cliente) {
        if (cliente == null) {
            throw new DatosInvalidosException("El cliente del contrato es obligatorio.");
        }
        if (cliente.getIdCliente() > 0) {
            return cliente;
        }
        return clienteService.buscarPorDni(cliente.getDni())
                .orElseGet(() -> clienteService.registrar(cliente));
    }

    private void validarYAsegurarConductores(ContratoAlquiler contrato) {
        LocalDate fechaFin = contrato.getFechaFin();
        for (Conductor conductor : contrato.getConductores()) {
            // Valida licencia mediante el patrón Adapter (RENIEC + vigencia local)
            validacionLicenciaService.validarConductor(conductor);

            if (fechaFin != null && !conductor.licenciaVigente(fechaFin)) {
                throw new LicenciaInvalidaException(conductor.getNroLicencia(),
                        "vence antes de la finalización del alquiler (" + conductor.getFechaVencimientoLicencia() + ")");
            }
            if (conductor.getIdConductor() <= 0) {
                Optional<Conductor> existente = conductorService.buscarPorDni(conductor.getDni());
                if (existente.isPresent()) {
                    conductor.setIdConductor(existente.get().getIdConductor());
                } else {
                    conductorService.registrar(conductor);
                }
            }
        }
    }

    private void sincronizarCoberturasConCatalogo(ContratoAlquiler contrato) {
        for (CoberturaSeguro cobertura : contrato.getCoberturas()) {
            if (cobertura.getIdCobertura() <= 0) {
                coberturaDAO.buscarPorTipo(cobertura.getTipo())
                        .ifPresent(cat -> cobertura.setIdCobertura(cat.getIdCobertura()));
            }
        }
    }

    private List<CoberturaSeguro> resolverCoberturasPorTipo(List<TipoCobertura> tiposCobertura) {
        List<CoberturaSeguro> resultado = new ArrayList<>();
        if (tiposCobertura == null || tiposCobertura.isEmpty()) {
            return resultado;
        }
        for (TipoCobertura tipo : tiposCobertura) {
            if (tipo != null) {
                CoberturaSeguro cob = coberturaDAO.buscarPorTipo(tipo)
                        .orElseThrow(() -> new DatosInvalidosException("Cobertura no encontrada en catálogo: " + tipo));
                resultado.add(cob);
            }
        }
        return resultado;
    }

    private void revertirRegistroAlquiler(ContratoAlquiler contratoGuardado, Vehiculo vehiculo) {
        if (contratoGuardado.getIdContrato() > 0) {
            contratoDAO.eliminar(contratoGuardado.getIdContrato());
        }
        vehiculo.marcarDisponible();
        vehiculoService.actualizar(vehiculo);
    }
}
