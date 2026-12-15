package proyecto.wed.e_commerce.security;

import jakarta.servlet.http.HttpServletRequest;
import proyecto.wed.e_commerce.exception.AccesoDenegadoException;
import proyecto.wed.e_commerce.exception.BadRequestException;

/**
 * Lee la identidad que el JwtAuthenticationFilter deja en la petición.
 */
public final class IdentidadActual {

    public static final String ATRIBUTO_USUARIO_ID = "usuarioId";
    public static final String ATRIBUTO_ROL = "rol";
    public static final String ATRIBUTO_NOMBRE = "nombre";
    public static final String ATRIBUTO_TOKEN = "token";

    private IdentidadActual() {
    }

    public static Long idUsuario(HttpServletRequest request) {
        Object valor = request.getAttribute(ATRIBUTO_USUARIO_ID);
        return valor instanceof Long id ? id : null;
    }

    public static String rol(HttpServletRequest request) {
        Object valor = request.getAttribute(ATRIBUTO_ROL);
        return valor instanceof String rol ? rol : null;
    }

    public static String nombre(HttpServletRequest request) {
        Object valor = request.getAttribute(ATRIBUTO_NOMBRE);
        return valor instanceof String nombre ? nombre : null;
    }

    public static String token(HttpServletRequest request) {
        Object valor = request.getAttribute(ATRIBUTO_TOKEN);
        return valor instanceof String token ? token : null;
    }

    public static Long exigirUsuario(HttpServletRequest request) {
        Long id = idUsuario(request);
        if (id == null) {
            throw new BadRequestException("Debes iniciar sesión para hacer esta operación");
        }
        return id;
    }

    public static void exigirAdmin(HttpServletRequest request) {
        exigirUsuario(request);
        if (!"ADMIN".equalsIgnoreCase(rol(request))) {
            throw new AccesoDenegadoException("Solo el administrador puede hacer esta operación");
        }
    }
}
