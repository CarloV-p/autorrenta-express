package pe.edu.utp.autorenta.application.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.application.service.MantenimientoService;
import pe.edu.utp.autorenta.application.service.VehiculoService;
import pe.edu.utp.autorenta.domain.enums.EstadoVehiculo;
import pe.edu.utp.autorenta.domain.enums.TipoVehiculo;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

// Patrón GRASP: Controlador (Gestiona las peticiones de la UI Swing sobre la flota de vehículos)
// Principios SOLID: SRP y DIP (delega en VehiculoService y MantenimientoService manteniendo BD y Singleton sincronizados)
// Autor: Chamorro Casani Oscar Gonzalo
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final MantenimientoService mantenimientoService;

    public VehiculoController(VehiculoService vehiculoService, MantenimientoService mantenimientoService) {
        if (vehiculoService == null || mantenimientoService == null) {
            throw new DatosInvalidosException("VehiculoService y MantenimientoService no pueden ser nulos.");
        }
        this.vehiculoService = vehiculoService;
        this.mantenimientoService = mantenimientoService;
    }

    public Vehiculo registrarVehiculo(Vehiculo vehiculo) {
        asegurarFlotaSincronizada();
        Vehiculo guardado = vehiculoService.registrar(vehiculo);
        mantenimientoService.verificarYNotificarMantenimiento(guardado);
        return guardado;
    }

    public Vehiculo registrarVehiculo(String placa, String marca, String modelo, TipoVehiculo tipo,
                                      double kilometraje, double precioBasePorDia, double kmProximoMantenimiento) {
        Vehiculo nuevo = new Vehiculo(placa, marca, modelo, tipo, EstadoVehiculo.DISPONIBLE,
                kilometraje, precioBasePorDia, kmProximoMantenimiento);
        return registrarVehiculo(nuevo);
    }

    public void actualizarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new DatosInvalidosException("El vehículo a actualizar no puede ser nulo.");
        }
        asegurarFlotaSincronizada();
        vehiculoService.actualizar(vehiculo);
        mantenimientoService.verificarYNotificarMantenimiento(vehiculo);
    }

    public void eliminarVehiculo(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("Debe proporcionar una placa válida para eliminar.");
        }
        asegurarFlotaSincronizada();
        vehiculoService.eliminar(placa.trim().toUpperCase());
    }

    public Optional<Vehiculo> buscarPorPlaca(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("La placa de búsqueda no puede estar vacía.");
        }
        asegurarFlotaSincronizada();
        String placaNormalizada = placa.trim().toUpperCase();
        return vehiculoService.listarFlota().stream()
                .filter(v -> v.getPlaca().equals(placaNormalizada))
                .findFirst();
    }

    public List<Vehiculo> listarTodos() {
        asegurarFlotaSincronizada();
        return vehiculoService.listarFlota();
    }

    public List<Vehiculo> listarDisponibles() {
        asegurarFlotaSincronizada();
        return vehiculoService.listarDisponibles();
    }

    public List<Vehiculo> listarPorEstado(EstadoVehiculo estado) {
        if (estado == null) {
            throw new DatosInvalidosException("El estado de filtrado no puede ser nulo.");
        }
        asegurarFlotaSincronizada();
        return vehiculoService.listarFlota().stream()
                .filter(v -> v.getEstado() == estado)
                .toList();
    }

    public List<Vehiculo> listarPorTipo(TipoVehiculo tipo) {
        if (tipo == null) {
            throw new DatosInvalidosException("El tipo de vehículo no puede ser nulo.");
        }
        asegurarFlotaSincronizada();
        return vehiculoService.listarPorTipo(tipo);
    }

    public List<Vehiculo> listarDisponiblesEnRango(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new DatosInvalidosException("El rango de fechas para buscar disponibilidad no es válido.");
        }
        asegurarFlotaSincronizada();
        return vehiculoService.listarDisponiblesEntre(fechaInicio, fechaFin);
    }

    public boolean actualizarKilometraje(String placa, double nuevoKilometraje) {
        return mantenimientoService.actualizarKilometrajeYVerificar(placa, nuevoKilometraje);
    }

    public void cambiarEstado(String placa, EstadoVehiculo nuevoEstado) {
        if (placa == null || placa.isBlank() || nuevoEstado == null) {
            throw new DatosInvalidosException("La placa y el nuevo estado son obligatorios.");
        }
        Vehiculo vehiculo = buscarPorPlaca(placa)
                .orElseThrow(() -> new DatosInvalidosException("No existe el vehículo con placa: " + placa));
        vehiculo.setEstado(nuevoEstado);
        vehiculoService.actualizar(vehiculo);
    }

    private void asegurarFlotaSincronizada() {
        if (vehiculoService.listarFlota().isEmpty()) {
            vehiculoService.sincronizarFlota();
        }
    }
}
