package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.AuthResponseDto;
import Agri.AgriConnect.Dto.LoginRequestDto;
import Agri.AgriConnect.Dto.MessageResponseDto;
import Agri.AgriConnect.Dto.RegisterRequestDto;
import Agri.AgriConnect.Enum.Role;

public interface AuthService {

    MessageResponseDto register(RegisterRequestDto request);

    MessageResponseDto registerForRole(RegisterRequestDto request, Role targetRole);

    AuthResponseDto login(LoginRequestDto request);

    AuthResponseDto loginForRole(LoginRequestDto request, Role targetRole);
}
