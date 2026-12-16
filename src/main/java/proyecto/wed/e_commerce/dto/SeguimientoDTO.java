package proyecto.wed.e_commerce.dto;

import java.time.LocalDateTime;

public record SeguimientoDTO(
        String estado,
        String descripcion,
        LocalDateTime fecha
) {
}
