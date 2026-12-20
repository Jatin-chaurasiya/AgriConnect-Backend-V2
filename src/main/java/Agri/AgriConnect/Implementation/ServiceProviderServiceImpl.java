package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.BookingResponseDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderDashboardResponseDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileUpdateDto;
import Agri.AgriConnect.Entity.Booking;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Entity.tbl_provider_details;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.BookingRepository;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Repository.ProviderDetailsRepository;
import Agri.AgriConnect.Repository.ServiceRepository;
import Agri.AgriConnect.Service.ServiceProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceProviderServiceImpl implements ServiceProviderService {

    private final ProfileRepository profileRepository;
    private final ProviderDetailsRepository providerDetailsRepository;
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;

    @Override
    public ServiceProviderProfileDto getOwnProfile(String email) {
        tbl_provider_details provider = getProviderByEmail(email);
        return toProfileDto(provider);
    }

    @Override
    @Transactional
    public ServiceProviderProfileDto updateOwnProfile(String email, ServiceProviderProfileUpdateDto request) {
        tbl_provider_details provider = getProviderByEmail(email);
        tbl_profiles profile = provider.getProfile();

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String newUsername = request.getUsername().trim();
            if (!newUsername.equals(profile.getUsername()) && profileRepository.existsByUsername(newUsername)) {
                throw new CropPlannerException(HttpStatus.CONFLICT, "Username already exists.");
            }
            profile.setUsername(newUsername);
        }

        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            profile.setLanguage(request.getLanguage().trim());
        }
        if (request.getProfileImageUrl() != null) {
            profile.setProfileImageUrl(request.getProfileImageUrl().trim());
        }

        provider.setBusinessName(request.getBusinessName().trim());
        provider.setPhone(request.getPhone().trim());
        provider.setAddress(request.getAddress().trim());

        profileRepository.save(profile);
        tbl_provider_details updatedProvider = providerDetailsRepository.save(provider);
        return toProfileDto(updatedProvider);
    }

    @Override
    public ServiceProviderDashboardResponseDto getDashboard(String email) {
        tbl_provider_details provider = getProviderByEmail(email);

        List<BookingResponseDto> recentBookings = bookingRepository
                .findByProviderOrderByBookedAtDesc(provider, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(this::toBookingResponse)
                .toList();

        return ServiceProviderDashboardResponseDto.builder()
                .businessName(provider.getBusinessName())
                .verified(provider.getVerified())
                .totalServices(serviceRepository.countByProvider(provider))
                .activeServices(serviceRepository.countByProviderAndStatusTrueAndAvailabilityTrue(provider))
                .pendingBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.PENDING))
                .acceptedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.ACCEPTED))
                .rejectedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.REJECTED))
                .completedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.COMPLETED))
                .recentBookings(recentBookings)
                .build();
    }

    private tbl_provider_details getProviderByEmail(String email) {
        tbl_profiles profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Profile not found"));

        return providerDetailsRepository.findByProfile(profile)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.FORBIDDEN, "Service Provider profile not found"));
    }

    private ServiceProviderProfileDto toProfileDto(tbl_provider_details provider) {
        tbl_profiles profile = provider.getProfile();
        return ServiceProviderProfileDto.builder()
                .providerId(provider.getId())
                .profileId(profile.getId())
                .username(profile.getUsername())
                .email(profile.getEmail())
                .language(profile.getLanguage())
                .profileImageUrl(profile.getProfileImageUrl())
                .businessName(provider.getBusinessName())
                .phone(provider.getPhone())
                .address(provider.getAddress())
                .verified(provider.getVerified())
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
