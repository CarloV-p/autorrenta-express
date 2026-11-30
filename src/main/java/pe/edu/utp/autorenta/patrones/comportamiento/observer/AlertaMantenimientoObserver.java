package pe.edu.utp.autorenta.patrones.comportamiento.observer;

import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.AlertaMantenimiento;
import pe.edu.utp.autorenta.domain.model.Vehiculo;
import pe.edu.utp.autorenta.persistence.dao.AlertaMantenimientoDAO;

// Patrón GoF: ConcreteObserver (Reacciona ante exceso de kilometraje guardando la alerta en SQLite)
// Principios SOLID: SRP (gestiona solo la creación de la alerta) y DIP (depende solo de AlertaMantenimientoDAO)
// GRASP: Creador, Experto en Información y Bajo Acoplamiento
// Autor: Chamorro Casani Oscar Gonzalo
public class AlertaMantenimientoObserver implements ObservadorMantenimiento {

    private final AlertaMantenimientoDAO alertaMantenimientoDAO;

    // Constructor con Inyección de Dependencias (DIP)
    public AlertaMantenimientoObserver(AlertaMantenimientoDAO alertaMantenimientoDAO) {
        if (alertaMantenimientoDAO == null) {
            throw new DatosInvalidosException("El DAO de alertas de mantenimiento no puede ser nulo.");
        }
        this.alertaMantenimientoDAO = alertaMantenimientoDAO;
    }

    @Override
    public void actualizar(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new DatosInvalidosException("El vehículo notificado al observador no puede ser nulo.");
        }
        if (!vehiculo.requiereMantenimiento()) {
            return;
        }

        // Evita duplicar alertas si el vehículo ya tiene una alerta pendiente de atención
        boolean tieneAlertaPendiente = alertaMantenimientoDAO.listarPorVehiculo(vehiculo.getPlaca())
                .stream()
                .anyMatch(alerta -> !alerta.isAtendida());

        if (!tieneAlertaPendiente) {
            AlertaMantenimiento nuevaAlerta = AlertaMantenimiento.para(vehiculo);
            alertaMantenimientoDAO.registrar(nuevaAlerta);
        }
    }
}
