package ce.ventas.usuarios.dto;

import java.time.Instant;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String correoElectronico,
        Instant fechaRegistro) {
}
