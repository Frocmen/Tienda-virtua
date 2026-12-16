package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import proyecto.wed.e_commerce.dto.ProductoDTO;
import proyecto.wed.e_commerce.dto.ProductoRequestDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.IProductoService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final IProductoService productoService;

    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductoDTO>> buscar(
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(defaultValue = "false") boolean destacados,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "nuevos") String orden) {
        return ResponseEntity.ok(productoService.buscar(
                idCategoria, texto, marca, precioMin, precioMax, destacados, page, size, orden));
    }

    @GetMapping("/destacados")
    public ResponseEntity<List<ProductoDTO>> destacados() {
        return ResponseEntity.ok(productoService.destacados());
    }

    @GetMapping("/nuevos")
    public ResponseEntity<List<ProductoDTO>> nuevos() {
        return ResponseEntity.ok(productoService.masRecientes());
    }

    @GetMapping("/rango-precios")
    public ResponseEntity<Map<String, BigDecimal>> rangoPrecios() {
        return ResponseEntity.ok(productoService.rangoPrecios());
    }

    @GetMapping("/marcas")
    public ResponseEntity<List<String>> marcas() {
        return ResponseEntity.ok(productoService.marcas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtener(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoRequestDTO dto,
                                            HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return new ResponseEntity<>(productoService.crear(dto), HttpStatus.CREATED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable Long id,
                                                 @Valid @RequestBody ProductoRequestDTO dto,
                                                 HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(productoService.actualizar(id, dto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/activo")
    public ResponseEntity<ProductoDTO> cambiarActivo(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(productoService.cambiarActivo(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/destacado")
    public ResponseEntity<ProductoDTO> cambiarDestacado(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(productoService.cambiarDestacado(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{id}/imagen")
    public ResponseEntity<Map<String, String>> subirImagen(@PathVariable Long id,
                                                           @RequestParam("file") MultipartFile file,
                                                           HttpServletRequest request) throws IOException {
        IdentidadActual.exigirAdmin(request);
        String imagenUrl = productoService.subirImagen(id, file);
        return ResponseEntity.ok(Map.of("imagenUrl", imagenUrl));
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
