package ce.ventas.usuarios.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos) {
}
