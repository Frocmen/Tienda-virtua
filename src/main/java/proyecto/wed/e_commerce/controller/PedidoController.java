package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyecto.wed.e_commerce.dto.CheckoutRequestDTO;
import proyecto.wed.e_commerce.dto.PedidoDTO;
import proyecto.wed.e_commerce.dto.PedidoResumenDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.IPedidoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final IPedidoService pedidoService;

    public PedidoController(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<PedidoDTO> crear(@Valid @RequestBody CheckoutRequestDTO dto,
                                          HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        return new ResponseEntity<>(pedidoService.crear(idUsuario, dto), HttpStatus.CREATED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResumenDTO>> misPedidos(HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        return ResponseEntity.ok(pedidoService.listarPorUsuario(idUsuario));
    }

    @GetMapping("/seguimiento/{codigo}")
    public ResponseEntity<PedidoDTO> seguimiento(@PathVariable String codigo) {
        return ResponseEntity.ok(pedidoService.buscarPorCodigo(codigo));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<PedidoDTO> obtener(@PathVariable Long id, HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        boolean esAdmin = "ADMIN".equalsIgnoreCase(IdentidadActual.rol(request));
        return ResponseEntity.ok(pedidoService.obtener(id, idUsuario, esAdmin));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoDTO> cancelar(@PathVariable Long id, HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        return ResponseEntity.ok(pedidoService.cancelar(id, idUsuario));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/admin/todos")
    public ResponseEntity<List<PedidoDTO>> listarTodos(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String texto,
            HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(pedidoService.listarTodos(estado, texto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/admin/{id}/estado")
    public ResponseEntity<PedidoDTO> cambiarEstado(@PathVariable Long id,
                                                 @RequestBody Map<String, String> cuerpo,
                                                 HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, cuerpo.get("estado")));
    }
}
