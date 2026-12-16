package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoDTO(
        Long idPago,
        String referencia,
        BigDecimal monto,
        String metodo,
        String estado,
        String marcaTarjeta,
        String ultimos4,
        String mensaje,
        LocalDateTime fecha
) {
}
