package ce.ventas.usuarios.service;

import ce.ventas.usuarios.domain.UsuarioDomain;
import jakarta.validation.Valid;

public interface UsuarioService {

    UsuarioDomain getUsuarioById(Integer id);

    UsuarioDomain crearUsuario(@Valid UsuarioDomain usuario);
}
