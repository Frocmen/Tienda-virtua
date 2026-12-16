package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyecto.wed.e_commerce.dto.CategoriaDTO;
import proyecto.wed.e_commerce.dto.CategoriaRequestDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.ICategoriaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final ICategoriaService categoriaService;

    public CategoriaController(ICategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaDTO>> listar(
            @RequestParam(name = "soloActivas", defaultValue = "true") boolean soloActivas) {
        return ResponseEntity.ok(categoriaService.listar(soloActivas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.obtener(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<CategoriaDTO> crear(@Valid @RequestBody CategoriaRequestDTO dto,
                                              HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return new ResponseEntity<>(categoriaService.crear(dto), HttpStatus.CREATED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody CategoriaRequestDTO dto,
                                                   HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(categoriaService.actualizar(id, dto));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/activo")
    public ResponseEntity<CategoriaDTO> cambiarActivo(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(categoriaService.cambiarActivo(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
