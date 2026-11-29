
package pe.edu.utp.autorenta.application.service;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.autorenta.domain.enums.MetodoPago;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.ContratoAlquiler;
import pe.edu.utp.autorenta.domain.model.Pago;
import pe.edu.utp.autorenta.persistence.dao.ContratoDAO;
import pe.edu.utp.autorenta.persistence.dao.PagoDAO;

public class PagoService {
    private final PagoDAO pagoDAO;
    private final ContratoDAO contratoDAO;

    public PagoService(PagoDAO pagoDAO, ContratoDAO contratoDAO) {
        this.pagoDAO = pagoDAO;
        this.contratoDAO = contratoDAO;
    }

    public Pago registrarPago(int idContrato, double monto, MetodoPago metodo) {
        contratoDAO.buscarPorId(idContrato)
                .orElseThrow(() -> new DatosInvalidosException("No existe el contrato #" + idContrato + "."));
        return pagoDAO.registrar(new Pago(idContrato, LocalDate.now(), monto, metodo));
    }

    public List<Pago> listarPorContrato(int idContrato) {
        return pagoDAO.listarPorContrato(idContrato);
    }

    public double totalPagado(int idContrato) {
        return pagoDAO.listarPorContrato(idContrato).stream().mapToDouble(Pago::getMonto).sum();
    }

    // lo que falta pagar del contrato (nunca negativo)
    public double saldoPendiente(int idContrato) {
        ContratoAlquiler c = contratoDAO.buscarPorId(idContrato)
                .orElseThrow(() -> new DatosInvalidosException("No existe el contrato #" + idContrato + "."));
        return Math.max(0, c.getMontoTotal() - totalPagado(idContrato));
    }
}