
package pe.edu.utp.autorenta.application.controller;


import java.util.List;
import java.util.Objects;
import java.util.Optional;

import pe.edu.utp.autorenta.application.service.ClienteService;
import pe.edu.utp.autorenta.domain.model.Cliente;

/**
 * Controlador encargado de coordinar las operaciones
 * del módulo de clientes entre la vista y el servicio.
 */
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = Objects.requireNonNull(
                clienteService,
                "El ClienteService no puede ser nulo."
        );
    }

    public Cliente registrarCliente(Cliente cliente) {
        return clienteService.registrar(cliente);
    }

    public void modificarCliente(Cliente cliente) {
        clienteService.actualizar(cliente);
    }

    public void eliminarCliente(int idCliente) {
        clienteService.eliminar(idCliente);
    }

    public Optional<Cliente> buscarPorId(int idCliente) {
        return clienteService.buscarPorId(idCliente);
    }

    public Optional<Cliente> buscarPorDni(String dni) {
        return clienteService.buscarPorDni(dni);
    }

    public List<Cliente> listarTodos() {
        return clienteService.listarTodos();
    }
}
