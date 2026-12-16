package proyecto.wed.e_commerce.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import proyecto.wed.e_commerce.dto.DashboardDTO;
import proyecto.wed.e_commerce.security.IdentidadActual;
import proyecto.wed.e_commerce.services.IAdminService;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final IAdminService adminService;

    public AdminController(IAdminService adminService) {
        this.adminService = adminService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> dashboard(HttpServletRequest request) {
        IdentidadActual.exigirAdmin(request);
        return ResponseEntity.ok(adminService.dashboard());
    }
}
