package proyecto.wed.e_commerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoDTO(
        Long idProducto,
        Long idCategoria,
        String categoria,
        String nombre,
        String descripcion,
        String marca,
        BigDecimal precio,
        BigDecimal precioAnterior,
        String imagenUrl,
        Integer stock,
        Integer destacado,
        Integer activo,
        LocalDateTime fechaCreacion
) {
}
