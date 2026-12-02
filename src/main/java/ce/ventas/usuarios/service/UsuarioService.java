package ce.ventas.usuarios.service;

import ce.ventas.usuarios.domain.UsuarioDomain;

public interface UsuarioService {

    UsuarioDomain getUsuarioById(Integer id);

    UsuarioDomain crearUsuario(UsuarioDomain usuario);
}
