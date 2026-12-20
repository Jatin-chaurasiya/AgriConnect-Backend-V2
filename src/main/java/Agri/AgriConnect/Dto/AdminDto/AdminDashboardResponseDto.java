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
public class AdminDashboardResponseDto {
    private long totalFarmers;
    private long totalServiceProviders;
    private long totalRegisteredUsers;
    private long totalServices;
    private long activeServices;
    private long totalBookings;
    private long pendingBookings;
    private long completedBookings;
    private List<AdminBookingResponseDto> recentActivities;
}
