package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.AuthResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.LoginRequestDto;
import Agri.AgriConnect.Dto.FarmerDto.MessageResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.RegisterRequestDto;
import Agri.AgriConnect.Enum.Role;

public interface AuthService {

    MessageResponseDto register(RegisterRequestDto request);

    MessageResponseDto registerForRole(RegisterRequestDto request, Role targetRole);

    AuthResponseDto login(LoginRequestDto request);

    AuthResponseDto loginForRole(LoginRequestDto request, Role targetRole);
}
