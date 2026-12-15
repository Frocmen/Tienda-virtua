package proyecto.wed.e_commerce.services;

import proyecto.wed.e_commerce.dto.CheckoutRequestDTO;
import proyecto.wed.e_commerce.dto.PedidoDTO;
import proyecto.wed.e_commerce.dto.PedidoResumenDTO;

import java.util.List;

public interface IPedidoService {

    PedidoDTO crear(Long idUsuario, CheckoutRequestDTO dto);

    List<PedidoResumenDTO> listarPorUsuario(Long idUsuario);

    PedidoDTO obtener(Long idPedido, Long idUsuario, boolean esAdmin);

    PedidoDTO buscarPorCodigo(String codigo);

    List<PedidoDTO> listarTodos(String estado, String texto);

    PedidoDTO cambiarEstado(Long idPedido, String nuevoEstado);

    PedidoDTO cancelar(Long idPedido, Long idUsuario);
}
