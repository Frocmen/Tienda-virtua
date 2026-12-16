package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyecto.wed.e_commerce.dto.AuthResponseDTO;
import proyecto.wed.e_commerce.dto.LoginDTO;
import proyecto.wed.e_commerce.dto.RegistroDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.security.JwtService;
import proyecto.wed.e_commerce.services.IAuthService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final IAuthService authService;
    private final JwtService jwtService;

    public AuthController(IAuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegistroDTO dto) {
        return ResponseEntity.ok(authService.registrar(dto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/check")
    public ResponseEntity<AuthResponseDTO> check(HttpServletRequest request) {
        Long usuarioId = IdentidadActual.idUsuario(request);
        if (usuarioId == null) {
            return ResponseEntity.ok(AuthResponseDTO.error("No hay sesión activa"));
        }

        String token = IdentidadActual.token(request);
        return ResponseEntity.ok(new AuthResponseDTO(
                true,
                "Sesión activa",
                IdentidadActual.rol(request),
                usuarioId,
                IdentidadActual.nombre(request),
                jwtService.extractUsername(token),
                token,
                jwtService.segundosRestantes(token)
        ));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/renovar")
    public ResponseEntity<AuthResponseDTO> renovar(HttpServletRequest request) {
        String token = IdentidadActual.token(request);
        Long usuarioId = IdentidadActual.idUsuario(request);

        if (token == null || usuarioId == null || !jwtService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(AuthResponseDTO.error("La sesión ya expiró, ingresa de nuevo"));
        }

        return ResponseEntity.ok(new AuthResponseDTO(
                true,
                "Sesión renovada",
                IdentidadActual.rol(request),
                usuarioId,
                IdentidadActual.nombre(request),
                jwtService.extractUsername(token),
                jwtService.renovarToken(token),
                jwtService.expiracionEnSegundos()
        ));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public ResponseEntity<AuthResponseDTO> logout() {
        return ResponseEntity.ok(new AuthResponseDTO(
                true, "Sesión cerrada correctamente", null, null, null, null, null, 0L));
    }
}
