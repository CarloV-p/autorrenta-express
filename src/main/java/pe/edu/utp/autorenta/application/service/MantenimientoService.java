package pe.edu.utp.autorenta.application.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.enums.EstadoMantenimiento;
import pe.edu.utp.autorenta.domain.enums.TipoMantenimiento;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.AlertaMantenimiento;
import pe.edu.utp.autorenta.domain.model.Mantenimiento;
import pe.edu.utp.autorenta.domain.model.PoliticaDeposito;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.patrones.comportamiento.observer.ObservadorMantenimiento;
import pe.edu.utp.autorenta.patrones.comportamiento.observer.SujetoFlota;
import pe.edu.utp.autorenta.persistence.dao.AlertaMantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.MantenimientoDAO;
import pe.edu.utp.autorenta.persistence.dao.VehiculoDAO;

// Patrón GoF: ConcreteSubject del patrón Observer (implementa SujetoFlota y notifica alertas de km)
// Principios SOLID: SRP, OCP y DIP (recibe todas sus dependencias y la política única por constructor)
// GRASP: Experto en Información, Bajo Acoplamiento y Alta Cohesión
// Autor: Chamorro Casani Oscar Gonzalo
public class MantenimientoService implements SujetoFlota {

    private final MantenimientoDAO mantenimientoDAO;
    private final VehiculoDAO vehiculoDAO;
    private final VehiculoService vehiculoService;
    private final AlertaMantenimientoDAO alertaMantenimientoDAO;
    private final PoliticaDeposito politicaDeposito;
    private final List<ObservadorMantenimiento> observadores;

    // Constructor con Inyección de Dependencias estricta (DIP); los observadores se suscriben externamente
    public MantenimientoService(MantenimientoDAO mantenimientoDAO,
                                VehiculoDAO vehiculoDAO,
                                VehiculoService vehiculoService,
                                AlertaMantenimientoDAO alertaMantenimientoDAO,
                                PoliticaDeposito politicaDeposito) {
        if (mantenimientoDAO == null || vehiculoDAO == null || vehiculoService == null
                || alertaMantenimientoDAO == null || politicaDeposito == null) {
            throw new DatosInvalidosException("Las dependencias de MantenimientoService no pueden ser nulas.");
        }
        this.mantenimientoDAO = mantenimientoDAO;
        this.vehiculoDAO = vehiculoDAO;
        this.vehiculoService = vehiculoService;
        this.alertaMantenimientoDAO = alertaMantenimientoDAO;
        this.politicaDeposito = politicaDeposito;
        this.observadores = new ArrayList<>();
    }

    @Override
    public final void agregarObservador(ObservadorMantenimiento observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void eliminarObservador(ObservadorMantenimiento observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores(Vehiculo vehiculo) {
        for (ObservadorMantenimiento observador : observadores) {
            observador.actualizar(vehiculo);
        }
    }

    // Actualiza el kilometraje en BD y en el Singleton (VehiculoService) y dispara el Observer si supera el límite
    public boolean actualizarKilometrajeYVerificar(String placa, double nuevoKilometraje) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("La placa del vehículo es obligatoria.");
        }
        Vehiculo vehiculo = vehiculoDAO.buscarPorId(placa.trim().toUpperCase())
                .orElseThrow(() -> new DatosInvalidosException("No se encontró el vehículo con placa: " + placa));

        boolean requiereRevision = vehiculo.registrarKilometraje(nuevoKilometraje);
        vehiculoService.actualizar(vehiculo);

        if (requiereRevision) {
            notificarObservadores(vehiculo);
        }
        return requiereRevision;
    }

    public boolean verificarYNotificarMantenimiento(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new DatosInvalidosException("El vehículo a evaluar no puede ser nulo.");
        }
        if (vehiculo.requiereMantenimiento()) {
            notificarObservadores(vehiculo);
            return true;
        }
        return false;
    }

    public Mantenimiento registrarMantenimiento(Mantenimiento mantenimiento) {
        if (mantenimiento == null) {
            throw new DatosInvalidosException("Los datos del mantenimiento son obligatorios.");
        }
        Vehiculo vehiculo = vehiculoDAO.buscarPorId(mantenimiento.getPlaca())
                .orElseThrow(() -> new DatosInvalidosException("No existe el vehículo con placa: " + mantenimiento.getPlaca()));

        Mantenimiento guardado = mantenimientoDAO.guardar(mantenimiento);
        if (mantenimiento.getEstado() != EstadoMantenimiento.FINALIZADO) {
            vehiculo.enviarAMantenimiento();
            vehiculoService.actualizar(vehiculo);
        }
        return guardado;
    }

    public Mantenimiento registrarMantenimiento(String placa, LocalDate fecha, TipoMantenimiento tipo,
                                                double costo, String descripcion) {
        Mantenimiento nuevo = new Mantenimiento(placa, fecha, tipo, EstadoMantenimiento.EN_PROCESO, costo, descripcion);
        return registrarMantenimiento(nuevo);
    }

    // Finaliza la orden, sincroniza el vehículo a DISPONIBLE y marca atendidas sus alertas pendientes
    public void finalizarMantenimiento(int idMantenimiento, double costoFinal, String descripcionActualizada) {
        Mantenimiento mantenimiento = mantenimientoDAO.buscarPorId(idMantenimiento)
                .orElseThrow(() -> new DatosInvalidosException("No existe la orden de mantenimiento #" + idMantenimiento));

        mantenimiento.setEstado(EstadoMantenimiento.FINALIZADO);
        mantenimiento.setCosto(costoFinal);
        if (descripcionActualizada != null && !descripcionActualizada.isBlank()) {
            mantenimiento.setDescripcion(descripcionActualizada);
        }
        mantenimientoDAO.actualizar(mantenimiento);

        Vehiculo vehiculo = vehiculoDAO.buscarPorId(mantenimiento.getPlaca())
                .orElseThrow(() -> new DatosInvalidosException("No existe el vehículo asociado: " + mantenimiento.getPlaca()));

        vehiculo.marcarDisponible();
        if (vehiculo.getKilometraje() >= vehiculo.getKilometrajeProximoMantenimiento()
                || mantenimiento.getTipo() == TipoMantenimiento.PREVENTIVO) {
            vehiculo.programarSiguienteMantenimiento(politicaDeposito.getIntervaloKmMantenimiento());
        }
        vehiculoService.actualizar(vehiculo);

        List<AlertaMantenimiento> alertasVehiculo = alertaMantenimientoDAO.listarPorVehiculo(vehiculo.getPlaca());
        for (AlertaMantenimiento alerta : alertasVehiculo) {
            if (!alerta.isAtendida()) {
                alertaMantenimientoDAO.marcarAtendida(alerta.getIdAlerta());
            }
        }
    }

    public void finalizarMantenimiento(int idMantenimiento) {
        Mantenimiento mantenimiento = mantenimientoDAO.buscarPorId(idMantenimiento)
                .orElseThrow(() -> new DatosInvalidosException("No existe la orden de mantenimiento #" + idMantenimiento));
        finalizarMantenimiento(idMantenimiento, mantenimiento.getCosto(), mantenimiento.getDescripcion());
    }
    
    public void actualizarMantenimiento(Mantenimiento mantenimiento) {
        if (mantenimiento == null || mantenimiento.getIdMantenimiento() <= 0) {
            throw new DatosInvalidosException("Debe indicar una orden de mantenimiento válida para actualizar.");
        }
        if (mantenimiento.getEstado() == EstadoMantenimiento.FINALIZADO) {
            finalizarMantenimiento(mantenimiento.getIdMantenimiento(), mantenimiento.getCosto(), mantenimiento.getDescripcion());
            return;
        }
        mantenimientoDAO.actualizar(mantenimiento);
    }

    public void eliminarMantenimiento(int idMantenimiento) {
        mantenimientoDAO.eliminar(idMantenimiento);
    }

    public List<Mantenimiento> listarTodos() {
        return mantenimientoDAO.listarTodos();
    }

    public List<Mantenimiento> listarPorVehiculo(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new DatosInvalidosException("La placa es obligatoria para consultar el historial.");
        }
        return mantenimientoDAO.listarPorVehiculo(placa.trim().toUpperCase());
    }

    public Optional<Mantenimiento> buscarPorId(int idMantenimiento) {
        return mantenimientoDAO.buscarPorId(idMantenimiento);
    }
}
