package proyecto.wed.e_commerce.dto;

public record AuthResponseDTO(
        boolean success,
        String message,
        String rol,
        Long usuarioId,
        String nombre,
        String email,
        String token,
        Long expiraEnSegundos
) {
    public static AuthResponseDTO error(String mensaje) {
        return new AuthResponseDTO(false, mensaje, null, null, null, null, null, 0L);
    }
}
