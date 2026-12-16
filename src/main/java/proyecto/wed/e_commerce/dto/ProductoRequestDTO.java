package proyecto.wed.e_commerce.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 180)
        String nombre,

        @Size(max = 1000)
        String descripcion,

        @Size(max = 100)
        String marca,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
        BigDecimal precio,

        @DecimalMin(value = "0.01", message = "El precio anterior debe ser mayor a cero")
        BigDecimal precioAnterior,

        @Size(max = 500)
        String imagenUrl,

        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        Integer destacado,
        Integer activo,
        Long idCategoria
) {
}
