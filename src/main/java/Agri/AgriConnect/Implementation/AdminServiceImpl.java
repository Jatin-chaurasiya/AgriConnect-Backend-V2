package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.AdminDto.*;
import Agri.AgriConnect.Entity.Booking;
import Agri.AgriConnect.Entity.ServiceEntity;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Entity.tbl_provider_details;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Enum.NotificationType;
import Agri.AgriConnect.Enum.Role;
import Agri.AgriConnect.Enum.VerificationStatus;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.BookingRepository;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Repository.ProviderDetailsRepository;
import Agri.AgriConnect.Repository.ServiceRepository;
import Agri.AgriConnect.Service.AdminService;
import Agri.AgriConnect.Service.EmailService;
import Agri.AgriConnect.Service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final ProfileRepository profileRepository;
    private final ProviderDetailsRepository providerDetailsRepository;
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Override
    public AdminDashboardResponseDto getDashboard() {
        List<AdminBookingResponseDto> recentActivities = bookingRepository
                .findAllByOrderByBookedAtDesc(PageRequest.of(0, 10))
                .getContent()
                .stream()
                .map(this::toAdminBookingDto)
                .toList();

        return AdminDashboardResponseDto.builder()
                .totalFarmers(profileRepository.countUsersByRole(Role.FARMER))
                .totalServiceProviders(providerDetailsRepository.count())
                .totalRegisteredUsers(profileRepository.count())
                .totalServices(serviceRepository.countByDeletedFalse())
                .activeServices(serviceRepository.countByDeletedFalseAndStatusTrueAndAvailabilityTrue())
                .totalBookings(bookingRepository.count())
                .pendingBookings(bookingRepository.countByStatus(BookingStatus.PENDING))
                .completedBookings(bookingRepository.countByStatus(BookingStatus.COMPLETED))
                .recentActivities(recentActivities)
                .build();
    }

    // ================= Farmer Management =================

    @Override
    public Page<AdminFarmerDto> getAllFarmers(String keyword, Boolean active, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return profileRepository.searchUsersByRole(Role.FARMER, keyword, active, pageable)
                .map(this::toAdminFarmerDto);
    }

    @Override
    public AdminFarmerDto getFarmerDetails(Long farmerId) {
        return toAdminFarmerDto(getFarmerProfile(farmerId));
    }

    @Override
    @Transactional
    public AdminFarmerDto updateFarmerStatus(Long farmerId, boolean active, String reason) {
        tbl_profiles farmer = getFarmerProfile(farmerId);
        if (farmer.hasRole(Role.ADMIN) && !active) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be deactivated here.");
        }

        String effectiveReason = (reason != null && !reason.isBlank())
                ? reason.trim()
                : "Administrative action";

        farmer.setActive(active);
        if (active) {
            farmer.setDeactivationReason(null);
            farmer.setDeactivatedAt(null);
        } else {
            farmer.setDeactivationReason(effectiveReason);
            farmer.setDeactivatedAt(LocalDateTime.now());
        }

        tbl_profiles saved = profileRepository.save(farmer);
        log.info("AUDIT admin={} action=UPDATE_FARMER_STATUS farmerId={} active={}",
                getCurrentAdminEmail(), farmerId, active);

        notificationService.createNotification(
                saved.getId(),
                active ? "Farmer Account Activated" : "Farmer Account Deactivated",
                active
                        ? "Your AgriConnect Farmer account has been activated by the administrator."
                        : "Your AgriConnect Farmer account has been deactivated. Reason: " + effectiveReason,
                active ? NotificationType.FARMER_ACTIVATED : NotificationType.FARMER_DEACTIVATED,
                null,
                null
        );
        emailService.sendFarmerAccountStatusEmail(saved.getEmail(), saved.getUsername(), active, effectiveReason);

        return toAdminFarmerDto(saved);
    }

    @Override
    public Page<AdminBookingResponseDto> getFarmerBookings(Long farmerId, int page, int size) {
        getFarmerProfile(farmerId);
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByFarmerIdOrderByBookedAtDesc(farmerId, pageable)
                .map(this::toAdminBookingDto);
    }

    // ================= Service Provider Management =================

    @Override
    public Page<AdminProviderDto> getAllServiceProviders(
            String keyword,
            Boolean verified,
            VerificationStatus verificationStatus,
            Boolean active,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return providerDetailsRepository
                .searchProviders(keyword, verified, verificationStatus, active, pageable)
                .map(this::toAdminProviderDto);
    }

    @Override
    public AdminProviderDto getServiceProviderDetails(Long providerId) {
        return toAdminProviderDto(getProviderById(providerId));
    }

    @Override
    public Page<AdminServiceDto> getProviderServices(Long providerId, int page, int size) {
        tbl_provider_details provider = getProviderById(providerId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return serviceRepository.findByProviderAndDeletedFalse(provider, pageable)
                .map(this::toAdminServiceDto);
    }

    @Override
    @Transactional
    public AdminProviderDto verifyProvider(Long providerId) {
        tbl_provider_details provider = getProviderById(providerId);
        provider.setVerified(true);
        provider.setVerificationStatus(VerificationStatus.VERIFIED);
        provider.setRejectionReason(null);
        provider.setVerifiedAt(LocalDateTime.now());
        provider = providerDetailsRepository.save(provider);

        log.info("AUDIT admin={} action=VERIFY_PROVIDER providerId={}", getCurrentAdminEmail(), providerId);

        tbl_profiles profile = provider.getProfile();
        notificationService.createNotification(
                profile.getId(),
                "Service Provider Account Verified",
                "Congratulations! Your Service Provider account (" + provider.getBusinessName() + ") has been verified.",
                NotificationType.PROVIDER_VERIFIED,
                null,
                null
        );
        emailService.sendProviderVerifiedEmail(profile.getEmail(), provider.getBusinessName());

        return toAdminProviderDto(provider);
    }

    @Override
    @Transactional
    public AdminProviderDto rejectProvider(Long providerId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Rejection reason is required.");
        }
        String trimmedReason = reason.trim();

        tbl_provider_details provider = getProviderById(providerId);
        provider.setVerified(false);
        provider.setVerificationStatus(VerificationStatus.REJECTED);
        provider.setRejectionReason(trimmedReason);
        provider = providerDetailsRepository.save(provider);

        log.info("AUDIT admin={} action=REJECT_PROVIDER providerId={} reason={}",
                getCurrentAdminEmail(), providerId, trimmedReason);

        tbl_profiles profile = provider.getProfile();
        notificationService.createNotification(
                profile.getId(),
                "Service Provider Verification Rejected",
                "Your Service Provider verification was rejected. Reason: " + trimmedReason,
                NotificationType.PROVIDER_REJECTED,
                null,
                null
        );
        emailService.sendProviderRejectedEmail(profile.getEmail(), provider.getBusinessName(), trimmedReason);

        return toAdminProviderDto(provider);
    }

    @Override
    @Transactional
    public AdminProviderDto activateProvider(Long providerId) {
        tbl_provider_details provider = getProviderById(providerId);
        if (provider.getEffectiveVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    "Only verified service providers can be activated."
            );
        }

        tbl_profiles profile = provider.getProfile();
        profile.setActive(true);
        profile.setDeactivationReason(null);
        profile.setDeactivatedAt(null);
        profileRepository.save(profile);

        provider.setDeactivationReason(null);
        provider.setDeactivatedAt(null);
        provider = providerDetailsRepository.save(provider);

        log.info("AUDIT admin={} action=ACTIVATE_PROVIDER providerId={}", getCurrentAdminEmail(), providerId);

        notificationService.createNotification(
                profile.getId(),
                "Service Provider Account Activated",
                "Your Service Provider account (" + provider.getBusinessName() + ") has been reactivated.",
                NotificationType.PROVIDER_ACTIVATED,
                null,
                null
        );
        emailService.sendProviderActivatedEmail(profile.getEmail(), provider.getBusinessName());

        return toAdminProviderDto(provider);
    }

    @Override
    @Transactional
    public AdminProviderDto deactivateProvider(Long providerId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Deactivation reason is required.");
        }
        String trimmedReason = reason.trim();

        tbl_provider_details provider = getProviderById(providerId);
        tbl_profiles profile = provider.getProfile();
        if (profile.hasRole(Role.ADMIN)) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be deactivated here.");
        }

        LocalDateTime now = LocalDateTime.now();
        profile.setActive(false);
        profile.setDeactivationReason(trimmedReason);
        profile.setDeactivatedAt(now);
        profileRepository.save(profile);

        provider.setDeactivationReason(trimmedReason);
        provider.setDeactivatedAt(now);
        provider = providerDetailsRepository.save(provider);

        log.info("AUDIT admin={} action=DEACTIVATE_PROVIDER providerId={} reason={}",
                getCurrentAdminEmail(), providerId, trimmedReason);

        notificationService.createNotification(
                profile.getId(),
                "Service Provider Account Deactivated",
                "Your Service Provider account (" + provider.getBusinessName() + ") has been deactivated. Reason: " + trimmedReason,
                NotificationType.PROVIDER_DEACTIVATED,
                null,
                null
        );
        emailService.sendProviderDeactivatedEmail(profile.getEmail(), provider.getBusinessName(), trimmedReason);

        return toAdminProviderDto(provider);
    }

    @Override
    @Transactional
    public AdminProviderDto updateProviderStatus(Long providerId, Boolean active, Boolean verified, String reason) {
        if (active == null && verified == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Provide 'active' or 'verified' parameter.");
        }

        AdminProviderDto result = null;
        if (verified != null) {
            result = Boolean.TRUE.equals(verified)
                    ? verifyProvider(providerId)
                    : rejectProvider(providerId, (reason != null && !reason.isBlank())
                    ? reason
                    : "Verification rejected by administrator");
        }
        if (active != null) {
            result = Boolean.TRUE.equals(active)
                    ? activateProvider(providerId)
                    : deactivateProvider(providerId, (reason != null && !reason.isBlank())
                    ? reason
                    : "Deactivated by administrator");
        }
        return result;
    }

    @Override
    public AdminProviderActivityDto getProviderActivity(Long providerId) {
        tbl_provider_details provider = getProviderById(providerId);

        List<AdminBookingResponseDto> recentBookings = bookingRepository
                .findByProviderOrderByBookedAtDesc(provider, PageRequest.of(0, 10))
                .getContent()
                .stream()
                .map(this::toAdminBookingDto)
                .toList();

        return AdminProviderActivityDto.builder()
                .providerId(provider.getId())
                .businessName(provider.getBusinessName())
                .verified(provider.getVerified())
                .accountActive(provider.getProfile().isAccountActive())
                .totalServices(serviceRepository.countByProviderAndDeletedFalse(provider))
                .activeServices(serviceRepository.countByProviderAndDeletedFalseAndStatusTrueAndAvailabilityTrue(provider))
                .pendingBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.PENDING))
                .acceptedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.ACCEPTED))
                .completedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.COMPLETED))
                .rejectedBookings(bookingRepository.countByProviderAndStatus(provider, BookingStatus.REJECTED))
                .recentBookings(recentBookings)
                .build();
    }

    // ================= Service Management =================

    @Override
    public Page<AdminServiceDto> getAllServices(
            String keyword,
            Boolean status,
            Boolean availability,
            boolean includeDeleted,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return serviceRepository.searchAllForAdmin(keyword, status, availability, includeDeleted, pageable)
                .map(this::toAdminServiceDto);
    }

    @Override
    public AdminServiceDto getServiceDetails(Long serviceId) {
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        return toAdminServiceDto(service);
    }

    @Override
    @Transactional
    public AdminServiceDto disableService(Long serviceId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Reason is required to disable a service.");
        }
        String trimmedReason = reason.trim();

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        if (Boolean.TRUE.equals(service.getDeleted())) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Deleted service cannot be disabled.");
        }

        String adminEmail = getCurrentAdminEmail();
        service.setStatus(false);
        service.setAvailability(false);
        service.setDisabledReason(trimmedReason);
        service.setDisabledBy(adminEmail);
        service.setDisabledAt(LocalDateTime.now());

        ServiceEntity saved = serviceRepository.save(service);
        tbl_provider_details provider = saved.getProvider();
        tbl_profiles providerProfile = provider.getProfile();

        log.info("AUDIT admin={} action=DISABLE_SERVICE serviceId={} providerId={} reason={}",
                adminEmail, serviceId, provider.getId(), trimmedReason);

        notificationService.createNotification(
                providerProfile.getId(),
                "Service Disabled by Admin",
                "Your service \"" + saved.getServiceName() + "\" was disabled by Admin. Reason: " + trimmedReason,
                NotificationType.SERVICE_DISABLED,
                saved.getId(),
                null
        );
        emailService.sendServiceDisabledEmail(
                providerProfile.getEmail(),
                provider.getBusinessName(),
                saved.getServiceName(),
                trimmedReason
        );

        return toAdminServiceDto(saved);
    }

    @Override
    @Transactional
    public AdminServiceDto enableService(Long serviceId) {
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        if (Boolean.TRUE.equals(service.getDeleted())) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Deleted service cannot be reactivated.");
        }

        service.setStatus(true);
        service.setAvailability(true);
        service.setDisabledReason(null);
        service.setDisabledBy(null);
        service.setDisabledAt(null);

        ServiceEntity saved = serviceRepository.save(service);
        tbl_provider_details provider = saved.getProvider();

        log.info("AUDIT admin={} action=ENABLE_SERVICE serviceId={} providerId={}",
                getCurrentAdminEmail(), serviceId, provider.getId());

        notificationService.createNotification(
                provider.getProfile().getId(),
                "Service Reactivated by Admin",
                "Your service \"" + saved.getServiceName() + "\" has been reactivated by Admin.",
                NotificationType.SERVICE_ENABLED,
                saved.getId(),
                null
        );

        return toAdminServiceDto(saved);
    }

    @Override
    @Transactional
    public AdminServiceDto updateServiceStatus(Long serviceId, Boolean status, Boolean availability, String reason) {
        if (status == null && availability == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Provide 'status' or 'availability' parameter.");
        }

        if (Boolean.FALSE.equals(status)) {
            String effectiveReason = (reason != null && !reason.isBlank())
                    ? reason
                    : "Disabled by platform administrator";
            return disableService(serviceId, effectiveReason);
        }
        if (Boolean.TRUE.equals(status)) {
            return enableService(serviceId);
        }

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        service.setAvailability(availability);
        ServiceEntity saved = serviceRepository.save(service);
        return toAdminServiceDto(saved);
    }

    @Override
    @Transactional
    public void deleteServiceByAdmin(Long serviceId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Deletion reason is required.");
        }
        String trimmedReason = reason.trim();

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        if (Boolean.TRUE.equals(service.getDeleted())) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Service is already deleted.");
        }

        String adminEmail = getCurrentAdminEmail();
        service.setDeleted(true);
        service.setStatus(false);
        service.setAvailability(false);
        service.setDeletedReason(trimmedReason);
        service.setDeletedBy(adminEmail);
        service.setDeletedAt(LocalDateTime.now());

        ServiceEntity saved = serviceRepository.save(service);
        tbl_provider_details provider = saved.getProvider();
        tbl_profiles providerProfile = provider.getProfile();

        log.info("AUDIT admin={} action=DELETE_SERVICE serviceId={} providerId={} reason={}",
                adminEmail, serviceId, provider.getId(), trimmedReason);

        notificationService.createNotification(
                providerProfile.getId(),
                "Service Removed by Admin",
                "Your service \"" + saved.getServiceName() + "\" was removed by Admin. Reason: " + trimmedReason,
                NotificationType.SERVICE_DELETED,
                saved.getId(),
                null
        );
        emailService.sendServiceDeletedByAdminEmail(
                providerProfile.getEmail(),
                provider.getBusinessName(),
                saved.getServiceName(),
                trimmedReason
        );
    }

    // ================= Booking Management =================

    @Override
    public Page<AdminBookingResponseDto> getAllBookings(BookingStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookings = (status != null)
                ? bookingRepository.findByStatusOrderByBookedAtDesc(status, pageable)
                : bookingRepository.findAllByOrderByBookedAtDesc(pageable);
        return bookings.map(this::toAdminBookingDto);
    }

    @Override
    public AdminBookingResponseDto getBookingDetails(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Booking not found"));
        return toAdminBookingDto(booking);
    }

    @Override
    @Transactional
    public AdminBookingResponseDto cancelBookingByAdmin(Long bookingId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Cancellation reason is required.");
        }
        String effectiveReason = reason.trim();

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Booking is already cancelled.");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Completed bookings cannot be cancelled.");
        }
        if (booking.getStatus() == BookingStatus.REJECTED) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Rejected bookings cannot be cancelled.");
        }

        String adminEmail = getCurrentAdminEmail();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setRejectionReason(effectiveReason);
        booking.setCancelledBy(adminEmail);
        booking.setCancelledAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(booking);

        log.info("AUDIT admin={} action=CANCEL_BOOKING bookingId={} reason={}",
                adminEmail, bookingId, effectiveReason);

        // Notify Farmer
        notificationService.createNotification(
                saved.getFarmer().getId(),
                "Booking Cancelled by Admin",
                "Your booking #" + saved.getId() + " for \"" + saved.getService().getServiceName()
                        + "\" was cancelled by Admin. Reason: " + effectiveReason,
                NotificationType.BOOKING_CANCELLED_BY_ADMIN,
                saved.getService().getId(),
                saved.getId()
        );
        emailService.sendBookingCancelledByAdminToFarmerEmail(saved, effectiveReason);

        // Notify Service Provider
        notificationService.createNotification(
                saved.getProvider().getProfile().getId(),
                "Booking Cancelled by Admin",
                "Booking #" + saved.getId() + " for your service \"" + saved.getService().getServiceName()
                        + "\" was cancelled by Admin. Reason: " + effectiveReason,
                NotificationType.BOOKING_CANCELLED_BY_ADMIN,
                saved.getService().getId(),
                saved.getId()
        );
        emailService.sendBookingCancelledByAdminToProviderEmail(saved, effectiveReason);

        return toAdminBookingDto(saved);
    }

    // ================= Helpers =================

    private tbl_profiles getFarmerProfile(Long farmerId) {
        tbl_profiles profile = profileRepository.findById(farmerId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Farmer not found"));
        if (!profile.hasRole(Role.FARMER)) {
            throw new CropPlannerException(HttpStatus.NOT_FOUND, "User is not registered as a Farmer");
        }
        return profile;
    }

    private tbl_provider_details getProviderById(Long providerId) {
        return providerDetailsRepository.findById(providerId)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service Provider not found"));
    }

    private String getCurrentAdminEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "unknown";
    }

    private AdminFarmerDto toAdminFarmerDto(tbl_profiles farmer) {
        return AdminFarmerDto.builder()
                .farmerId(farmer.getId())
                .username(farmer.getUsername())
                .email(farmer.getEmail())
                .language(farmer.getLanguage())
                .profileImageUrl(farmer.getProfileImageUrl())
                .active(farmer.isAccountActive())
                .deactivationReason(farmer.getDeactivationReason())
                .deactivatedAt(farmer.getDeactivatedAt())
                .totalBookings(bookingRepository.countByFarmerId(farmer.getId()))
                .createdAt(farmer.getCreatedAt())
                .build();
    }

    private AdminProviderDto toAdminProviderDto(tbl_provider_details provider) {
        tbl_profiles profile = provider.getProfile();
        return AdminProviderDto.builder()
                .providerId(provider.getId())
                .profileId(profile.getId())
                .username(profile.getUsername())
                .email(profile.getEmail())
                .businessName(provider.getBusinessName())
                .phone(provider.getPhone())
                .address(provider.getAddress())
                .verified(provider.getVerified())
                .verificationStatus(provider.getEffectiveVerificationStatus())
                .rejectionReason(provider.getRejectionReason())
                .accountActive(profile.isAccountActive())
                .deactivationReason(provider.getDeactivationReason())
                .verifiedAt(provider.getVerifiedAt())
                .deactivatedAt(provider.getDeactivatedAt())
                .totalServices(serviceRepository.countByProviderAndDeletedFalse(provider))
                .activeServices(serviceRepository.countByProviderAndDeletedFalseAndStatusTrueAndAvailabilityTrue(provider))
                .createdAt(provider.getCreatedAt())
                .build();
    }

    private AdminServiceDto toAdminServiceDto(ServiceEntity service) {
        tbl_provider_details provider = service.getProvider();
        return AdminServiceDto.builder()
                .serviceId(service.getId())
                .serviceName(service.getServiceName())
                .category(service.getCategory())
                .description(service.getDescription())
                .price(service.getPrice())
                .unit(service.getUnit())
                .district(service.getDistrict())
                .experience(service.getExperience())
                .imageUrl(service.getImageUrl())
                .availability(service.getAvailability())
                .status(service.getStatus())
                .deleted(Boolean.TRUE.equals(service.getDeleted()))
                .disabledReason(service.getDisabledReason())
                .disabledBy(service.getDisabledBy())
                .disabledAt(service.getDisabledAt())
                .deletedReason(service.getDeletedReason())
                .deletedBy(service.getDeletedBy())
                .deletedAt(service.getDeletedAt())
                .createdAt(service.getCreatedAt())
                .providerId(provider.getId())
                .providerBusinessName(provider.getBusinessName())
                .providerEmail(provider.getProfile().getEmail())
                .providerVerified(provider.getVerified())
                .build();
    }

    private AdminBookingResponseDto toAdminBookingDto(Booking booking) {
        tbl_profiles farmer = booking.getFarmer();
        tbl_provider_details provider = booking.getProvider();
        ServiceEntity service = booking.getService();

        return AdminBookingResponseDto.builder()
                .bookingId(booking.getId())
                .bookingDate(booking.getBookingDate() != null ? booking.getBookingDate().toString() : null)
                .bookingTime(booking.getBookingTime() != null ? booking.getBookingTime().toString() : null)
                .bookedAt(booking.getBookedAt())
                .status(booking.getStatus())
                .rejectionReason(booking.getRejectionReason())
                .cancelledBy(booking.getCancelledBy())
                .cancelledAt(booking.getCancelledAt())
                .paymentStatus(booking.getPaymentStatus())
                .note(booking.getNote())
                .farmerId(farmer.getId())
                .farmerUsername(farmer.getUsername())
                .farmerEmail(farmer.getEmail())
                .farmerName(booking.getFarmerName())
                .mobile(booking.getMobile())
                .village(booking.getVillage())
                .address(booking.getAddress())
                .providerId(provider.getId())
                .providerBusinessName(provider.getBusinessName())
                .serviceId(service.getId())
                .serviceName(service.getServiceName())
                .district(service.getDistrict())
                .price(service.getPrice())
                .unit(service.getUnit())
                .build();
    }
}
