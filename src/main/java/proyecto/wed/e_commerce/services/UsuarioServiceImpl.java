package proyecto.wed.e_commerce.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.CambioContrasenaDTO;
import proyecto.wed.e_commerce.dto.PerfilRequestDTO;
import proyecto.wed.e_commerce.dto.UsuarioDTO;
import proyecto.wed.e_commerce.entity.Usuario;
import proyecto.wed.e_commerce.exception.BadRequestException;
import proyecto.wed.e_commerce.exception.ResourceNotFoundException;
import proyecto.wed.e_commerce.repository.PedidoRepository;
import proyecto.wed.e_commerce.repository.UsuarioRepository;

import java.util.List;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              PedidoRepository pedidoRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO obtener(Long idUsuario) {
        return convertir(buscar(idUsuario));
    }

    @Override
    @Transactional
    public UsuarioDTO actualizarPerfil(Long idUsuario, PerfilRequestDTO dto) {
        Usuario usuario = buscar(idUsuario);
        String email = dto.email().trim().toLowerCase();

        usuarioRepository.findByEmail(email)
                .filter(otro -> !otro.getIdUsuario().equals(idUsuario))
                .ifPresent(otro -> {
                    throw new BadRequestException("Ese email ya lo usa otra cuenta");
                });

        usuario.setNombre(dto.nombre().trim());
        usuario.setEmail(email);
        usuario.setTelefono(dto.telefono());
        usuario.setDireccion(dto.direccion());
        usuario.setDistrito(dto.distrito());
        usuario.setCiudad(dto.ciudad());
        return convertir(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void cambiarContrasena(Long idUsuario, CambioContrasenaDTO dto) {
        Usuario usuario = buscar(idUsuario);
        if (!passwordEncoder.matches(dto.contrasenaActual(), usuario.getContrasena())) {
            throw new BadRequestException("La contraseña actual no coincide");
        }
        usuario.setContrasena(passwordEncoder.encode(dto.contrasenaNueva()));
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarClientes(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        return usuarioRepository.findAll().stream()
                .filter(usuario -> filtro.isEmpty()
                        || usuario.getNombre().toLowerCase().contains(filtro)
                        || usuario.getEmail().toLowerCase().contains(filtro))
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional
    public UsuarioDTO cambiarActivo(Long idUsuario) {
        Usuario usuario = buscar(idUsuario);
        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            throw new BadRequestException("No se puede desactivar a un administrador");
        }
        usuario.setActivo(Integer.valueOf(1).equals(usuario.getActivo()) ? 0 : 1);
        return convertir(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioDTO cambiarRol(Long idUsuario) {
        Usuario usuario = buscar(idUsuario);
        usuario.setRol("ADMIN".equalsIgnoreCase(usuario.getRol()) ? "CLIENTE" : "ADMIN");
        return convertir(usuarioRepository.save(usuario));
    }

    private Usuario buscar(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + idUsuario));
    }

    private UsuarioDTO convertir(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol(),
                usuario.getActivo(),
                usuario.getDireccion(),
                usuario.getDistrito(),
                usuario.getCiudad(),
                usuario.getFechaRegistro(),
                pedidoRepository.countByUsuarioIdUsuario(usuario.getIdUsuario())
        );
    }
}
