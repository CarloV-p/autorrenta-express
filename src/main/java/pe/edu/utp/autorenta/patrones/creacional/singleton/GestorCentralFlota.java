
package pe.edu.utp.autorenta.patrones.creacional.singleton;
// @author Burgos Huanca Luis Joseph

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.exception.VehiculoNoDisponibleException;
import pe.edu.utp.autorenta.domain.model.PoliticaDeposito;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

public class GestorCentralFlota {
    private static GestorCentralFlota instancia;

    private final Map<String, Vehiculo> flota = new LinkedHashMap<>();
    private PoliticaDeposito politica = PoliticaDeposito.porDefecto();

    private GestorCentralFlota() {}

    public static synchronized GestorCentralFlota getInstance() {
        if (instancia == null) {
            instancia = new GestorCentralFlota();
        }
        return instancia;
    }

    // politica de deposito
    public synchronized PoliticaDeposito getPolitica() {
        return politica;
    }

    public synchronized double calcularDeposito(double montoEstimado) {
        return politica.calcularDeposito(montoEstimado);
    }

    // flota
    public synchronized void cargarFlota(Collection<Vehiculo> vehiculos) {
        flota.clear();
        vehiculos.forEach(v -> flota.put(v.getPlaca(), v));
    }

    public synchronized void registrar(Vehiculo vehiculo) {
        flota.put(vehiculo.getPlaca(), vehiculo);
    }

    public synchronized void quitar(String placa) {
        flota.remove(normalizar(placa));
    }

    public synchronized Optional<Vehiculo> buscar(String placa) {
        return Optional.ofNullable(flota.get(normalizar(placa)));
    }

    public synchronized List<Vehiculo> getFlota() {
        return List.copyOf(flota.values());
    }

    public synchronized List<Vehiculo> listarDisponibles() {
        return flota.values().stream().filter(Vehiculo::estaDisponible).toList();
    }

    // marca el vehiculo como ALQUILADO; si ya estaba ocupado, lanza error
    public synchronized Vehiculo reservar(String placa) {
        Vehiculo v = flota.get(normalizar(placa));
        if (v == null) {
            throw new VehiculoNoDisponibleException(placa);
        }
        v.marcarAlquilado();
        return v;
    }

    public synchronized void liberar(String placa) {
        Vehiculo v = flota.get(normalizar(placa));
        if (v != null) {
            v.marcarDisponible();
        }
    }

    private static String normalizar(String placa) {
        return placa == null ? "" : placa.trim().toUpperCase();
    }
}
