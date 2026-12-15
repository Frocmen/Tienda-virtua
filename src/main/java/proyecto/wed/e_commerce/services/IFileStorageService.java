package proyecto.wed.e_commerce.services;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IFileStorageService {

    String guardarImagen(MultipartFile file, String carpeta) throws IOException;

    void eliminarImagen(String ruta) throws IOException;
}
