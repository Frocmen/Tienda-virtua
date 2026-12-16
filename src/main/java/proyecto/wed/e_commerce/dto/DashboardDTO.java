package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardDTO(
        BigDecimal ventasTotales,
        long pedidosTotales,
        long clientesTotales,
        long productosActivos,
        long productosBajoStock,
        Map<String, Long> pedidosPorEstado,
        List<PedidoResumenDTO> ultimosPedidos,
        List<ProductoDTO> stockBajo
) {
}
