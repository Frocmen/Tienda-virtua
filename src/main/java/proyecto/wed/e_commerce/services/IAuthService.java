package proyecto.wed.e_commerce.services;

import proyecto.wed.e_commerce.dto.AuthResponseDTO;
import proyecto.wed.e_commerce.dto.LoginDTO;
import proyecto.wed.e_commerce.dto.RegistroDTO;

public interface IAuthService {

    AuthResponseDTO login(LoginDTO dto);

    AuthResponseDTO registrar(RegistroDTO dto);
}
