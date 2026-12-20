package Agri.AgriConnect.Dto.FarmerDto;

import Agri.AgriConnect.Enum.Role;
import lombok.Data;

@Data
public class LoginRequestDto {
    private String email;
    private String password;
    private Role role;
}
