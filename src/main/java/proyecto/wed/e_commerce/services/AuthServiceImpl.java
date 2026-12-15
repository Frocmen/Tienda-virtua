package proyecto.wed.e_commerce.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.AuthResponseDTO;
import proyecto.wed.e_commerce.dto.LoginDTO;
import proyecto.wed.e_commerce.dto.RegistroDTO;
import proyecto.wed.e_commerce.entity.Usuario;
import proyecto.wed.e_commerce.repository.UsuarioRepository;
import proyecto.wed.e_commerce.security.JwtService;

@Service
public class AuthServiceImpl implements IAuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponseDTO login(LoginDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.email().trim().toLowerCase()).orElse(null);
        if (usuario == null || !passwordEncoder.matches(dto.contrasena(), usuario.getContrasena())) {
            return AuthResponseDTO.error("Email o contraseña incorrectos");
        }
        if (Integer.valueOf(0).equals(usuario.getActivo())) {
            return AuthResponseDTO.error("La cuenta está desactivada");
        }

        String token = jwtService.generateToken(usuario);
        return new AuthResponseDTO(
                true,
                "Inicio de sesión exitoso",
                usuario.getRol(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                token,
                jwtService.expiracionEnSegundos()
        );
    }

    @Override
    @Transactional
    public AuthResponseDTO registrar(RegistroDTO dto) {
        String email = dto.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            return AuthResponseDTO.error("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(dto.nombre().trim());
        usuario.setEmail(email);
        usuario.setTelefono(dto.telefono());
        usuario.setContrasena(passwordEncoder.encode(dto.contrasena()));
        usuario.setRol("CLIENTE");
        usuario.setActivo(1);
        usuario.setDireccion(dto.direccion());
        usuario.setDistrito(dto.distrito());
        usuario.setCiudad(dto.ciudad());
        usuarioRepository.save(usuario);

        return new AuthResponseDTO(
                true,
                "Registro exitoso. Ya puedes iniciar sesión.",
                usuario.getRol(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                null,
                null
        );
    }
}
