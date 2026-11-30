
package pe.edu.utp.autorenta.patrones.creacional.factory;
// @author Burgos Huanca Luis Joseph

import java.util.EnumMap;
import java.util.Map;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;

public final class ContratoFactoryProvider {

    private static final Map<TipoVehiculo, ContratoFactory> FABRICAS = new EnumMap<>(TipoVehiculo.class);

    static {
        registrar(new EconomicoFactory());
        registrar(new SuvFactory());
        registrar(new CamionetaFactory());
        registrar(new ElectricoFactory());
    }

    private ContratoFactoryProvider() {}

    private static void registrar(ContratoFactory fabrica) {
        FABRICAS.put(fabrica.tipoSoportado(), fabrica);
    }

    public static ContratoFactory para(TipoVehiculo tipo) {
        ContratoFactory fabrica = tipo == null ? null : FABRICAS.get(tipo);
        if (fabrica == null) {
            throw new DatosInvalidosException("No hay fábrica de contratos para el tipo de vehículo: " + tipo);
        }
        return fabrica;
    }
}