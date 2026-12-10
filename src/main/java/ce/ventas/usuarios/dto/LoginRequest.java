package ce.ventas.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El correo electrónico no puede estar vacío")
        @Email(message = "El correo electrónico no es válido")
        String correoElectronico,
        @NotBlank(message = "La contraseña no puede estar vacía")
        String password) {
}
