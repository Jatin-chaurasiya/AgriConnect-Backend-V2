package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientProfileIdOrderByCreatedAtDesc(
            Long recipientProfileId,
            Pageable pageable
    );

    long countByRecipientProfileIdAndReadFalse(Long recipientProfileId);

    Optional<Notification> findByIdAndRecipientProfileId(Long id, Long recipientProfileId);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.recipientProfileId = :recipientId AND n.read = false")
    int markAllAsRead(@Param("recipientId") Long recipientId);
}
