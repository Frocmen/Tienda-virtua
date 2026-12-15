package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import proyecto.wed.e_commerce.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Usuario> findByRolOrderByFechaRegistroDesc(String rol);

    long countByRol(String rol);
}
