
package pe.edu.utp.autorenta.patrones.creacional.factory;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

public class ElectricoFactory extends ContratoFactory {

    @Override
    public TipoVehiculo tipoSoportado() {
        return TipoVehiculo.ELECTRICO;
    }

    @Override
    protected ContratoAlquiler crearContrato(Cliente cliente, Vehiculo vehiculo,
                                             LocalDate inicio, LocalDate fin) {
        ContratoAlquiler contrato = new ContratoAlquiler(cliente, vehiculo, inicio, fin);
        contrato.setTipoCobro(TipoCobro.KILOMETRAJE_LIBRE);
        contrato.setKilometrajePactado(0);
        return contrato;
    }

    @Override
    protected double factorDeposito() {
        return 1.5;
    }
}