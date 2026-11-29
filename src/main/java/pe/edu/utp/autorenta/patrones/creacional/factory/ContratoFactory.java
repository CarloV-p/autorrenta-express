
package pe.edu.utp.autorenta.patrones.creacional.factory;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.creacional.singleton.GestorCentralFlota;

public abstract class ContratoFactory {

    // para qué tipo de vehículo sirve esta fábrica
    public abstract TipoVehiculo tipoSoportado();

    // el "factory method": cada fábrica hija decide cómo crear su contrato
    protected abstract ContratoAlquiler crearContrato(Cliente cliente, Vehiculo vehiculo,
                                                      LocalDate inicio, LocalDate fin);

    // multiplicador del depósito (las hijas pueden cambiarlo)
    protected double factorDeposito() {
        return 1.0;
    }

    public final ContratoAlquiler generar(Cliente cliente, Vehiculo vehiculo,
                                          LocalDate inicio, LocalDate fin) {
        if (vehiculo == null || vehiculo.getTipo() != tipoSoportado()) {
            throw new DatosInvalidosException("Esta fábrica solo crea contratos para vehículos " + tipoSoportado() + ".");
        }
        ContratoAlquiler contrato = crearContrato(cliente, vehiculo, inicio, fin);
        double estimado = vehiculo.getPrecioBasePorDia() * contrato.getDiasAlquiler();
        double deposito = GestorCentralFlota.getInstance().calcularDeposito(estimado) * factorDeposito();
        contrato.setDepositoGarantia(deposito);
        return contrato;
    }
}