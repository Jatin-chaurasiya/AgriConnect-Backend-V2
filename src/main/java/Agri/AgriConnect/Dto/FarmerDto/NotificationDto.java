package Agri.AgriConnect.Dto.FarmerDto;

import Agri.AgriConnect.Enum.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDto {
    private Long id;
    private Long recipientProfileId;
    private String title;
    private String message;
    private NotificationType type;
    private Long relatedServiceId;
    private Long relatedBookingId;
    private Boolean read;
    private LocalDateTime createdAt;
}
