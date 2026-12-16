package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;

public record DetallePedidoDTO(
        Long idDetalle,
        Long idProducto,
        String nombreProducto,
        String imagenUrl,
        BigDecimal precioUnitario,
        Integer cantidad,
        BigDecimal subtotal
) {
}
