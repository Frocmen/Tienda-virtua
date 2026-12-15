package proyecto.wed.e_commerce.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.dto.PagoDTO;
import proyecto.wed.e_commerce.dto.PagoRequestDTO;
import proyecto.wed.e_commerce.entity.Pago;
import proyecto.wed.e_commerce.entity.Pedido;
import proyecto.wed.e_commerce.entity.SeguimientoPedido;
import proyecto.wed.e_commerce.exception.BadRequestException;
import proyecto.wed.e_commerce.exception.ResourceNotFoundException;
import proyecto.wed.e_commerce.repository.PagoRepository;
import proyecto.wed.e_commerce.repository.PedidoRepository;
import proyecto.wed.e_commerce.repository.SeguimientoPedidoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PagoServiceImpl implements IPagoService {

    private final PedidoRepository pedidoRepository;
    private final PagoRepository pagoRepository;
    private final SeguimientoPedidoRepository seguimientoRepository;

    public PagoServiceImpl(PedidoRepository pedidoRepository,
                           PagoRepository pagoRepository,
                           SeguimientoPedidoRepository seguimientoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.pagoRepository = pagoRepository;
        this.seguimientoRepository = seguimientoRepository;
    }

    @Override
    @Transactional
    public PagoDTO pagar(Long idUsuario, PagoRequestDTO dto) {
        Pedido pedido = pedidoRepository.findById(dto.idPedido())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id: " + dto.idPedido()));

        if (!pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ResourceNotFoundException("Pedido no encontrado con id: " + dto.idPedido());
        }
        if ("PAGADO".equals(pedido.getEstado()) || "EN_PREPARACION".equals(pedido.getEstado())
                || "ENVIADO".equals(pedido.getEstado()) || "ENTREGADO".equals(pedido.getEstado())) {
            throw new BadRequestException("Este pedido ya está pagado");
        }
        if (!"PENDIENTE_PAGO".equals(pedido.getEstado())) {
            throw new BadRequestException("Este pedido no se puede pagar en su estado actual");
        }

        String numero = dto.numeroTarjeta().replaceAll("\\s+", "");
        if (!numero.matches("\\d{13,19}") || !luhnValido(numero)) {
            throw new BadRequestException("La tarjeta fue rechazada. Revisa el número.");
        }
        if (!esVencimientoValido(dto.vencimiento())) {
            throw new BadRequestException("La fecha de vencimiento no es válida");
        }

        Pago pago = new Pago();
        pago.setPedido(pedido);
        pago.setReferencia("PAY-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        pago.setMonto(pedido.getTotal());
        pago.setMetodo("TARJETA");
        pago.setEstado("APROBADO");
        pago.setMarcaTarjeta(marca(numero));
        pago.setUltimos4(numero.substring(numero.length() - 4));
        pago.setMensaje("Pago aprobado. Operación simulada de pasarela.");
        pago.setFecha(LocalDateTime.now());
        pagoRepository.save(pago);

        pedido.setEstado("PAGADO");
        pedido.setMetodoPago("TARJETA");
        pedido.setFechaActualizacion(LocalDateTime.now());
        pedidoRepository.save(pedido);

        seguimientoRepository.save(new SeguimientoPedido(
                pedido,
                "PAGADO",
                "Pago aprobado con tarjeta " + pago.getMarcaTarjeta() + " ****" + pago.getUltimos4()
        ));

        return convertir(pago);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> listarPorPedido(Long idPedido, Long idUsuario, boolean esAdmin) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id: " + idPedido));

        if (!esAdmin && !pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ResourceNotFoundException("Pedido no encontrado con id: " + idPedido);
        }
        return pagoRepository.findByPedidoIdPedidoOrderByFechaDesc(idPedido).stream()
                .map(this::convertir)
                .toList();
    }

    private boolean luhnValido(String numero) {
        int suma = 0;
        boolean duplicar = false;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = numero.charAt(i) - '0';
            if (duplicar) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }

    private boolean esVencimientoValido(String vencimiento) {
        if (vencimiento == null || !vencimiento.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return false;
        }
        int mes = Integer.parseInt(vencimiento.substring(0, 2));
        int anio = 2000 + Integer.parseInt(vencimiento.substring(3));
        LocalDateTime fin = LocalDateTime.of(anio, mes, 1, 0, 0).plusMonths(1);
        return fin.isAfter(LocalDateTime.now());
    }

    private String marca(String numero) {
        return switch (numero.charAt(0)) {
            case '4' -> "VISA";
            case '5' -> "MASTERCARD";
            case '3' -> "AMEX";
            default -> "TARJETA";
        };
    }

    private PagoDTO convertir(Pago pago) {
        return new PagoDTO(
                pago.getIdPago(),
                pago.getReferencia(),
                pago.getMonto(),
                pago.getMetodo(),
                pago.getEstado(),
                pago.getMarcaTarjeta(),
                pago.getUltimos4(),
                pago.getMensaje(),
                pago.getFecha()
        );
    }
}
