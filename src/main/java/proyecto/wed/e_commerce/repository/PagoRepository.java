package proyecto.wed.e_commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import proyecto.wed.e_commerce.entity.Pago;

import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByPedidoIdPedidoOrderByFechaDesc(Long idPedido);

    Optional<Pago> findByReferencia(String referencia);

    boolean existsByPedidoIdPedido(Long idPedido);
}
