package proyecto.wed.e_commerce.dto;

import java.time.LocalDateTime;

public record UsuarioDTO(
        Long idUsuario,
        String nombre,
        String email,
        String telefono,
        String rol,
        Integer activo,
        String direccion,
        String distrito,
        String ciudad,
        LocalDateTime fechaRegistro,
        long pedidos
) {
}
