package proyecto.wed.e_commerce.services;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import proyecto.wed.e_commerce.dto.ProductoDTO;
import proyecto.wed.e_commerce.dto.ProductoRequestDTO;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IProductoService {

    Page<ProductoDTO> buscar(Long idCategoria, String texto, String marca,
                             BigDecimal precioMin, BigDecimal precioMax,
                             boolean soloDestacados, int pagina, int tamanio, String orden);

    ProductoDTO obtener(Long idProducto);

    List<ProductoDTO> destacados();

    List<ProductoDTO> masRecientes();

    Map<String, BigDecimal> rangoPrecios();

    List<String> marcas();

    ProductoDTO crear(ProductoRequestDTO dto);

    ProductoDTO actualizar(Long idProducto, ProductoRequestDTO dto);

    ProductoDTO cambiarActivo(Long idProducto);

    ProductoDTO cambiarDestacado(Long idProducto);

    String subirImagen(Long idProducto, MultipartFile file) throws IOException;

    void eliminar(Long idProducto);
}
