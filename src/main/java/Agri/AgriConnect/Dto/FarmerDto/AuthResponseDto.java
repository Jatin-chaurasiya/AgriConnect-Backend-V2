package Agri.AgriConnect.Dto.FarmerDto;

import Agri.AgriConnect.Enum.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {
    private String token;
    private String username;
    private Role accountRole;
    private boolean provider;
    private Long userId;
    private Long providerId;

    public AuthResponseDto(String token, String username, Role accountRole, boolean provider) {
        this.token = token;
        this.username = username;
        this.accountRole = accountRole;
        this.provider = provider;
    }
}
