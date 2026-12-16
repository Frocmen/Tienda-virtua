package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoDTO(
        Long idPedido,
        String numero,
        LocalDateTime fecha,
        String estado,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal envio,
        BigDecimal total,
        String metodoPago,
        String direccionEnvio,
        String distrito,
        String ciudad,
        String telefonoContacto,
        String observacion,
        String codigoSeguimiento,
        Long idUsuario,
        String clienteNombre,
        String clienteEmail,
        List<DetallePedidoDTO> detalles,
        List<SeguimientoDTO> seguimiento
) {
}
