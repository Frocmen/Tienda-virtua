package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import proyecto.wed.e_commerce.entity.SeguimientoPedido;

import java.util.List;

public interface SeguimientoPedidoRepository extends JpaRepository<SeguimientoPedido, Long> {

    List<SeguimientoPedido> findByPedidoIdPedidoOrderByFechaAsc(Long idPedido);
}
