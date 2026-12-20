package Agri.AgriConnect.Dto.FarmerDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerDashboardResponseDto {
    private String username;
    private String email;
    private String language;
    private String profileImageUrl;
    private long totalBookings;
    private long pendingBookings;
    private long acceptedBookings;
    private long completedBookings;
    private long rejectedBookings;
    private List<BookingResponseDto> recentBookings;
}
