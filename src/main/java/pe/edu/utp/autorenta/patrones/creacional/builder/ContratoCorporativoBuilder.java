
package pe.edu.utp.autorenta.patrones.creacional.builder;
// @author Burgos Huanca Luis Joseph

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import pe.edu.utp.autorenta.domain.enums.TipoCobro;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.domain.model.CoberturaSeguro;
import pe.edu.utp.autorenta.domain.model.Conductor;
import pe.edu.utp.autorenta.domain.model.ContratoCorporativo;
import pe.edu.utp.autorenta.domain.model.TramoContrato;
import pe.edu.utp.autorenta.domain.model.Vehiculo;

public class ContratoCorporativoBuilder {
    private Cliente cliente;
    private Vehiculo vehiculo;
    private LocalDate inicio;
    private LocalDate fin;
    private String razonSocial;
    private String ruc;
    private double kmPactado;
    private double limiteMensual;
    private final List<Conductor> conductores = new ArrayList<>();
    private final List<CoberturaSeguro> clausulasSeguro = new ArrayList<>();
    private final List<TramoContrato> tramos = new ArrayList<>();

    public ContratoCorporativoBuilder arrendatario(Cliente cliente) {
        this.cliente = cliente;
        return this;
    }

    public ContratoCorporativoBuilder empresa(String razonSocial, String ruc) {
        this.razonSocial = razonSocial;
        this.ruc = ruc;
        return this;
    }

    public ContratoCorporativoBuilder vehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
        return this;
    }

    public ContratoCorporativoBuilder periodo(LocalDate inicio, LocalDate fin) {
        this.inicio = inicio;
        this.fin = fin;
        return this;
    }

    public ContratoCorporativoBuilder conductorAutorizado(Conductor conductor) {
        conductores.add(conductor);
        return this;
    }

    public ContratoCorporativoBuilder kilometrajePactado(double km) {
        this.kmPactado = km;
        return this;
    }

    public ContratoCorporativoBuilder limiteMensual(double km) {
        this.limiteMensual = km;
        return this;
    }

    public ContratoCorporativoBuilder clausulaSeguro(CoberturaSeguro cobertura) {
        clausulasSeguro.add(cobertura);
        return this;
    }

    public ContratoCorporativoBuilder tramo(LocalDate desde, LocalDate hasta, String destino) {
        tramos.add(new TramoContrato(desde, hasta, destino));
        return this;
    }

    public ContratoCorporativo build() {
        if (conductores.isEmpty()) {
            throw new DatosInvalidosException("El contrato corporativo necesita al menos un conductor autorizado.");
        }
        if (tramos.isEmpty()) {
            throw new DatosInvalidosException("El contrato corporativo necesita al menos un tramo.");
        }
        // el constructor de Carlo valida cliente, vehiculo, fechas y razon social
        ContratoCorporativo contrato = new ContratoCorporativo(cliente, vehiculo, inicio, fin, razonSocial);
        for (TramoContrato t : tramos) {
            if (t.getFechaInicioTramo().isBefore(inicio) || t.getFechaFinTramo().isAfter(fin)) {
                throw new DatosInvalidosException("El tramo '" + t.getDestino() + "' queda fuera del periodo del contrato.");
            }
            contrato.agregarTramo(t);
        }
        conductores.forEach(contrato::agregarConductor);
        clausulasSeguro.forEach(contrato::agregarCobertura);
        contrato.setRuc(ruc);
        contrato.setKilometrajePactado(kmPactado);
        contrato.setLimiteKilometrajeMensual(limiteMensual);
        contrato.setTipoCobro(TipoCobro.MENSUAL_CORPORATIVO);
        return contrato;
    }
}