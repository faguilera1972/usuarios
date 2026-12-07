package ce.ventas.usuarios.datasource;

import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.mapping.UsuarioMapper;
import ce.ventas.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    public UsuarioDomain getUsuarioByCorreoElectronico(String correoElectronico) {
        return usuarioRepository.findByCorreoElectronico(correoElectronico)
                .map(usuarioMapper::toDomain)
                .orElse(null);
    }

    public List<UsuarioDomain> buscarPorNombre(String nombre) {
        return usuarioMapper.toDomainList(
                usuarioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombre));
    }

    public boolean existsByCorreoElectronico(String correoElectronico) {
        return usuarioRepository.existsByCorreoElectronico(correoElectronico);
    }

    public boolean existsByCorreoElectronicoAndIdNot(String correoElectronico, Integer id) {
        return usuarioRepository.existsByCorreoElectronicoAndIdNot(correoElectronico, id);
    }

    public boolean existsById(Integer id) {
        return usuarioRepository.existsById(id);
    }

    public void deleteById(Integer id) {
        usuarioRepository.deleteById(id);
    }

    public UsuarioDomain save(UsuarioDomain usuario) {
        return usuarioMapper.toDomain(usuarioRepository.save(usuarioMapper.toEntity(usuario)));
    }

}
