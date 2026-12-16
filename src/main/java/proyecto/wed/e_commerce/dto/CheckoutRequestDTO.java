package proyecto.wed.e_commerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CheckoutRequestDTO(
        @NotEmpty(message = "El carrito está vacío")
        List<@Valid ItemCarritoDTO> items,

        @NotBlank(message = "La dirección de envío es obligatoria")
        @Size(max = 250)
        String direccionEnvio,

        @Size(max = 100)
        String distrito,

        @Size(max = 100)
        String ciudad,

        @Size(max = 30)
        String telefonoContacto,

        @Size(max = 500)
        String observacion,

        @Size(max = 40)
        String metodoPago
) {
}
