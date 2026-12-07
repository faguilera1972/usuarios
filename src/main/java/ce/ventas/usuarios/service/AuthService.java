package ce.ventas.usuarios.service;

import ce.ventas.usuarios.dto.LoginResponse;

public interface AuthService {

    /**
     * Valida las credenciales y emite un token. Lanza CredencialesInvalidasException si no coinciden.
     */
    LoginResponse login(String correoElectronico, String password);
}
