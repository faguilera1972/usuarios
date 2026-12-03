package ce.ventas.usuarios.service.impl;

import ce.ventas.usuarios.datasource.UsuarioDataSource;
import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.exception.CorreoDuplicadoException;
import ce.ventas.usuarios.exception.UsuarioNotFoundException;
import ce.ventas.usuarios.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDataSource usuarioDataSource;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuarioDomain getUsuarioById(Integer id) {
        UsuarioDomain usuario = usuarioDataSource.getUsuarioById(id);
        if (usuario == null) {
            throw new UsuarioNotFoundException(id);
        }
        return usuario;
    }

    @Override
    public List<UsuarioDomain> buscarPorNombre(String nombre) {
        return usuarioDataSource.buscarPorNombre(nombre.trim());
    }

    @Override
    public UsuarioDomain crearUsuario(UsuarioDomain usuario) {
        if (usuarioDataSource.existsByCorreoElectronico(usuario.correoElectronico())) {
            throw new CorreoDuplicadoException(usuario.correoElectronico());
        }
        UsuarioDomain nuevo = UsuarioDomain.builder()
                .nombre(usuario.nombre())
                .correoElectronico(usuario.correoElectronico())
                .password(passwordEncoder.encode(usuario.password()))
                .fechaRegistro(Instant.now())
                .build();
        return usuarioDataSource.save(nuevo);
    }

}
