package ce.ventas.usuarios.service.impl;

import ce.ventas.usuarios.datasource.UsuarioDataSource;
import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.exception.UsuarioNotFoundException;
import ce.ventas.usuarios.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDataSource usuarioDataSource;

    @Override
    public UsuarioDomain getUsuarioById(Integer id) {
        UsuarioDomain usuario = usuarioDataSource.getUsuarioById(id);
        if (usuario == null) {
            throw new UsuarioNotFoundException(id);
        }
        return usuario;
    }
}
