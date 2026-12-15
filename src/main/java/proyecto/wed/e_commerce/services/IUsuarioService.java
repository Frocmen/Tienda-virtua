package proyecto.wed.e_commerce.services;

import proyecto.wed.e_commerce.dto.CambioContrasenaDTO;
import proyecto.wed.e_commerce.dto.PerfilRequestDTO;
import proyecto.wed.e_commerce.dto.UsuarioDTO;

import java.util.List;

public interface IUsuarioService {

    UsuarioDTO obtener(Long idUsuario);

    UsuarioDTO actualizarPerfil(Long idUsuario, PerfilRequestDTO dto);

    void cambiarContrasena(Long idUsuario, CambioContrasenaDTO dto);

    List<UsuarioDTO> listarClientes(String texto);

    UsuarioDTO cambiarActivo(Long idUsuario);

    UsuarioDTO cambiarRol(Long idUsuario);
}
