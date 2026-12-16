package proyecto.wed.e_commerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido")
        String email,

        @Size(max = 30)
        String telefono,

        @Size(max = 250)
        String direccion,

        @Size(max = 100)
        String distrito,

        @Size(max = 100)
        String ciudad
) {
}
