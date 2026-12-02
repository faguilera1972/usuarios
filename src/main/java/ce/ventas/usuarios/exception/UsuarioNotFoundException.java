package ce.ventas.usuarios.exception;

public class UsuarioNotFoundException extends RuntimeException {

    public UsuarioNotFoundException(Integer id) {
        super("Usuario no encontrado con id " + id);
    }
}
