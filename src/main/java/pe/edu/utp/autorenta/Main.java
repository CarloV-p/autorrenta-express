
package pe.edu.utp.autorenta;

/**
 * @author Valdivia Paricahua Carlo Alexander
 * @author Chirme Ccolque Edwards Alex
 * @author Romero Pequeña Marlee Lucero
 * @author Burgos Huanca Luis Joseph
 * @author Chamorro Casani Oscar Gonzalo
 */

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import pe.edu.utp.autorenta.config.ConexionBD;
import pe.edu.utp.autorenta.domain.model.Usuario;
import pe.edu.utp.autorenta.persistence.dao.UsuarioDAO;
import pe.edu.utp.autorenta.persistence.dao.impl.UsuarioDAOImpl;
import pe.edu.utp.autorenta.util.HashUtil;
import pe.edu.utp.autorenta.vista.swing.LoginFrame;
import pe.edu.utp.autorenta.vista.swing.MainFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> iniciarAplicacion());
    }

    private static void iniciarAplicacion() {

        try {
            // Inicializar la base de datos.
            ConexionBD conexion = new ConexionBD();
            conexion.inicializarEsquema();

            // Preparar el acceso a usuarios.
            UsuarioDAO usuarioDAO = new UsuarioDAOImpl(conexion);

            // Mostrar la ventana de inicio de sesión.
            mostrarLogin(usuarioDAO);

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar AutoRenta Express:\n"
                    + ex.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Muestra el login y conecta el botón Ingresar.
    public static void mostrarLogin(UsuarioDAO usuarioDAO) {

        LoginFrame login = new LoginFrame();

        login.getBtnIngresar().addActionListener(e -> {

            String nombreUsuario = login.obtenerUsuario();
            String contrasena = login.obtenerContrasena();

            // Validar campos vacíos.
            if (nombreUsuario.isBlank() || contrasena.isBlank()) {

                login.mostrarMensaje(
                        "Ingrese su usuario y contraseña.",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try {

                // Buscar el usuario en la base de datos.
                Usuario usuario = usuarioDAO
                        .buscarPorNombreUsuario(nombreUsuario)
                        .orElse(null);

                if (usuario == null) {

                    login.mostrarMensaje(
                            "El usuario ingresado no existe.",
                            JOptionPane.ERROR_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                // Comprobar si la cuenta está activa.
                if (!usuario.isActivo()) {

                    login.mostrarMensaje(
                            "Su cuenta está desactivada. Contacte al administrador.",
                            JOptionPane.WARNING_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                // Verificar la contraseña mediante SHA-256.
                String hashIngresado = HashUtil.sha256(contrasena);

                if (!hashIngresado.equals(usuario.getPasswordHash())) {

                    login.mostrarMensaje(
                            "La contraseña es incorrecta.",
                            JOptionPane.ERROR_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                // Verificar que el usuario tenga un rol asignado.
                if (usuario.getRol() == null) {

                    login.mostrarMensaje(
                            "El usuario no tiene un rol asignado.",
                            JOptionPane.ERROR_MESSAGE
                    );

                    login.limpiarCampos();
                    return;
                }

                // Abrir la ventana principal enviando el nombre y el rol.
                MainFrame ventana = new MainFrame(
                        usuario.getNombreUsuario(),
                        usuario.getRol(),
                        () -> mostrarLogin(usuarioDAO)
                );

                ventana.setVisible(true);

                // Cerrar la ventana de login.
                login.dispose();

            } catch (RuntimeException ex) {

                login.mostrarMensaje(
                        "Error al validar el acceso: " + ex.getMessage(),
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        login.setVisible(true);
    }
}
