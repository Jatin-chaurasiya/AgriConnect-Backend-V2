package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceRequestDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceResponseDto;
import Agri.AgriConnect.Entity.ServiceEntity;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Entity.tbl_provider_details;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Enum.VerificationStatus;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.BookingRepository;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Repository.ProviderDetailsRepository;
import Agri.AgriConnect.Repository.ServiceRepository;
import Agri.AgriConnect.Service.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;
    private final ProfileRepository profileRepository;
    private final ProviderDetailsRepository providerDetailsRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public ServiceResponseDto addService(ServiceRequestDto request) {
        tbl_provider_details provider = getVerifiedActiveProvider();

        if (serviceRepository.findByProviderAndServiceNameIgnoreCaseAndDeletedFalse(
                provider, request.getServiceName()).isPresent()) {
            throw new CropPlannerException(HttpStatus.CONFLICT, "Service already exists");
        }

        ServiceEntity service = convertToEntity(request, provider);
        ServiceEntity savedService = serviceRepository.save(service);
        return convertToResponse(savedService);
    }

    @Override
    public Page<ServiceResponseDto> getAllServices(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ServiceEntity> services;
        if (keyword == null || keyword.trim().isEmpty()) {
            services = serviceRepository.findByDeletedFalseAndStatusTrueAndAvailabilityTrue(pageable);
        } else {
            services = serviceRepository.searchServices(keyword, pageable);
        }
        return services.map(this::convertToResponse);
    }

    @Override
    public Page<ServiceResponseDto> getMyServices(int page, int size, String keyword) {
        tbl_provider_details provider = getAuthenticatedProvider();
        Pageable pageable = PageRequest.of(page, size);
        Page<ServiceEntity> services;
        if (keyword == null || keyword.trim().isEmpty()) {
            services = serviceRepository.findByProviderAndDeletedFalse(provider, pageable);
        } else {
            services = serviceRepository.findByProviderAndDeletedFalseAndServiceNameContainingIgnoreCase(
                    provider, keyword, pageable);
        }
        return services.map(this::convertToResponse);
    }

    @Override
    public ServiceResponseDto getServiceById(Long id) {
        ServiceEntity service = serviceRepository.findById(id)
                .filter(s -> !Boolean.TRUE.equals(s.getDeleted()))
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Service not found"));
        return convertToResponse(service);
    }

    @Override
    public ServiceResponseDto getMyServiceById(Long id) {
        tbl_provider_details provider = getAuthenticatedProvider();
        ServiceEntity service = serviceRepository.findByIdAndProviderAndDeletedFalse(id, provider)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Service not found or you are not authorized to view it."));
        return convertToResponse(service);
    }

    @Override
    @Transactional
    public ServiceResponseDto toggleServiceStatus(Long id, Boolean status, Boolean availability) {
        tbl_provider_details provider = getVerifiedActiveProvider();
        ServiceEntity service = serviceRepository.findByIdAndProviderAndDeletedFalse(id, provider)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Service not found or you are not authorized to update it."));

        // Prevent provider from re-enabling an Admin-disabled service without Admin action
        if (Boolean.TRUE.equals(status) && service.getDisabledBy() != null) {
            throw new CropPlannerException(
                    HttpStatus.FORBIDDEN,
                    "This service was disabled by an administrator and cannot be re-enabled by the provider.");
        }

        if (status != null) {
            service.setStatus(status);
        }
        if (availability != null) {
            service.setAvailability(availability);
        }

        return convertToResponse(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public ServiceResponseDto updateService(Long id, ServiceRequestDto request) {
        tbl_provider_details provider = getVerifiedActiveProvider();
        ServiceEntity service = serviceRepository.findByIdAndProviderAndDeletedFalse(id, provider)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Service not found or you are not authorized to update it."));

        service.setServiceName(request.getServiceName());
        service.setCategory(request.getCategory());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setUnit(request.getUnit());
        service.setDistrict(request.getDistrict());
        service.setExperience(request.getExperience());
        service.setImageUrl(request.getImageUrl());
        if (request.getAvailability() != null) {
            service.setAvailability(request.getAvailability());
        }

        return convertToResponse(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        deleteService(id, null);
    }

    @Override
    @Transactional
    public void deleteService(Long id, String reason) {
        tbl_provider_details provider = getAuthenticatedProvider();
        ServiceEntity service = serviceRepository.findByIdAndProviderAndDeletedFalse(id, provider)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Service not found or you are not authorized to delete it."));

        boolean hasActiveBookings = bookingRepository.existsByServiceAndStatusIn(
                service,
                List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED)
        );
        if (hasActiveBookings) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete service while pending or accepted bookings exist.");
        }

        boolean hasAnyBookings = bookingRepository.existsByService(service);
        if (hasAnyBookings) {
            // Preserve booking history and foreign-key integrity via soft delete
            service.setDeleted(true);
            service.setStatus(false);
            service.setAvailability(false);
            service.setDeletedBy(provider.getProfile().getEmail());
            service.setDeletedAt(LocalDateTime.now());
            service.setDeletedReason(reason != null && !reason.isBlank()
                    ? reason.trim()
                    : "Deleted by service provider");
            serviceRepository.save(service);
        } else {
            serviceRepository.delete(service);
        }
    }

    private tbl_provider_details getAuthenticatedProvider() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        tbl_profiles profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Profile not found"));

        if (!profile.isAccountActive()) {
            throw new CropPlannerException(HttpStatus.FORBIDDEN, "Your provider account is deactivated.");
        }

        return providerDetailsRepository.findByProfile(profile)
                .orElseThrow(() -> new CropPlannerException(HttpStatus.NOT_FOUND, "Provider details not found"));
    }

    private tbl_provider_details getVerifiedActiveProvider() {
        tbl_provider_details provider = getAuthenticatedProvider();
        if (provider.getEffectiveVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new CropPlannerException(
                    HttpStatus.FORBIDDEN,
                    "Service provider account must be verified by Admin before managing services.");
        }
        return provider;
    }

    private ServiceEntity convertToEntity(ServiceRequestDto request, tbl_provider_details provider) {
        return ServiceEntity.builder()
                .provider(provider)
                .serviceName(request.getServiceName())
                .category(request.getCategory())
                .description(request.getDescription())
                .price(request.getPrice())
                .unit(request.getUnit())
                .district(request.getDistrict())
                .experience(request.getExperience())
                .imageUrl(request.getImageUrl())
                .availability(request.getAvailability() != null ? request.getAvailability() : true)
                .status(true)
                .deleted(false)
                .build();
    }

    private ServiceResponseDto convertToResponse(ServiceEntity service) {
        return ServiceResponseDto.builder()
                .id(service.getId())
                .serviceName(service.getServiceName())
                .category(service.getCategory())
                .description(service.getDescription())
                .price(service.getPrice())
                .unit(service.getUnit())
                .district(service.getDistrict())
                .experience(service.getExperience())
                .imageUrl(service.getImageUrl())
                .availability(service.getAvailability())
                .providerName(service.getProvider().getBusinessName())
                .build();
    }
}
