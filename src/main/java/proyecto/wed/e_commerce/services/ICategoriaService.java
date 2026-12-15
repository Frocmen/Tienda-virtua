package proyecto.wed.e_commerce.services;

import proyecto.wed.e_commerce.dto.CategoriaDTO;
import proyecto.wed.e_commerce.dto.CategoriaRequestDTO;

import java.util.List;

public interface ICategoriaService {

    List<CategoriaDTO> listar(boolean soloActivas);

    CategoriaDTO obtener(Long idCategoria);

    CategoriaDTO crear(CategoriaRequestDTO dto);

    CategoriaDTO actualizar(Long idCategoria, CategoriaRequestDTO dto);

    CategoriaDTO cambiarActivo(Long idCategoria);

    void eliminar(Long idCategoria);
}
