package proyecto.wed.e_commerce.dto;

public record CategoriaDTO(
        Long idCategoria,
        String nombre,
        String slug,
        String descripcion,
        String icono,
        Integer orden,
        Integer activo,
        long productos
) {
}
