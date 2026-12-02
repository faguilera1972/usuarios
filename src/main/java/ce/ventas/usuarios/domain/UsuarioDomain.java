package ce.ventas.usuarios.domain;

import lombok.Builder;

import java.time.Instant;

@Builder
public record UsuarioDomain(
        Integer id,
        String nombre,
        String correoElectronico,
        String password,
        Instant fechaRegistro) {
}
