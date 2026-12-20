package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.NotificationDto;
import Agri.AgriConnect.Entity.Notification;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Enum.NotificationType;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.NotificationRepository;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final ProfileRepository profileRepository;

    @Override
    @Transactional
    public void createNotification(
            Long recipientProfileId,
            String title,
            String message,
            NotificationType type,
            Long relatedServiceId,
            Long relatedBookingId) {

        if (recipientProfileId == null) {
            return;
        }

        Notification notification = Notification.builder()
                .recipientProfileId(recipientProfileId)
                .title(title)
                .message(message)
                .type(type)
                .relatedServiceId(relatedServiceId)
                .relatedBookingId(relatedBookingId)
                .read(false)
                .build();

        notificationRepository.save(notification);
    }

    @Override
    public Page<NotificationDto> getMyNotifications(String email, int page, int size) {
        tbl_profiles user = getProfile(email);
        return notificationRepository
                .findByRecipientProfileIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(page, size))
                .map(this::toDto);
    }

    @Override
    public long getUnreadCount(String email) {
        tbl_profiles user = getProfile(email);
        return notificationRepository.countByRecipientProfileIdAndReadFalse(user.getId());
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(String email, Long notificationId) {
        tbl_profiles user = getProfile(email);
        Notification notification = notificationRepository
                .findByIdAndRecipientProfileId(notificationId, user.getId())
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));
        notification.setRead(true);
        return toDto(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public int markAllAsRead(String email) {
        tbl_profiles user = getProfile(email);
        return notificationRepository.markAllAsRead(user.getId());
    }

    private tbl_profiles getProfile(String email) {
        return profileRepository.findByEmail(email)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "User profile not found"));
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .recipientProfileId(n.getRecipientProfileId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .relatedServiceId(n.getRelatedServiceId())
                .relatedBookingId(n.getRelatedBookingId())
                .read(n.getRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
