package Agri.AgriConnect.Dto.AdminDto;

import Agri.AgriConnect.Enum.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminBookingResponseDto {
    private Long bookingId;
    private String bookingDate;
    private String bookingTime;
    private LocalDateTime bookedAt;
    private BookingStatus status;
    private String rejectionReason;
    private String cancelledBy;
    private LocalDateTime cancelledAt;
    private String paymentStatus;
    private String note;

    private Long farmerId;
    private String farmerUsername;
    private String farmerEmail;
    private String farmerName;
    private String mobile;
    private String village;
    private String address;

    private Long providerId;
    private String providerBusinessName;
    private Long serviceId;
    private String serviceName;
    private String district;
    private Double price;
    private String unit;
}
