package proyecto.wed.e_commerce.services;

import proyecto.wed.e_commerce.dto.PagoDTO;
import proyecto.wed.e_commerce.dto.PagoRequestDTO;

import java.util.List;

public interface IPagoService {

    PagoDTO pagar(Long idUsuario, PagoRequestDTO dto);

    List<PagoDTO> listarPorPedido(Long idPedido, Long idUsuario, boolean esAdmin);
}
