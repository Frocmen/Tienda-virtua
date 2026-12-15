package proyecto.wed.e_commerce.services;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import proyecto.wed.e_commerce.dto.ProductoDTO;
import proyecto.wed.e_commerce.dto.ProductoRequestDTO;
import proyecto.wed.e_commerce.entity.Categoria;
import proyecto.wed.e_commerce.entity.Producto;
import proyecto.wed.e_commerce.exception.BadRequestException;
import proyecto.wed.e_commerce.exception.ResourceNotFoundException;
import proyecto.wed.e_commerce.repository.CategoriaRepository;
import proyecto.wed.e_commerce.repository.ProductoRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductoServiceImpl implements IProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final IFileStorageService fileStorageService;

    public ProductoServiceImpl(ProductoRepository productoRepository,
                               CategoriaRepository categoriaRepository,
                               IFileStorageService fileStorageService) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> buscar(Long idCategoria, String texto, String marca,
                                    BigDecimal precioMin, BigDecimal precioMax,
                                    boolean soloDestacados, int pagina, int tamanio, String orden) {
        Specification<Producto> spec = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            condiciones.add(cb.equal(root.get("activo"), 1));

            if (idCategoria != null) {
                condiciones.add(cb.equal(root.get("categoria").get("idCategoria"), idCategoria));
            }
            if (texto != null && !texto.isBlank()) {
                String patron = "%" + texto.trim().toLowerCase() + "%";
                condiciones.add(cb.or(
                        cb.like(cb.lower(root.get("nombre")), patron),
                        cb.like(cb.lower(cb.coalesce(root.get("descripcion"), "")), patron),
                        cb.like(cb.lower(cb.coalesce(root.get("marca"), "")), patron)
                ));
            }
            if (marca != null && !marca.isBlank()) {
                condiciones.add(cb.equal(cb.lower(root.get("marca")), marca.trim().toLowerCase()));
            }
            if (precioMin != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("precio"), precioMin));
            }
            if (precioMax != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.get("precio"), precioMax));
            }
            if (soloDestacados) {
                condiciones.add(cb.equal(root.get("destacado"), 1));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };

        Sort sort = switch (orden == null ? "" : orden) {
            case "precio-asc" -> Sort.by("precio").ascending();
            case "precio-desc" -> Sort.by("precio").descending();
            case "nombre" -> Sort.by("nombre").ascending();
            case "antiguos" -> Sort.by("fechaCreacion").ascending();
            default -> Sort.by("fechaCreacion").descending();
        };

        int numeroPagina = Math.max(0, pagina);
        int tamano = Math.min(Math.max(1, tamanio), 60);

        return productoRepository.findAll(spec, PageRequest.of(numeroPagina, tamano, sort))
                .map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO obtener(Long idProducto) {
        return convertir(buscarEntidad(idProducto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> destacados() {
        return productoRepository.findByDestacadoAndActivoOrderByFechaCreacionDesc(1, 1).stream()
                .limit(8)
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> masRecientes() {
        return productoRepository.findByActivoOrderByFechaCreacionDesc(1).stream()
                .limit(8)
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> rangoPrecios() {
        List<BigDecimal> precios = productoRepository.findByActivoOrderByFechaCreacionDesc(1).stream()
                .map(Producto::getPrecio)
                .sorted(Comparator.naturalOrder())
                .toList();

        Map<String, BigDecimal> rango = new LinkedHashMap<>();
        rango.put("min", precios.isEmpty() ? BigDecimal.ZERO : precios.get(0));
        rango.put("max", precios.isEmpty() ? BigDecimal.ZERO : precios.get(precios.size() - 1));
        return rango;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> marcas() {
        return productoRepository.findByActivoOrderByFechaCreacionDesc(1).stream()
                .map(Producto::getMarca)
                .filter(marca -> marca != null && !marca.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    @Transactional
    public ProductoDTO crear(ProductoRequestDTO dto) {
        String nombre = dto.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BadRequestException("Ya existe un producto con ese nombre");
        }

        Producto producto = new Producto();
        aplicar(producto, dto);
        producto.setActivo(dto.activo() == null ? 1 : dto.activo());
        producto.setDestacado(dto.destacado() == null ? 0 : dto.destacado());
        return convertir(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public ProductoDTO actualizar(Long idProducto, ProductoRequestDTO dto) {
        Producto producto = buscarEntidad(idProducto);
        String nombre = dto.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCaseAndIdProductoNot(nombre, idProducto)) {
            throw new BadRequestException("Ya existe un producto con ese nombre");
        }

        aplicar(producto, dto);
        if (dto.activo() != null) {
            producto.setActivo(dto.activo());
        }
        if (dto.destacado() != null) {
            producto.setDestacado(dto.destacado());
        }
        return convertir(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public ProductoDTO cambiarActivo(Long idProducto) {
        Producto producto = buscarEntidad(idProducto);
        producto.setActivo(Integer.valueOf(1).equals(producto.getActivo()) ? 0 : 1);
        return convertir(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public ProductoDTO cambiarDestacado(Long idProducto) {
        Producto producto = buscarEntidad(idProducto);
        producto.setDestacado(Integer.valueOf(1).equals(producto.getDestacado()) ? 0 : 1);
        return convertir(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public String subirImagen(Long idProducto, MultipartFile file) throws IOException {
        Producto producto = buscarEntidad(idProducto);
        String imagenUrl = fileStorageService.guardarImagen(file, "productos");
        String anterior = producto.getImagenUrl();

        producto.setImagenUrl(imagenUrl);
        productoRepository.save(producto);

        if (anterior != null && !anterior.isBlank()) {
            try {
                fileStorageService.eliminarImagen(anterior);
            } catch (IOException ignored) {
            }
        }
        return imagenUrl;
    }

    @Override
    @Transactional
    public void eliminar(Long idProducto) {
        Producto producto = buscarEntidad(idProducto);
        producto.setActivo(0);
        productoRepository.save(producto);
    }

    private void aplicar(Producto producto, ProductoRequestDTO dto) {
        producto.setNombre(dto.nombre().trim());
        producto.setDescripcion(dto.descripcion());
        producto.setMarca(dto.marca());
        producto.setPrecio(dto.precio());
        producto.setPrecioAnterior(dto.precioAnterior());
        producto.setImagenUrl(dto.imagenUrl());
        producto.setStock(dto.stock() == null ? 0 : dto.stock());

        if (dto.idCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + dto.idCategoria()));
            producto.setCategoria(categoria);
        } else {
            producto.setCategoria(null);
        }
    }

    private Producto buscarEntidad(Long idProducto) {
        return productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + idProducto));
    }

    private ProductoDTO convertir(Producto producto) {
        return new ProductoDTO(
                producto.getIdProducto(),
                producto.getCategoria() == null ? null : producto.getCategoria().getIdCategoria(),
                producto.getCategoria() == null ? null : producto.getCategoria().getNombre(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getMarca(),
                producto.getPrecio(),
                producto.getPrecioAnterior(),
                producto.getImagenUrl(),
                producto.getStock(),
                producto.getDestacado(),
                producto.getActivo(),
                producto.getFechaCreacion()
        );
    }
}
