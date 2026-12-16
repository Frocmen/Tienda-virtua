package proyecto.wed.e_commerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        @Size(max = 300)
        String descripcion,

        @Size(max = 60)
        String icono,

        Integer orden,
        Integer activo
) {
}
