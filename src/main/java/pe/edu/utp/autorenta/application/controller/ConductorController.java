
package pe.edu.utp.autorenta.application.controller;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.application.service.ConductorService;
import pe.edu.utp.autorenta.config.ConexionBD;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;
import pe.edu.utp.autorenta.persistence.dao.impl.ConductorDAOImpl;

public class ConductorController {

    private final ConductorService conductorService;
    private final ConductorDAO conductorDAO;

    public ConductorController() {
        ConexionBD conexion = new ConexionBD();
        conexion.inicializarEsquema();

        this.conductorDAO = new ConductorDAOImpl(conexion);
        this.conductorService = new ConductorService(conductorDAO);
    }

    public ConductorController(
            ConductorService conductorService,
            ConductorDAO conductorDAO) {

        if (conductorService == null || conductorDAO == null) {
            throw new IllegalArgumentException(
                    "Las dependencias no pueden ser nulas."
            );
        }

        this.conductorService = conductorService;
        this.conductorDAO = conductorDAO;
    }

    public Conductor registrar(Conductor conductor) {
        return conductorService.registrar(conductor);
    }

    public void actualizar(Conductor conductor) {
        conductorService.actualizar(conductor);
    }

    public void eliminar(int idConductor) {
        conductorService.eliminar(idConductor);
    }

    public Optional<Conductor> buscarPorId(int idConductor) {
        return conductorService.buscarPorId(idConductor);
    }

    public Optional<Conductor> buscarPorDni(String dni) {
        return conductorService.buscarPorDni(dni);
    }

    public Optional<Conductor> buscarPorNroLicencia(String nroLicencia) {
        return conductorDAO.buscarPorNroLicencia(nroLicencia);
    }

    public List<Conductor> listarTodos() {
        return conductorService.listarTodos();
    }
}
