package Agri.AgriConnect.Dto.AdminDto;

import Agri.AgriConnect.Enum.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProviderDto {
    private Long providerId;
    private Long profileId;
    private String username;
    private String email;
    private String businessName;
    private String phone;
    private String address;
    private Boolean verified;
    private VerificationStatus verificationStatus;
    private String rejectionReason;
    private Boolean accountActive;
    private String deactivationReason;
    private LocalDateTime verifiedAt;
    private LocalDateTime deactivatedAt;
    private long totalServices;
    private long activeServices;
    private LocalDateTime createdAt;
}
