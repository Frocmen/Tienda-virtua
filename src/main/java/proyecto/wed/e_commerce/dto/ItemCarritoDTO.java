package proyecto.wed.e_commerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemCarritoDTO(
        @NotNull(message = "Falta el producto")
        Long idProducto,

        @NotNull(message = "Falta la cantidad")
        @Min(value = 1, message = "La cantidad mínima es 1")
        Integer cantidad
) {
}
