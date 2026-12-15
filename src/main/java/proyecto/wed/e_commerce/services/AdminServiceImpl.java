package proyecto.wed.e_commerce.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.DashboardDTO;
import proyecto.wed.e_commerce.dto.PedidoResumenDTO;
import proyecto.wed.e_commerce.dto.ProductoDTO;
import proyecto.wed.e_commerce.entity.Pedido;
import proyecto.wed.e_commerce.repository.PedidoRepository;
import proyecto.wed.e_commerce.repository.ProductoRepository;
import proyecto.wed.e_commerce.repository.UsuarioRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminServiceImpl implements IAdminService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final IProductoService productoService;

    public AdminServiceImpl(PedidoRepository pedidoRepository,
                            UsuarioRepository usuarioRepository,
                            ProductoRepository productoRepository,
                            IProductoService productoService) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.productoService = productoService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardDTO dashboard() {
        Map<String, Long> porEstado = new LinkedHashMap<>();
        pedidoRepository.findAllByOrderByFechaDesc().forEach(pedido ->
                porEstado.merge(pedido.getEstado(), 1L, Long::sum));

        List<PedidoResumenDTO> ultimos = pedidoRepository.findAllByOrderByFechaDesc().stream()
                .limit(6)
                .map(this::resumen)
                .toList();

        List<ProductoDTO> stockBajo = productoRepository
                .findByActivoAndStockLessThanEqualOrderByStockAsc(1, 5).stream()
                .limit(8)
                .map(producto -> productoService.obtener(producto.getIdProducto()))
                .toList();

        return new DashboardDTO(
                pedidoRepository.totalVendido(),
                pedidoRepository.count(),
                usuarioRepository.countByRol("CLIENTE"),
                productoRepository.countByActivo(1),
                productoRepository.countByActivoAndStockLessThanEqual(1, 5),
                porEstado,
                ultimos,
                stockBajo
        );
    }

    private PedidoResumenDTO resumen(Pedido pedido) {
        return new PedidoResumenDTO(
                pedido.getIdPedido(),
                pedido.getNumero(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getCodigoSeguimiento(),
                pedido.getDetalles().stream().mapToInt(detalle -> detalle.getCantidad()).sum()
        );
    }
}
