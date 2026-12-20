package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.AdminDto.*;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Enum.VerificationStatus;
import org.springframework.data.domain.Page;

public interface AdminService {

    AdminDashboardResponseDto getDashboard();

    // Farmer Management
    Page<AdminFarmerDto> getAllFarmers(String keyword, Boolean active, int page, int size);

    AdminFarmerDto getFarmerDetails(Long farmerId);

    AdminFarmerDto updateFarmerStatus(Long farmerId, boolean active, String reason);

    Page<AdminBookingResponseDto> getFarmerBookings(Long farmerId, int page, int size);

    // Service Provider Management
    Page<AdminProviderDto> getAllServiceProviders(
            String keyword,
            Boolean verified,
            VerificationStatus verificationStatus,
            Boolean active,
            int page,
            int size
    );

    AdminProviderDto getServiceProviderDetails(Long providerId);

    Page<AdminServiceDto> getProviderServices(Long providerId, int page, int size);

    AdminProviderDto verifyProvider(Long providerId);

    AdminProviderDto rejectProvider(Long providerId, String reason);

    AdminProviderDto activateProvider(Long providerId);

    AdminProviderDto deactivateProvider(Long providerId, String reason);

    AdminProviderDto updateProviderStatus(Long providerId, Boolean active, Boolean verified, String reason);

    AdminProviderActivityDto getProviderActivity(Long providerId);

    // Service Management
    Page<AdminServiceDto> getAllServices(
            String keyword,
            Boolean status,
            Boolean availability,
            boolean includeDeleted,
            int page,
            int size
    );

    AdminServiceDto getServiceDetails(Long serviceId);

    AdminServiceDto disableService(Long serviceId, String reason);

    AdminServiceDto enableService(Long serviceId);

    AdminServiceDto updateServiceStatus(Long serviceId, Boolean status, Boolean availability, String reason);

    void deleteServiceByAdmin(Long serviceId, String reason);

    // Booking Management
    Page<AdminBookingResponseDto> getAllBookings(BookingStatus status, int page, int size);

    AdminBookingResponseDto getBookingDetails(Long bookingId);

    AdminBookingResponseDto cancelBookingByAdmin(Long bookingId, String reason);
}
