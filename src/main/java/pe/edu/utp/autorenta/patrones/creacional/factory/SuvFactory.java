
package pe.edu.utp.autorenta.patrones.creacional.factory;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

public class SuvFactory extends ContratoFactory {

    @Override
    public TipoVehiculo tipoSoportado() {
        return TipoVehiculo.SUV_4X4;
    }

    @Override
    protected ContratoAlquiler crearContrato(Cliente cliente, Vehiculo vehiculo,
                                             LocalDate inicio, LocalDate fin) {
        ContratoAlquiler contrato = new ContratoAlquiler(cliente, vehiculo, inicio, fin);
        contrato.setTipoCobro(TipoCobro.POR_DIA);
        contrato.setKilometrajePactado(200.0 * contrato.getDiasAlquiler());
        return contrato;
    }

    @Override
    protected double factorDeposito() {
        return 1.25;
    }
}