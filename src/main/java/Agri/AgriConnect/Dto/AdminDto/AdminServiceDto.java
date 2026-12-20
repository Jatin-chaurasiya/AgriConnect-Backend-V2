package Agri.AgriConnect.Dto.AdminDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminServiceDto {
    private Long serviceId;
    private String serviceName;
    private String category;
    private String description;
    private Double price;
    private String unit;
    private String district;
    private String experience;
    private String imageUrl;
    private Boolean availability;
    private Boolean status;
    private Boolean deleted;
    private String disabledReason;
    private String disabledBy;
    private LocalDateTime disabledAt;
    private String deletedReason;
    private String deletedBy;
    private LocalDateTime deletedAt;
    private LocalDateTime createdAt;

    private Long providerId;
    private String providerBusinessName;
    private String providerEmail;
    private Boolean providerVerified;
}
