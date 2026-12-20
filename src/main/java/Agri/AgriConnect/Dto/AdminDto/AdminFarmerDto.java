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
public class AdminFarmerDto {
    private Long farmerId;
    private String username;
    private String email;
    private String language;
    private String profileImageUrl;
    private Boolean active;
    private String deactivationReason;
    private LocalDateTime deactivatedAt;
    private long totalBookings;
    private LocalDateTime createdAt;
}
