
package pe.edu.utp.autorenta.application.service;
// @author Burgos Huanca Luis Joseph

import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.persistence.dao.ConductorDAO;

public class ConductorService {
    private final ConductorDAO dao;

    public ConductorService(ConductorDAO dao) {
        this.dao = dao;
    }

    public Conductor registrar(Conductor conductor) {
        if (conductor == null) {
            throw new DatosInvalidosException("El conductor es obligatorio.");
        }
        if (dao.buscarPorDni(conductor.getDni()).isPresent()) {
            throw new DatosInvalidosException("Ya existe un conductor con el DNI " + conductor.getDni() + ".");
        }
        if (dao.buscarPorNroLicencia(conductor.getNroLicencia()).isPresent()) {
            throw new DatosInvalidosException("Ya existe un conductor con la licencia " + conductor.getNroLicencia() + ".");
        }
        return dao.guardar(conductor);
    }

    public void actualizar(Conductor conductor) {
        dao.actualizar(conductor);
    }

    public void eliminar(int idConductor) {
        dao.eliminar(idConductor);
    }

    public Optional<Conductor> buscarPorId(int idConductor) {
        return dao.buscarPorId(idConductor);
    }

    public Optional<Conductor> buscarPorDni(String dni) {
        return dao.buscarPorDni(dni);
    }

    public List<Conductor> listarTodos() {
        return dao.listarTodos();
    }
}
