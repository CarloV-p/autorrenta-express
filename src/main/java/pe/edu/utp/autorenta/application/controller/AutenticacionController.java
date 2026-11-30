package pe.edu.utp.autorenta.application.controller;

import java.util.Optional;
import pe.edu.utp.autorenta.application.service.AutenticacionService;
import pe.edu.utp.autorenta.domain.exception.DatosInvalidosException;
import pe.edu.utp.autorenta.domain.model.Usuario;

// Patrón GRASP: Controlador (Atiende las solicitudes de inicio de sesión desde LoginFrame)
// Principios SOLID: SRP (separa la vista de login de la autenticación) y DIP (inyecta AutenticacionService)
// Autor: Chamorro Casani Oscar Gonzalo
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    public AutenticacionController(AutenticacionService autenticacionService) {
        if (autenticacionService == null) {
            throw new DatosInvalidosException("AutenticacionService no puede ser nulo.");
        }
        this.autenticacionService = autenticacionService;
    }

    // Devuelve el usuario autenticado o lanza un mensaje único sin revelar si el usuario existe
    public Usuario iniciarSesion(String nombreUsuario, String password) {
        if (nombreUsuario == null || nombreUsuario.isBlank() || password == null || password.isBlank()) {
            throw new DatosInvalidosException("Ingrese su usuario y contraseña.");
        }
        return autenticacionService.autenticar(nombreUsuario, password)
                .orElseThrow(() -> new DatosInvalidosException("Usuario o contraseña incorrectos, o cuenta inactiva."));
    }

    public Optional<Usuario> autenticar(String nombreUsuario, String password) {
        return autenticacionService.autenticar(nombreUsuario, password);
    }
}
