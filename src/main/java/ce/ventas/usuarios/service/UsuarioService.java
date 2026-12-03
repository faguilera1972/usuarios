package ce.ventas.usuarios.service;

import ce.ventas.usuarios.domain.UsuarioDomain;
import jakarta.validation.Valid;

import java.util.List;

public interface UsuarioService {

    UsuarioDomain getUsuarioById(Integer id);

    UsuarioDomain crearUsuario(@Valid UsuarioDomain usuario);

    List<UsuarioDomain> buscarPorNombre(String nombre);

    /**
     * Actualiza nombre y correo del usuario; la contraseña solo se cambia si {@code cambios.password()} no es nula.
     */
    UsuarioDomain actualizarUsuario(Integer id, UsuarioDomain cambios);

    void eliminarUsuario(Integer id);

}
