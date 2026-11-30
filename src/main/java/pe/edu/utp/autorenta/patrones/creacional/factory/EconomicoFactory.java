
package pe.edu.utp.autorenta.patrones.creacional.factory;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

public class EconomicoFactory extends ContratoFactory {

    @Override
    public TipoVehiculo tipoSoportado() {
        return TipoVehiculo.ECONOMICO;
    }

    @Override
    protected ContratoAlquiler crearContrato(Cliente cliente, Vehiculo vehiculo,
                                             LocalDate inicio, LocalDate fin) {
        ContratoAlquiler contrato = new ContratoAlquiler(cliente, vehiculo, inicio, fin);
        contrato.setTipoCobro(TipoCobro.POR_DIA);
        contrato.setKilometrajePactado(100.0 * contrato.getDiasAlquiler());
        return contrato;
    }
}