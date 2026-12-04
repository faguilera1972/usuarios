package ce.ventas.usuarios.service.impl;

import ce.ventas.usuarios.datasource.UsuarioDataSource;
import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.dto.LoginResponse;
import ce.ventas.usuarios.exception.CredencialesInvalidasException;
import ce.ventas.usuarios.security.JwtService;
import ce.ventas.usuarios.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioDataSource usuarioDataSource;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Hash de relleno: se compara cuando el correo no existe para que la respuesta tarde lo mismo. */
    private final String hashRelleno;

    public AuthServiceImpl(UsuarioDataSource usuarioDataSource,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.usuarioDataSource = usuarioDataSource;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashRelleno = passwordEncoder.encode("relleno-sin-uso");
    }

    @Override
    public LoginResponse login(String correoElectronico, String password) {
        UsuarioDomain usuario = usuarioDataSource.getUsuarioByCorreoElectronico(correoElectronico);
        String hash = usuario != null ? usuario.password() : hashRelleno;
        boolean coincide = passwordEncoder.matches(password, hash);
        if (usuario == null || !coincide) {
            throw new CredencialesInvalidasException();
        }
        return new LoginResponse(jwtService.generarToken(usuario), "Bearer", jwtService.duracionEnSegundos());
    }
}
