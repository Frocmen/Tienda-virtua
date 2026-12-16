package proyecto.wed.e_commerce.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import proyecto.wed.e_commerce.entity.Categoria;
import proyecto.wed.e_commerce.entity.Producto;
import proyecto.wed.e_commerce.entity.Usuario;
import proyecto.wed.e_commerce.repository.CategoriaRepository;
import proyecto.wed.e_commerce.repository.ProductoRepository;
import proyecto.wed.e_commerce.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(prefix = "tienda.seed", name = "demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String FOTOS = "?auto=format&fit=crop&w=600&q=80";

    private static final Map<String, String> IMAGENES = Map.ofEntries(
            Map.entry("Audífonos inalámbricos Pro", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e" + FOTOS),
            Map.entry("Reloj inteligente Pulse", "https://images.unsplash.com/photo-1523275335684-37898b6baf30" + FOTOS),
            Map.entry("Teclado mecánico 75%", "https://images.unsplash.com/photo-1587829741301-dc798b83add3" + FOTOS),
            Map.entry("Parlante Bluetooth Mini", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1" + FOTOS),
            Map.entry("Casaca urbana impermeable", "https://images.unsplash.com/photo-1551028719-00167b16eac5" + FOTOS),
            Map.entry("Polera algodón premium", "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab" + FOTOS),
            Map.entry("Zapatillas de lona", "https://images.unsplash.com/photo-1542291026-7eec264c27ff" + FOTOS),
            Map.entry("Lámpara de mesa Nórdica", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c" + FOTOS),
            Map.entry("Juego de tazas cerámica", "https://images.unsplash.com/photo-1514228742587-6b1558fcca3d" + FOTOS),
            Map.entry("Manta térmica suave", "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2" + FOTOS),
            Map.entry("Mat de yoga antideslizante", "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f" + FOTOS),
            Map.entry("Botella térmica 750 ml", "https://images.unsplash.com/photo-1602143407151-7111542de6e8" + FOTOS),
            Map.entry("Set de cuidado facial", "https://images.unsplash.com/photo-1556228578-8c89e6adf883" + FOTOS),
            Map.entry("Perfume cítrico 100 ml", "https://images.unsplash.com/photo-1541643600914-78b084683601" + FOTOS),
            Map.entry("Cargador rápido 65 W", "https://images.unsplash.com/photo-1583863788434-e58a36330cf0" + FOTOS),
            Map.entry("Mochila deportiva 25 L", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62" + FOTOS)
    );

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${tienda.seed.admin-email:admin@nova.pe}")
    private String adminEmail;

    @Value("${tienda.seed.admin-password:admin123}")
    private String adminPassword;

    public DemoDataInitializer(CategoriaRepository categoriaRepository,
                               ProductoRepository productoRepository,
                               UsuarioRepository usuarioRepository,
                               PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        crearCuentas();
        crearCatalogo();
        actualizarImagenesDemo();
    }

    private void crearCuentas() {
        if (usuarioRepository.findByEmail(adminEmail).isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador Nova");
            admin.setEmail(adminEmail);
            admin.setContrasena(passwordEncoder.encode(adminPassword));
            admin.setTelefono("999000111");
            admin.setRol("ADMIN");
            admin.setActivo(1);
            admin.setCiudad("Lima");
            usuarioRepository.save(admin);
            log.info("Datos demo: administrador creado ({})", adminEmail);
        }

        if (usuarioRepository.findByEmail("cliente@nova.pe").isEmpty()) {
            Usuario cliente = new Usuario();
            cliente.setNombre("Cliente Demo");
            cliente.setEmail("cliente@nova.pe");
            cliente.setContrasena(passwordEncoder.encode("cliente123"));
            cliente.setTelefono("988777666");
            cliente.setRol("CLIENTE");
            cliente.setActivo(1);
            cliente.setDireccion("Av. Demo 123");
            cliente.setDistrito("Miraflores");
            cliente.setCiudad("Lima");
            usuarioRepository.save(cliente);
            log.info("Datos demo: cliente creado (cliente@nova.pe / cliente123)");
        }
    }

    private void crearCatalogo() {
        if (categoriaRepository.count() > 0 || productoRepository.count() > 0) {
            return;
        }

        Categoria tecnologia = categoria("Tecnología", "tecnologia", "Equipos, audio y accesorios", "bi-laptop", 1);
        Categoria ropa = categoria("Ropa", "ropa", "Moda para todos los días", "bi-bag", 2);
        Categoria hogar = categoria("Hogar", "hogar", "Deco, cocina y descanso", "bi-house", 3);
        Categoria deportes = categoria("Deportes", "deportes", "Entrena y muévete mejor", "bi-bicycle", 4);
        Categoria belleza = categoria("Belleza", "belleza", "Cuidado personal y aromas", "bi-flower1", 5);

        productoRepository.saveAll(List.of(
                producto(tecnologia, "Audífonos inalámbricos Pro", "Cancelación de ruido y 30 h de batería.", "NovaSound", "299.00", null, 18, 1),
                producto(tecnologia, "Reloj inteligente Pulse", "Ritmo cardíaco, GPS y pantalla AMOLED.", "NovaTech", "459.00", "549.00", 10, 1),
                producto(tecnologia, "Teclado mecánico 75%", "Switches táctiles y conexión USB-C.", "Kronos", "219.00", null, 24, 0),
                producto(tecnologia, "Parlante Bluetooth Mini", "Sonido 360°, resistente al agua.", "NovaSound", "129.00", "169.00", 30, 1),
                producto(ropa, "Casaca urbana impermeable", "Corte moderno, tela repelente.", "Viaje", "189.00", null, 14, 1),
                producto(ropa, "Polera algodón premium", "Algodón peinado, unisex.", "Viaje", "79.00", "99.00", 40, 0),
                producto(ropa, "Zapatillas de lona", "Suela de goma, plantilla suave.", "Paso", "149.00", null, 22, 1),
                producto(hogar, "Lámpara de mesa Nórdica", "Luz cálida regulable, madera y metal.", "Casa Nova", "139.00", null, 16, 1),
                producto(hogar, "Juego de tazas cerámica", "Set de 4 tazas artesanales.", "Casa Nova", "89.00", "119.00", 25, 0),
                producto(hogar, "Manta térmica suave", "Polar anti-pilling de 150 x 200 cm.", "Bienestar", "109.00", null, 12, 0),
                producto(deportes, "Mat de yoga antideslizante", "6 mm, incluye correa.", "Movimiento", "99.00", null, 20, 1),
                producto(deportes, "Botella térmica 750 ml", "Acero inoxidable, 12 h frío.", "Movimiento", "69.00", "89.00", 35, 0),
                producto(belleza, "Set de cuidado facial", "Limpiador, sérum y crema.", "Aura", "159.00", "199.00", 15, 1),
                producto(belleza, "Perfume cítrico 100 ml", "Notas de bergamota y cedro.", "Aura", "229.00", null, 8, 0),
                producto(tecnologia, "Cargador rápido 65 W", "Dos puertos USB-C y USB-A.", "Kronos", "119.00", null, 26, 0),
                producto(deportes, "Mochila deportiva 25 L", "Bolsillo para zapatillas y botella.", "Movimiento", "129.00", null, 18, 0)
        ));

        log.info("Datos demo: catálogo de {} productos creado", productoRepository.count());
    }

    /** Cambia las fotos aleatorias de versiones anteriores por fotos acordes al producto. */
    private void actualizarImagenesDemo() {
        int cambiados = 0;
        for (Producto producto : productoRepository.findAll()) {
            String imagen = IMAGENES.get(producto.getNombre());
            boolean fotoAleatoria = producto.getImagenUrl() == null
                    || producto.getImagenUrl().contains("picsum.photos");
            if (imagen != null && fotoAleatoria) {
                producto.setImagenUrl(imagen);
                productoRepository.save(producto);
                cambiados++;
            }
        }
        if (cambiados > 0) {
            log.info("Datos demo: {} fotos de producto actualizadas", cambiados);
        }
    }

    private Categoria categoria(String nombre, String slug, String descripcion, String icono, int orden) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setSlug(slug);
        categoria.setDescripcion(descripcion);
        categoria.setIcono(icono);
        categoria.setOrden(orden);
        categoria.setActivo(1);
        return categoriaRepository.save(categoria);
    }


    private Producto producto(Categoria categoria, String nombre, String descripcion, String marca,
                              String precio, String precioAnterior, int stock, int destacado) {
        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setMarca(marca);
        producto.setPrecio(new BigDecimal(precio));
        producto.setPrecioAnterior(precioAnterior == null ? null : new BigDecimal(precioAnterior));
        producto.setImagenUrl(IMAGENES.get(nombre));
        producto.setStock(stock);
        producto.setDestacado(destacado);
        producto.setActivo(1);
        return producto;
    }
}
