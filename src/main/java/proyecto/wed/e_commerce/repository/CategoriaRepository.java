package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import proyecto.wed.e_commerce.entity.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByActivoOrderByOrdenAsc(Integer activo);

    List<Categoria> findAllByOrderByOrdenAsc();

    Optional<Categoria> findBySlug(String slug);

    boolean existsByNombreIgnoreCase(String nombre);
}
