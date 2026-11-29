
package pe.edu.utp.autorenta.application.service;
// @author Burgos Huanca Luis Joseph

import java.util.List;
import java.util.Optional;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Cliente;
import pe.edu.utp.autorenta.persistence.dao.ClienteDAO;

public class ClienteService {
    private final ClienteDAO dao;

    public ClienteService(ClienteDAO dao) {
        this.dao = dao;
    }

    public Cliente registrar(Cliente cliente) {
        if (cliente == null) {
            throw new DatosInvalidosException("El cliente es obligatorio.");
        }
        if (dao.buscarPorDni(cliente.getDni()).isPresent()) {
            throw new DatosInvalidosException("Ya existe un cliente con el DNI " + cliente.getDni() + ".");
        }
        return dao.guardar(cliente);
    }

    public void actualizar(Cliente cliente) {
        dao.actualizar(cliente);
    }

    public void eliminar(int idCliente) {
        dao.eliminar(idCliente);
    }

    public Optional<Cliente> buscarPorId(int idCliente) {
        return dao.buscarPorId(idCliente);
    }

    public Optional<Cliente> buscarPorDni(String dni) {
        return dao.buscarPorDni(dni);
    }

    public List<Cliente> listarTodos() {
        return dao.listarTodos();
    }
}
