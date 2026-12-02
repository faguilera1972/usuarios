package ce.ventas.usuarios.mapping;

import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.entities.UsuarioEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioDomain toDomain(UsuarioEntity entity);

    UsuarioEntity toEntity(UsuarioDomain domain);

    List<UsuarioDomain> toDomainList(List<UsuarioEntity> entities);

    List<UsuarioEntity> toEntityList(List<UsuarioDomain> domains);
}
