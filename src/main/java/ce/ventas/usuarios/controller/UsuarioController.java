package ce.ventas.usuarios.controller;


import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/usuarios/{id}")
    public UsuarioDomain getUsuarioById(@PathVariable Integer id) {
        return usuarioService.getUsuarioById(id);
    }



}
