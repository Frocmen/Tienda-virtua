package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import proyecto.wed.e_commerce.entity.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioIdUsuarioOrderByFechaDesc(Long idUsuario);

    Optional<Pedido> findByNumero(String numero);

    Optional<Pedido> findByCodigoSeguimientoIgnoreCase(String codigoSeguimiento);

    List<Pedido> findAllByOrderByFechaDesc();

    List<Pedido> findByEstadoOrderByFechaDesc(String estado);

    List<Pedido> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    long countByEstado(String estado);

    long countByUsuarioIdUsuario(Long idUsuario);

    @Query("select coalesce(sum(p.total), 0) from Pedido p where p.estado <> 'CANCELADO'")
    BigDecimal totalVendido();

    @Query("select coalesce(sum(p.total), 0) from Pedido p where p.estado <> 'CANCELADO' and p.fecha >= :desde")
    BigDecimal totalVendidoDesde(@Param("desde") LocalDateTime desde);

    @Query("select coalesce(sum(p.total), 0) from Pedido p where p.estado <> 'CANCELADO' and p.usuario.idUsuario = :idUsuario")
    BigDecimal totalVendidoPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("""
            select p from Pedido p
            where (:estado is null or p.estado = :estado)
              and (:texto is null
                   or lower(p.numero) like lower(concat('%', :texto, '%'))
                   or lower(p.usuario.nombre) like lower(concat('%', :texto, '%'))
                   or lower(p.usuario.email) like lower(concat('%', :texto, '%')))
            order by p.fecha desc
            """)
    List<Pedido> buscar(@Param("estado") String estado, @Param("texto") String texto);
}
