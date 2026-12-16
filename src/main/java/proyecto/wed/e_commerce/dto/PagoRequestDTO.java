package proyecto.wed.e_commerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PagoRequestDTO(
        @NotNull(message = "Falta el pedido")
        Long idPedido,

        @NotBlank(message = "El número de tarjeta es obligatorio")
        @Size(min = 13, max = 19, message = "El número de tarjeta no es válido")
        String numeroTarjeta,

        @NotBlank(message = "El titular es obligatorio")
        String titular,

        @NotBlank(message = "La fecha de vencimiento es obligatoria")
        String vencimiento,

        @NotBlank(message = "El CVV es obligatorio")
        @Size(min = 3, max = 4, message = "El CVV no es válido")
        String cvv
) {
}
