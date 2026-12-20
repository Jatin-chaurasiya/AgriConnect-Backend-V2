package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.BookingResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.FarmerDashboardResponseDto;
import Agri.AgriConnect.Entity.Booking;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.BookingRepository;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Service.FarmerDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmerDashboardServiceImpl implements FarmerDashboardService {

    private final ProfileRepository profileRepository;
    private final BookingRepository bookingRepository;

    @Override
    public FarmerDashboardResponseDto getDashboard(String email) {
        tbl_profiles farmer = profileRepository.findByEmail(email)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Farmer profile not found"));

        Long farmerId = farmer.getId();
        List<BookingResponseDto> recentBookings = bookingRepository
                .findByFarmerIdOrderByBookedAtDesc(farmerId, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(this::toBookingResponse)
                .toList();

        return FarmerDashboardResponseDto.builder()
                .username(farmer.getUsername())
                .email(farmer.getEmail())
                .language(farmer.getLanguage())
                .profileImageUrl(farmer.getProfileImageUrl())
                .totalBookings(bookingRepository.countByFarmerId(farmerId))
                .pendingBookings(bookingRepository.countByFarmerIdAndStatus(farmerId, BookingStatus.PENDING))
                .acceptedBookings(bookingRepository.countByFarmerIdAndStatus(farmerId, BookingStatus.ACCEPTED))
                .completedBookings(bookingRepository.countByFarmerIdAndStatus(farmerId, BookingStatus.COMPLETED))
                .rejectedBookings(bookingRepository.countByFarmerIdAndStatus(farmerId, BookingStatus.REJECTED))
                .recentBookings(recentBookings)
                .build();
    }

    private BookingResponseDto toBookingResponse(Booking booking) {
        return BookingResponseDto.builder()
                .bookingId(booking.getId())
                .farmerName(booking.getFarmerName())
                .mobile(booking.getMobile())
                .village(booking.getVillage())
                .address(booking.getAddress())
                .serviceName(booking.getService().getServiceName())
                .providerName(booking.getProvider().getBusinessName())
                .district(booking.getService().getDistrict())
                .price(booking.getService().getPrice())
                .unit(booking.getService().getUnit())
                .bookingDate(booking.getBookingDate().toString())
                .bookingTime(booking.getBookingTime().toString())
                .status(booking.getStatus())
                .rejectionReason(booking.getRejectionReason())
                .paymentStatus(booking.getPaymentStatus())
                .build();
    }
}
