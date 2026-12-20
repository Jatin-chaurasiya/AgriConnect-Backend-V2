package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.NotificationDto;
import Agri.AgriConnect.Enum.NotificationType;
import org.springframework.data.domain.Page;

public interface NotificationService {

    void createNotification(
            Long recipientProfileId,
            String title,
            String message,
            NotificationType type,
            Long relatedServiceId,
            Long relatedBookingId
    );

    Page<NotificationDto> getMyNotifications(String email, int page, int size);

    long getUnreadCount(String email);

    NotificationDto markAsRead(String email, Long notificationId);

    int markAllAsRead(String email);
}
