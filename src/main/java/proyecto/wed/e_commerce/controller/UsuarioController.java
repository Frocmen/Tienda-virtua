package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyecto.wed.e_commerce.dto.CambioContrasenaDTO;
import proyecto.wed.e_commerce.dto.PerfilRequestDTO;
import proyecto.wed.e_commerce.dto.UsuarioDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.IUsuarioService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/perfil")
    public ResponseEntity<UsuarioDTO> perfil(HttpServletRequest request) {
        return ResponseEntity.ok(usuarioService.obtener(IdentidadActual.exigirUsuario(request)));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/perfil")
    public ResponseEntity<UsuarioDTO> actualizarPerfil(@Valid @RequestBody PerfilRequestDTO dto,
                                                     HttpServletRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(IdentidadActual.exigirUsuario(request), dto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/contrasena")
    public ResponseEntity<Map<String, String>> cambiarContrasena(@Valid @RequestBody CambioContrasenaDTO dto,
                                                               HttpServletRequest request) {
        usuarioService.cambiarContrasena(IdentidadActual.exigirUsuario(request), dto);
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada"));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar(@RequestParam(required = false) String texto,
                                                  HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(usuarioService.listarClientes(texto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/activo")
    public ResponseEntity<UsuarioDTO> cambiarActivo(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(usuarioService.cambiarActivo(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioDTO> cambiarRol(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(usuarioService.cambiarRol(id));
    }
}
