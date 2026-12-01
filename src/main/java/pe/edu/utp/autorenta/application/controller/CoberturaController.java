
package pe.edu.utp.autorenta.application.controller;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.application.service.CoberturaService;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;

public class CoberturaController {

    private final CoberturaService coberturaService;

    public CoberturaController(CoberturaService coberturaService) {
        if (coberturaService == null) {
            throw new IllegalArgumentException(
                    "El servicio de coberturas no puede ser nulo."
            );
        }

        this.coberturaService = coberturaService;
    }

    public CoberturaSeguro registrarCobertura(CoberturaSeguro cobertura) {
        return coberturaService.registrarCobertura(cobertura);
    }

    public List<CoberturaSeguro> listarCoberturas() {
        return coberturaService.listarCoberturas();
    }

    public Optional<CoberturaSeguro> buscarCoberturaPorId(int id) {
        return coberturaService.buscarCoberturaPorId(id);
    }

    public void actualizarCobertura(CoberturaSeguro cobertura) {
        coberturaService.actualizarCobertura(cobertura);
    }

    public void eliminarCobertura(int id) {
        coberturaService.eliminarCobertura(id);
    }
}
