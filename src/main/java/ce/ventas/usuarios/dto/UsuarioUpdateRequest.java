package ce.ventas.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para actualizar un usuario. La contraseña es opcional: si no se envía, se conserva la actual.
 */
public record UsuarioUpdateRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email @Size(max = 100) String correoElectronico,
        @Size(min = 4, max = 72) String password) {
}
