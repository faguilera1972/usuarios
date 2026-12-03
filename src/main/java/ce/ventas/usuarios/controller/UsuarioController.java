package ce.ventas.usuarios.controller;

import ce.ventas.usuarios.domain.UsuarioDomain;
import ce.ventas.usuarios.dto.UsuarioCreateRequest;
import ce.ventas.usuarios.dto.UsuarioResponse;
import ce.ventas.usuarios.mapping.UsuarioMapper;
import ce.ventas.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    @GetMapping("/usuarios/{id}")
    public UsuarioResponse getUsuarioById(@PathVariable Integer id) {
        return usuarioMapper.toResponse(usuarioService.getUsuarioById(id));
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> buscarPorNombre(@RequestParam @NotBlank String nombre) {
        return usuarioMapper.toResponseList(usuarioService.buscarPorNombre(nombre));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> crearUsuario(@Valid @RequestBody UsuarioCreateRequest request) {
        UsuarioDomain creado = usuarioService.crearUsuario(usuarioMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(usuarioMapper.toResponse(creado));
    }

}
