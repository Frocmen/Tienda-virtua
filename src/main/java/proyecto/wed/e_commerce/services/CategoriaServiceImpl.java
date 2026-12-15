package proyecto.wed.e_commerce.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.CategoriaDTO;
import proyecto.wed.e_commerce.dto.CategoriaRequestDTO;
import proyecto.wed.e_commerce.entity.Categoria;
import proyecto.wed.e_commerce.exception.BadRequestException;
import proyecto.wed.e_commerce.exception.ResourceNotFoundException;
import proyecto.wed.e_commerce.repository.CategoriaRepository;
import proyecto.wed.e_commerce.repository.ProductoRepository;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CategoriaServiceImpl implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository,
                                ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaDTO> listar(boolean soloActivas) {
        List<Categoria> categorias = soloActivas
                ? categoriaRepository.findByActivoOrderByOrdenAsc(1)
                : categoriaRepository.findAllByOrderByOrdenAsc();
        return categorias.stream().map(this::convertir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaDTO obtener(Long idCategoria) {
        return convertir(buscar(idCategoria));
    }

    @Override
    @Transactional
    public CategoriaDTO crear(CategoriaRequestDTO dto) {
        String nombre = dto.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BadRequestException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setSlug(slugUnico(nombre, null));
        categoria.setDescripcion(dto.descripcion());
        categoria.setIcono(dto.icono());
        categoria.setOrden(dto.orden() == null ? 0 : dto.orden());
        categoria.setActivo(dto.activo() == null ? 1 : dto.activo());
        return convertir(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaDTO actualizar(Long idCategoria, CategoriaRequestDTO dto) {
        Categoria categoria = buscar(idCategoria);
        String nombre = dto.nombre().trim();

        categoriaRepository.findAllByOrderByOrdenAsc().stream()
                .filter(otra -> !otra.getIdCategoria().equals(idCategoria))
                .filter(otra -> otra.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .ifPresent(otra -> {
                    throw new BadRequestException("Ya existe una categoría con ese nombre");
                });

        categoria.setNombre(nombre);
        categoria.setSlug(slugUnico(nombre, idCategoria));
        categoria.setDescripcion(dto.descripcion());
        categoria.setIcono(dto.icono());
        if (dto.orden() != null) {
            categoria.setOrden(dto.orden());
        }
        if (dto.activo() != null) {
            categoria.setActivo(dto.activo());
        }
        return convertir(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaDTO cambiarActivo(Long idCategoria) {
        Categoria categoria = buscar(idCategoria);
        categoria.setActivo(Integer.valueOf(1).equals(categoria.getActivo()) ? 0 : 1);
        return convertir(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public void eliminar(Long idCategoria) {
        Categoria categoria = buscar(idCategoria);
        if (productoRepository.existsByCategoriaIdCategoria(idCategoria)) {
            throw new BadRequestException("La categoría tiene productos. Muévelos o desactívala.");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + idCategoria));
    }

    private String slugUnico(String nombre, Long idActual) {
        String base = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) {
            base = "categoria";
        }

        String candidato = base;
        int sufijo = 2;
        while (true) {
            var existente = categoriaRepository.findBySlug(candidato);
            if (existente.isEmpty() || existente.get().getIdCategoria().equals(idActual)) {
                return candidato;
            }
            candidato = base + "-" + sufijo++;
        }
    }

    private CategoriaDTO convertir(Categoria categoria) {
        long productos = productoRepository.findByCategoriaIdCategoriaAndActivo(categoria.getIdCategoria(), 1).size();
        return new CategoriaDTO(
                categoria.getIdCategoria(),
                categoria.getNombre(),
                categoria.getSlug(),
                categoria.getDescripcion(),
                categoria.getIcono(),
                categoria.getOrden(),
                categoria.getActivo(),
                productos
        );
    }
}
