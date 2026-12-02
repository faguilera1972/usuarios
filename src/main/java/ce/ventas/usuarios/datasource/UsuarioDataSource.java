package ce.ventas.usuarios.datasource;

import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.mapping.UsuarioMapper;
import ce.ventas.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UsuarioDataSource {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioDomain getUsuarioById(Integer id) {
        return usuarioRepository.findById(id)
                .map(usuarioMapper::toDomain)
                .orElse(null);
    }

}
