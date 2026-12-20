package Agri.AgriConnect.Dto.AdminDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProviderActivityDto {
    private Long providerId;
    private String businessName;
    private Boolean verified;
    private Boolean accountActive;
    private long totalServices;
    private long activeServices;
    private long pendingBookings;
    private long acceptedBookings;
    private long completedBookings;
    private long rejectedBookings;
    private List<AdminBookingResponseDto> recentBookings;
}
