package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import proyecto.wed.e_commerce.entity.Producto;

import java.math.BigDecimal;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    List<Producto> findByActivoOrderByFechaCreacionDesc(Integer activo);

    List<Producto> findByDestacadoAndActivoOrderByFechaCreacionDesc(Integer destacado, Integer activo);

    List<Producto> findByCategoriaIdCategoriaAndActivo(Long idCategoria, Integer activo);

    List<Producto> findTop8ByActivoAndStockGreaterThanOrderByFechaCreacionDesc(Integer activo, Integer stock);

    long countByActivo(Integer activo);

    long countByActivoAndStockLessThanEqual(Integer activo, Integer stock);

    List<Producto> findByActivoAndStockLessThanEqualOrderByStockAsc(Integer activo, Integer stock);

    boolean existsByCategoriaIdCategoria(Long idCategoria);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdProductoNot(String nombre, Long idProducto);

    Long countByPrecioBetweenAndActivo(BigDecimal min, BigDecimal max, Integer activo);
}
