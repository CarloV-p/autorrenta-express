
package pe.edu.utp.autorenta.application.service;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.exception.VehiculoNoDisponibleException;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.ContratoCorporativo;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.creacional.builder.ContratoCorporativoBuilder;
import pe.edu.utp.autorenta.patrones.creacional.factory.ContratoFactory;
import pe.edu.utp.autorenta.patrones.creacional.factory.ContratoFactoryProvider;
import pe.edu.utp.autorenta.patrones.creacional.singleton.GestorCentralFlota;
import pe.edu.utp.autorenta.persistence.dao.ContratoDAO;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;

public class ContratoService {
    private final ContratoDAO contratoDAO;
    private final VehiculoDAO vehiculoDAO;
    private final GestorCentralFlota gestor = GestorCentralFlota.getInstance();

    public ContratoService(ContratoDAO contratoDAO, VehiculoDAO vehiculoDAO) {
        this.contratoDAO = contratoDAO;
        this.vehiculoDAO = vehiculoDAO;
    }

    // contrato simple: la fábrica se elige según el tipo del vehículo
    public ContratoAlquiler crearContrato(Cliente cliente, Vehiculo vehiculo, LocalDate inicio, LocalDate fin) {
        ContratoFactory fabrica = ContratoFactoryProvider.para(vehiculo == null ? null : vehiculo.getTipo());
        return crearContrato(fabrica, cliente, vehiculo, inicio, fin);
    }

    public ContratoAlquiler crearContrato(ContratoFactory fabrica, Cliente cliente, Vehiculo vehiculo,
                                          LocalDate inicio, LocalDate fin) {
        ContratoAlquiler contrato = fabrica.generar(cliente, vehiculo, inicio, fin);
        validarDisponibilidad(contrato);
        return contrato;
    }

    // contrato corporativo armado con el Builder
    public ContratoCorporativo crearContratoCorporativo(ContratoCorporativoBuilder builder) {
        ContratoCorporativo contrato = builder.build();
        double estimado = contrato.getVehiculo().getPrecioBasePorDia() * contrato.getDiasAlquiler();
        contrato.setDepositoGarantia(gestor.calcularDeposito(estimado));
        validarDisponibilidad(contrato);
        return contrato;
    }

    // reserva el vehículo y guarda el contrato
    public ContratoAlquiler registrarContrato(ContratoAlquiler contrato) {
        String placa = contrato.getVehiculo().getPlaca();
        Vehiculo vehiculo = gestor.reservar(placa);
        try {
            contratoDAO.guardar(contrato);
            vehiculoDAO.actualizar(vehiculo);
            return contrato;
        } catch (RuntimeException e) {
            gestor.liberar(placa);
            throw e;
        }
    }

    public Optional<ContratoAlquiler> buscarPorId(int id) {
        return contratoDAO.buscarPorId(id);
    }

    public List<ContratoAlquiler> listarTodos() {
        return contratoDAO.listarTodos();
    }

    public List<ContratoAlquiler> listarPorCliente(int idCliente) {
        return contratoDAO.listarPorCliente(idCliente);
    }

    private void validarDisponibilidad(ContratoAlquiler c) {
        Vehiculo v = c.getVehiculo();
        if (!v.estaDisponible()
                || contratoDAO.existeContratoActivoEnRango(v.getPlaca(), c.getFechaInicio(), c.getFechaFin())) {
            throw new VehiculoNoDisponibleException(v.getPlaca());
        }
    }
}