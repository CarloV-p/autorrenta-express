
package pe.edu.utp.autorenta.application.service;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.creacional.singleton.GestorCentralFlota;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;

public class VehiculoService {
    private final VehiculoDAO dao;
    private final GestorCentralFlota gestor = GestorCentralFlota.getInstance();

    public VehiculoService(VehiculoDAO dao) {
        this.dao = dao;
    }

    // carga a memoria lo que hay en la BD (se llama al iniciar la aplicación)
    public void sincronizarFlota() {
        gestor.cargarFlota(dao.listarTodos());
    }

    public Vehiculo registrar(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new DatosInvalidosException("El vehículo es obligatorio.");
        }
        if (dao.buscarPorId(vehiculo.getPlaca()).isPresent()) {
            throw new DatosInvalidosException("Ya existe un vehículo con la placa " + vehiculo.getPlaca() + ".");
        }
        dao.guardar(vehiculo);
        gestor.registrar(vehiculo);
        return vehiculo;
    }

    public void actualizar(Vehiculo vehiculo) {
        dao.actualizar(vehiculo);
        gestor.registrar(vehiculo);
    }

    public void eliminar(String placa) {
        dao.eliminar(placa);
        gestor.quitar(placa);
    }

    public List<Vehiculo> listarFlota() {
        return gestor.getFlota();
    }

    public List<Vehiculo> listarDisponibles() {
        return gestor.listarDisponibles();
    }

    public List<Vehiculo> listarPorTipo(TipoVehiculo tipo) {
        return dao.listarPorTipo(tipo).stream().map(this::deLaFlota).toList();
    }

    // disponibles que no tienen un contrato activo que se cruce con esas fechas
    public List<Vehiculo> listarDisponiblesEntre(LocalDate inicio, LocalDate fin) {
        return dao.listarDisponiblesEntre(inicio, fin).stream().map(this::deLaFlota).toList();
    }

    // devuelve la copia de la pizarra (una sola por placa) si existe
    private Vehiculo deLaFlota(Vehiculo v) {
        return gestor.buscar(v.getPlaca()).orElse(v);
    }
}
