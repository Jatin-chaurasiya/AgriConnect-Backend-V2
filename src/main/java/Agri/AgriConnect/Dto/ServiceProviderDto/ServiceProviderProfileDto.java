package Agri.AgriConnect.Dto.ServiceProviderDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceProviderProfileDto {
    private Long providerId;
    private Long profileId;
    private String username;
    private String email;
    private String language;
    private String profileImageUrl;
    private String businessName;
    private String phone;
    private String address;
    private Boolean verified;
}
