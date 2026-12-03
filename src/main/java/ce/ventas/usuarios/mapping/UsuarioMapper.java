package ce.ventas.usuarios.mapping;

import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.dto.UsuarioCreateRequest;
import ce.ventas.usuarios.dto.UsuarioResponse;
import ce.ventas.usuarios.dto.UsuarioUpdateRequest;
import ce.ventas.usuarios.entities.UsuarioEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioDomain toDomain(UsuarioEntity entity);

    UsuarioEntity toEntity(UsuarioDomain domain);

    List<UsuarioDomain> toDomainList(List<UsuarioEntity> entities);

    List<UsuarioEntity> toEntityList(List<UsuarioDomain> domains);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    UsuarioDomain toDomain(UsuarioCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    UsuarioDomain toDomain(UsuarioUpdateRequest request);

    UsuarioResponse toResponse(UsuarioDomain domain);

    List<UsuarioResponse> toResponseList(List<UsuarioDomain> domains);
}
