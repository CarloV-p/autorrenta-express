package pe.edu.utp.autorenta.application.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Cotizacion;
import pe.edu.utp.autorenta.domain.model.PoliticaDeposito;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.comportamiento.strategy.AlquilerMensualCorporativo;
import pe.edu.utp.autorenta.patrones.comportamiento.strategy.EstrategiaCobro;
import pe.edu.utp.autorenta.patrones.comportamiento.strategy.KilometrajeLibre;
import pe.edu.utp.autorenta.patrones.comportamiento.strategy.TarifaPorDia;
import pe.edu.utp.autorenta.patrones.estructural.decorator.ConductorAdicionalDecorator;
import pe.edu.utp.autorenta.patrones.estructural.decorator.GPSDecorator;
import pe.edu.utp.autorenta.patrones.estructural.decorator.SeguroTodoRiesgoDecorator;
import pe.edu.utp.autorenta.patrones.estructural.decorator.SillaBebeDecorator;
import pe.edu.utp.autorenta.patrones.estructural.decorator.TarifaBase;
import pe.edu.utp.autorenta.patrones.estructural.decorator.TarifaComponent;

// Patrón GoF: Contexto de Strategy integrado con el patrón Decorator para coberturas adicionales
// Principios SOLID: SRP (cálculo de tarifas y cotizaciones), OCP y DIP (opera sobre EstrategiaCobro y TarifaComponent)
// GRASP: Experto en Información, Creador (Cotizacion) y Alta Cohesión
// Autor: Chamorro Casani Oscar Gonzalo
public class TarifaService {

    private final Map<TipoCobro, EstrategiaCobro> estrategias;
    private final PoliticaDeposito politicaDeposito;

    // Recibe la política central administrada por GestorCentralFlota (DIP y fuente única de parámetros)
    public TarifaService(PoliticaDeposito politicaDeposito) {
        if (politicaDeposito == null) {
            throw new DatosInvalidosException("La política de depósito no puede ser nula.");
        }
        this.politicaDeposito = politicaDeposito;
        this.estrategias = new EnumMap<>(TipoCobro.class);
        registrarEstrategiasPorDefecto();
    }

    private void registrarEstrategiasPorDefecto() {
        estrategias.put(TipoCobro.POR_DIA, new TarifaPorDia());
        estrategias.put(TipoCobro.KILOMETRAJE_LIBRE, new KilometrajeLibre());
        estrategias.put(TipoCobro.MENSUAL_CORPORATIVO, new AlquilerMensualCorporativo());
    }

    // Permite registrar nuevas estrategias sin modificar el servicio (OCP)
    public final void registrarEstrategia(TipoCobro tipoCobro, EstrategiaCobro estrategia) {
        if (tipoCobro == null || estrategia == null) {
            throw new DatosInvalidosException("El tipo de cobro y la estrategia son obligatorios.");
        }
        estrategias.put(tipoCobro, estrategia);
    }

    // Selecciona la estrategia sin mutar estado interno del servicio
    public EstrategiaCobro seleccionarEstrategia(TipoCobro tipoCobro) {
        if (tipoCobro == null) {
            throw new DatosInvalidosException("El tipo de cobro es obligatorio.");
        }
        EstrategiaCobro seleccionada = estrategias.get(tipoCobro);
        if (seleccionada == null) {
            throw new DatosInvalidosException("No existe una estrategia registrada para el tipo de cobro: " + tipoCobro);
        }
        return seleccionada;
    }

    public double calcularTarifaBase(Vehiculo vehiculo, int dias, TipoCobro tipoCobro) {
        EstrategiaCobro estrategia = seleccionarEstrategia(tipoCobro);
        return estrategia.calcularTarifa(vehiculo, dias);
    }

    // Integra Strategy + Decorator: envuelve el monto base con los decoradores correspondientes a cada cobertura
    public TarifaComponent construirTarifaDecorada(double montoBase, List<CoberturaSeguro> coberturas, int dias) {
        TarifaComponent tarifa = new TarifaBase(montoBase);
        if (coberturas == null || coberturas.isEmpty()) {
            return tarifa;
        }
        int diasEfectivos = Math.max(1, dias);
        for (CoberturaSeguro cobertura : coberturas) {
            if (cobertura != null) {
                tarifa = switch (cobertura.getTipo()) {
                    case TODO_RIESGO -> new SeguroTodoRiesgoDecorator(tarifa, cobertura, diasEfectivos);
                    case GPS -> new GPSDecorator(tarifa, cobertura, diasEfectivos);
                    case SILLA_BEBE -> new SillaBebeDecorator(tarifa, cobertura, diasEfectivos);
                    case CONDUCTOR_ADICIONAL -> new ConductorAdicionalDecorator(tarifa, cobertura, diasEfectivos);
                };
            }
        }
        return tarifa;
    }

    public double calcularCostoCoberturas(List<CoberturaSeguro> coberturas, int dias) {
        return construirTarifaDecorada(0.0, coberturas, dias).calcularTarifa();
    }

    public double calcularMontoTotal(Vehiculo vehiculo, LocalDate fechaInicio, LocalDate fechaFin,
                                     TipoCobro tipoCobro, List<CoberturaSeguro> coberturas) {
        validarFechas(fechaInicio, fechaFin);
        int dias = calcularDias(fechaInicio, fechaFin);
        double montoEstrategia = calcularTarifaBase(vehiculo, dias, tipoCobro);
        return construirTarifaDecorada(montoEstrategia, coberturas, dias).calcularTarifa();
    }

    // Calcula el monto final aplicando Strategy para el cobro base/exceso y Decorator para las coberturas
    public double calcularMontoContrato(ContratoAlquiler contrato) {
        if (contrato == null) {
            throw new DatosInvalidosException("El contrato no puede ser nulo.");
        }
        EstrategiaCobro estrategia = seleccionarEstrategia(contrato.getTipoCobro());
        double montoEstrategia = estrategia.calcularTarifa(contrato);
        TarifaComponent tarifaFinal = construirTarifaDecorada(
                montoEstrategia, contrato.getCoberturas(), contrato.getDiasAlquiler());
        double montoTotal = tarifaFinal.calcularTarifa();

        contrato.setMontoTotal(montoTotal);
        if (contrato.getDepositoGarantia() <= 0) {
            contrato.setDepositoGarantia(calcularDepositoGarantia(montoTotal));
        }
        return montoTotal;
    }

    // Devuelve la descripción acumulada generada por la cadena Decorator
    public String obtenerDetalleTarifa(ContratoAlquiler contrato) {
        if (contrato == null) {
            throw new DatosInvalidosException("El contrato no puede ser nulo.");
        }
        EstrategiaCobro estrategia = seleccionarEstrategia(contrato.getTipoCobro());
        double montoEstrategia = estrategia.calcularTarifa(contrato);
        return construirTarifaDecorada(
                montoEstrategia, contrato.getCoberturas(), contrato.getDiasAlquiler()).getDescripcion();
    }

    public double calcularDepositoGarantia(double montoEstimado) {
        return politicaDeposito.calcularDeposito(Math.max(0, montoEstimado));
    }

    public Cotizacion generarCotizacion(Vehiculo vehiculo, LocalDate fechaInicio, LocalDate fechaFin,
                                        TipoCobro tipoCobro, List<CoberturaSeguro> coberturas) {
        double montoEstimado = calcularMontoTotal(vehiculo, fechaInicio, fechaFin, tipoCobro, coberturas);
        double deposito = calcularDepositoGarantia(montoEstimado);
        return new Cotizacion(vehiculo, fechaInicio, fechaFin, tipoCobro, coberturas, montoEstimado, deposito);
    }

    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new DatosInvalidosException("Las fechas de inicio y fin son obligatorias.");
        }
        if (fin.isBefore(inicio)) {
            throw new DatosInvalidosException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
    }

    private int calcularDias(LocalDate inicio, LocalDate fin) {
        return (int) Math.max(1, ChronoUnit.DAYS.between(inicio, fin));
    }

    public PoliticaDeposito getPoliticaDeposito() {
        return politicaDeposito;
    }
}
