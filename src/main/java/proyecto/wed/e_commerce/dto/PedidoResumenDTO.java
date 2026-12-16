package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResumenDTO(
        Long idPedido,
        String numero,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,
        String codigoSeguimiento,
        int items
) {
}
