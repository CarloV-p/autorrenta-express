
package pe.edu.utp.autorenta.application.service;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.persistence.dao.CoberturaDAO;

public class CoberturaService {

    private final CoberturaDAO coberturaDAO;

    public CoberturaService(CoberturaDAO coberturaDAO) {
        if (coberturaDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de coberturas no puede ser nulo."
            );
        }

        this.coberturaDAO = coberturaDAO;
    }

    public CoberturaSeguro registrarCobertura(CoberturaSeguro cobertura) {
        if (cobertura == null) {
            throw new IllegalArgumentException(
                    "La cobertura no puede ser nula."
            );
        }

        if (coberturaDAO.buscarPorTipo(cobertura.getTipo()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe una cobertura de este tipo."
            );
        }

        return coberturaDAO.guardar(cobertura);
    }

    public List<CoberturaSeguro> listarCoberturas() {
        return coberturaDAO.listarTodos();
    }

    public Optional<CoberturaSeguro> buscarCoberturaPorId(int id) {
        if (id <= 0) {
            return Optional.empty();
        }

        return coberturaDAO.buscarPorId(id);
    }

    public void actualizarCobertura(CoberturaSeguro cobertura) {
        if (cobertura == null) {
            throw new IllegalArgumentException(
                    "La cobertura no puede ser nula."
            );
        }

        if (!coberturaDAO.buscarPorId(
                cobertura.getIdCobertura()).isPresent()) {
            throw new IllegalArgumentException(
                    "La cobertura no existe."
            );
        }

        coberturaDAO.actualizar(cobertura);
    }

    public void eliminarCobertura(int id) {
        if (!coberturaDAO.buscarPorId(id).isPresent()) {
            throw new IllegalArgumentException(
                    "La cobertura no existe."
            );
        }

        coberturaDAO.eliminar(id);
    }
}
