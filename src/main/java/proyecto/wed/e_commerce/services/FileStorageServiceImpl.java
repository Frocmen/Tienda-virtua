package proyecto.wed.e_commerce.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import proyecto.wed.e_commerce.exception.BadRequestException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements IFileStorageService {

    private static final Set<String> EXTENSIONES = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024;

    @Value("${tienda.upload.dir:uploads}")
    private String uploadDir;

    @Override
    public String guardarImagen(MultipartFile file, String carpeta) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("El archivo está vacío");
        }
        if (file.getSize() > TAMANO_MAXIMO) {
            throw new BadRequestException("La imagen no puede pasar de 5 MB");
        }

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";

        if (!EXTENSIONES.contains(extension)) {
            throw new BadRequestException("Formato no permitido. Usa JPG, PNG, WEBP o GIF");
        }

        Path destino = Paths.get(uploadDir, carpeta).toAbsolutePath().normalize();
        Files.createDirectories(destino);

        String archivo = UUID.randomUUID() + "." + extension;
        file.transferTo(destino.resolve(archivo).toFile());

        return "/uploads/" + carpeta + "/" + archivo;
    }

    @Override
    public void eliminarImagen(String ruta) throws IOException {
        if (ruta == null || !ruta.startsWith("/uploads/")) {
            return;
        }
        Path archivo = Paths.get(uploadDir, ruta.substring("/uploads/".length()))
                .toAbsolutePath().normalize();
        Path raiz = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (archivo.startsWith(raiz)) {
            Files.deleteIfExists(archivo);
        }
    }
}
