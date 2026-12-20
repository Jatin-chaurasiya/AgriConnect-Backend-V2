package Agri.AgriConnect.Dto.ServiceProviderDto;

import Agri.AgriConnect.Dto.FarmerDto.BookingResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceProviderDashboardResponseDto {
    private String businessName;
    private Boolean verified;
    private long totalServices;
    private long activeServices;
    private long pendingBookings;
    private long acceptedBookings;
    private long rejectedBookings;
    private long completedBookings;
    private List<BookingResponseDto> recentBookings;
}
