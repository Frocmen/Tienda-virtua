package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyecto.wed.e_commerce.dto.PagoDTO;
import proyecto.wed.e_commerce.dto.PagoRequestDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.IPagoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pagos")
public class PagoController {

    private final IPagoService pagoService;

    public PagoController(IPagoService pagoService) {
        this.pagoService = pagoService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<PagoDTO> pagar(@Valid @RequestBody PagoRequestDTO dto,
                                        HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        return new ResponseEntity<>(pagoService.pagar(idUsuario, dto), HttpStatus.CREATED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/pedido/{idPedido}")
    public ResponseEntity<List<PagoDTO>> listarPorPedido(@PathVariable Long idPedido,
                                                       HttpServletRequest request) {
        Long idUsuario = IdentidadActual.exigirUsuario(request);
        boolean esAdmin = "ADMIN".equalsIgnoreCase(IdentidadActual.rol(request));
        return ResponseEntity.ok(pagoService.listarPorPedido(idPedido, idUsuario, esAdmin));
    }
}
