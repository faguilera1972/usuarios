package ce.ventas.usuarios.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.time.Instant;

@Builder
public record UsuarioDomain(
        Integer id,
        @NotBlank(message = "el nombre no debe estar vacío")
        String nombre,
        @NotBlank(message = "el correo electrónico no debe estar vacío")
        @Email(message = "el correo electrónico no tiene un formato válido")
        String correoElectronico,
        @NotBlank(message = "la contraseña no debe estar vacía")
        String password,
        Instant fechaRegistro) {
}
