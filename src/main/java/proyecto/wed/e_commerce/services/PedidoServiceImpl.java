package proyecto.wed.e_commerce.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.*;
import proyecto.wed.e_commerce.entity.*;
import proyecto.wed.e_commerce.exception.BadRequestException;
import proyecto.wed.e_commerce.exception.ResourceNotFoundException;
import proyecto.wed.e_commerce.repository.PedidoRepository;
import proyecto.wed.e_commerce.repository.ProductoRepository;
import proyecto.wed.e_commerce.repository.SeguimientoPedidoRepository;
import proyecto.wed.e_commerce.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PedidoServiceImpl implements IPedidoService {

    public static final Set<String> ESTADOS = Set.of(
            "PENDIENTE_PAGO", "PAGADO", "EN_PREPARACION", "ENVIADO", "ENTREGADO", "CANCELADO");

    private static final Map<String, String> DESCRIPCIONES = Map.of(
            "PENDIENTE_PAGO", "Pedido creado. Esperando el pago.",
            "PAGADO", "Pago aprobado. Preparamos tu pedido.",
            "EN_PREPARACION", "Tu pedido está en preparación.",
            "ENVIADO", "Tu pedido salió del almacén.",
            "ENTREGADO", "Pedido entregado. ¡Gracias por tu compra!",
            "CANCELADO", "Pedido cancelado."
    );

    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            "PENDIENTE_PAGO", Set.of("PAGADO", "CANCELADO"),
            "PAGADO", Set.of("EN_PREPARACION", "CANCELADO"),
            "EN_PREPARACION", Set.of("ENVIADO", "CANCELADO"),
            "ENVIADO", Set.of("ENTREGADO"),
            "ENTREGADO", Set.of(),
            "CANCELADO", Set.of()
    );

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SeguimientoPedidoRepository seguimientoRepository;

    @Value("${tienda.pagos.igv:0.18}")
    private BigDecimal igv;

    @Value("${tienda.pagos.envio-gratis-desde:150}")
    private BigDecimal envioGratisDesde;

    @Value("${tienda.pagos.costo-envio:12}")
    private BigDecimal costoEnvio;

    public PedidoServiceImpl(PedidoRepository pedidoRepository,
                             ProductoRepository productoRepository,
                             UsuarioRepository usuarioRepository,
                             SeguimientoPedidoRepository seguimientoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.seguimientoRepository = seguimientoRepository;
    }

    @Override
    @Transactional
    public PedidoDTO crear(Long idUsuario, CheckoutRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemCarritoDTO item : dto.items()) {
            cantidades.merge(item.idProducto(), item.cantidad(), Integer::sum);
        }
        if (cantidades.isEmpty()) {
            throw new BadRequestException("El carrito está vacío");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado("PENDIENTE_PAGO");
        pedido.setNumero(numeroUnico());
        pedido.setCodigoSeguimiento(codigoUnico());
        pedido.setDireccionEnvio(dto.direccionEnvio().trim());
        pedido.setDistrito(dto.distrito());
        pedido.setCiudad(dto.ciudad());
        pedido.setTelefonoContacto(dto.telefonoContacto() == null || dto.telefonoContacto().isBlank()
                ? usuario.getTelefono()
                : dto.telefonoContacto());
        pedido.setObservacion(dto.observacion());
        pedido.setMetodoPago(dto.metodoPago() == null ? "TARJETA" : dto.metodoPago());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Producto> porActualizar = new ArrayList<>();

        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoRepository.findById(entrada.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + entrada.getKey()));

            if (!Integer.valueOf(1).equals(producto.getActivo())) {
                throw new BadRequestException("El producto '" + producto.getNombre() + "' ya no está disponible");
            }
            int cantidad = entrada.getValue();
            if (producto.getStock() != null && producto.getStock() < cantidad) {
                throw new BadRequestException("No hay stock suficiente de '" + producto.getNombre()
                        + "'. Quedan " + producto.getStock() + " unidades.");
            }

            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setIdProducto(producto.getIdProducto());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setImagenUrl(producto.getImagenUrl());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            pedido.agregarDetalle(detalle);

            subtotal = subtotal.add(detalle.getSubtotal());

            if (producto.getStock() != null) {
                producto.setStock(producto.getStock() - cantidad);
                porActualizar.add(producto);
            }
        }

        BigDecimal igvMonto = subtotal
                .subtract(subtotal.divide(BigDecimal.ONE.add(igv), 2, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal envio = subtotal.compareTo(envioGratisDesde) >= 0 ? BigDecimal.ZERO : costoEnvio;
        BigDecimal total = subtotal.add(envio).setScale(2, RoundingMode.HALF_UP);

        pedido.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        pedido.setIgv(igvMonto);
        pedido.setEnvio(envio);
        pedido.setTotal(total);
        pedido.setFecha(LocalDateTime.now());
        pedidoRepository.save(pedido);

        productoRepository.saveAll(porActualizar);
        seguimientoRepository.save(new SeguimientoPedido(pedido, "PENDIENTE_PAGO", DESCRIPCIONES.get("PENDIENTE_PAGO")));

        return convertir(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResumenDTO> listarPorUsuario(Long idUsuario) {
        return pedidoRepository.findByUsuarioIdUsuarioOrderByFechaDesc(idUsuario).stream()
                .map(this::resumen)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoDTO obtener(Long idPedido, Long idUsuario, boolean esAdmin) {
        Pedido pedido = buscar(idPedido);
        if (!esAdmin && !pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ResourceNotFoundException("Pedido no encontrado con id: " + idPedido);
        }
        return convertir(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoDTO buscarPorCodigo(String codigo) {
        Pedido pedido = pedidoRepository.findByCodigoSeguimientoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No encontramos un pedido con ese código"));
        return convertir(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarTodos(String estado, String texto) {
        String filtroEstado = estado == null || estado.isBlank() ? null : estado.trim().toUpperCase(Locale.ROOT);
        String filtroTexto = texto == null || texto.isBlank() ? null : texto.trim();
        return pedidoRepository.buscar(filtroEstado, filtroTexto).stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional
    public PedidoDTO cambiarEstado(Long idPedido, String nuevoEstado) {
        Pedido pedido = buscar(idPedido);
        String estado = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase(Locale.ROOT);

        if (!ESTADOS.contains(estado)) {
            throw new BadRequestException("Estado no válido: " + nuevoEstado);
        }
        if (!TRANSICIONES.getOrDefault(pedido.getEstado(), Set.of()).contains(estado)) {
            throw new BadRequestException("No se puede pasar de " + pedido.getEstado() + " a " + estado);
        }
        if ("CANCELADO".equals(estado)) {
            devolverStock(pedido);
        }

        pedido.setEstado(estado);
        pedido.setFechaActualizacion(LocalDateTime.now());
        pedidoRepository.save(pedido);
        seguimientoRepository.save(new SeguimientoPedido(pedido, estado, DESCRIPCIONES.get(estado)));

        return convertir(pedido);
    }

    @Override
    @Transactional
    public PedidoDTO cancelar(Long idPedido, Long idUsuario) {
        Pedido pedido = buscar(idPedido);
        if (!pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ResourceNotFoundException("Pedido no encontrado con id: " + idPedido);
        }
        if (!"PENDIENTE_PAGO".equals(pedido.getEstado()) && !"PAGADO".equals(pedido.getEstado())) {
            throw new BadRequestException("Este pedido ya no se puede cancelar");
        }

        devolverStock(pedido);
        pedido.setEstado("CANCELADO");
        pedido.setFechaActualizacion(LocalDateTime.now());
        pedidoRepository.save(pedido);
        seguimientoRepository.save(new SeguimientoPedido(pedido, "CANCELADO", DESCRIPCIONES.get("CANCELADO")));

        return convertir(pedido);
    }

    private void devolverStock(Pedido pedido) {
        for (PedidoDetalle detalle : pedido.getDetalles()) {
            if (detalle.getIdProducto() == null) {
                continue;
            }
            productoRepository.findById(detalle.getIdProducto()).ifPresent(producto -> {
                producto.setStock((producto.getStock() == null ? 0 : producto.getStock()) + detalle.getCantidad());
                productoRepository.save(producto);
            });
        }
    }

    private Pedido buscar(Long idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id: " + idPedido));
    }

    private String numeroUnico() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        for (int intento = 0; intento < 10; intento++) {
            String numero = "NS-" + fecha + "-" + (1000 + RANDOM.nextInt(9000));
            if (pedidoRepository.findByNumero(numero).isEmpty()) {
                return numero;
            }
        }
        return "NS-" + fecha + "-" + System.currentTimeMillis() % 100000;
    }

    private String codigoUnico() {
        for (int intento = 0; intento < 10; intento++) {
            StringBuilder codigo = new StringBuilder("NV");
            for (int i = 0; i < 8; i++) {
                codigo.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
            }
            if (pedidoRepository.findByCodigoSeguimientoIgnoreCase(codigo.toString()).isEmpty()) {
                return codigo.toString();
            }
        }
        return "NV" + System.currentTimeMillis();
    }

    private PedidoResumenDTO resumen(Pedido pedido) {
        return new PedidoResumenDTO(
                pedido.getIdPedido(),
                pedido.getNumero(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getCodigoSeguimiento(),
                pedido.getDetalles().stream().mapToInt(PedidoDetalle::getCantidad).sum()
        );
    }

    private PedidoDTO convertir(Pedido pedido) {
        List<DetallePedidoDTO> detalles = pedido.getDetalles().stream()
                .map(detalle -> new DetallePedidoDTO(
                        detalle.getIdDetalle(),
                        detalle.getIdProducto(),
                        detalle.getNombreProducto(),
                        detalle.getImagenUrl(),
                        detalle.getPrecioUnitario(),
                        detalle.getCantidad(),
                        detalle.getSubtotal()))
                .toList();

        List<SeguimientoDTO> seguimiento = seguimientoRepository
                .findByPedidoIdPedidoOrderByFechaAsc(pedido.getIdPedido()).stream()
                .map(evento -> new SeguimientoDTO(evento.getEstado(), evento.getDescripcion(), evento.getFecha()))
                .toList();

        return new PedidoDTO(
                pedido.getIdPedido(),
                pedido.getNumero(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getSubtotal(),
                pedido.getIgv(),
                pedido.getEnvio(),
                pedido.getTotal(),
                pedido.getMetodoPago(),
                pedido.getDireccionEnvio(),
                pedido.getDistrito(),
                pedido.getCiudad(),
                pedido.getTelefonoContacto(),
                pedido.getObservacion(),
                pedido.getCodigoSeguimiento(),
                pedido.getUsuario().getIdUsuario(),
                pedido.getUsuario().getNombre(),
                pedido.getUsuario().getEmail(),
                detalles,
                seguimiento
        );
    }
}
