package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.AdminDto.*;
import Agri.AgriConnect.Dto.FarmerDto.MessageResponseDto;
import Agri.AgriConnect.Enum.BookingStatus;
import Agri.AgriConnect.Enum.VerificationStatus;
import Agri.AgriConnect.Service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponseDto> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    // ================= Farmer Management =================

    @GetMapping("/farmers")
    public ResponseEntity<Page<AdminFarmerDto>> getAllFarmers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllFarmers(keyword, active, page, size));
    }

    @GetMapping("/farmers/{farmerId}")
    public ResponseEntity<AdminFarmerDto> getFarmerDetails(@PathVariable Long farmerId) {
        return ResponseEntity.ok(adminService.getFarmerDetails(farmerId));
    }

    @PatchMapping("/farmers/{farmerId}/status")
    public ResponseEntity<AdminFarmerDto> updateFarmerStatus(
            @PathVariable Long farmerId,
            @RequestParam boolean active,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        String effectiveReason = resolveReason(reason, body);
        return ResponseEntity.ok(adminService.updateFarmerStatus(farmerId, active, effectiveReason));
    }

    @GetMapping("/farmers/{farmerId}/bookings")
    public ResponseEntity<Page<AdminBookingResponseDto>> getFarmerBookings(
            @PathVariable Long farmerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getFarmerBookings(farmerId, page, size));
    }

    // ================= Service Provider Management =================

    @GetMapping("/service-providers")
    public ResponseEntity<Page<AdminProviderDto>> getAllServiceProviders(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(required = false) VerificationStatus verificationStatus,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllServiceProviders(
                keyword, verified, verificationStatus, active, page, size));
    }

    @GetMapping("/service-providers/{providerId}")
    public ResponseEntity<AdminProviderDto> getServiceProviderDetails(@PathVariable Long providerId) {
        return ResponseEntity.ok(adminService.getServiceProviderDetails(providerId));
    }

    @GetMapping("/service-providers/{providerId}/services")
    public ResponseEntity<Page<AdminServiceDto>> getProviderServices(
            @PathVariable Long providerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getProviderServices(providerId, page, size));
    }

    @PatchMapping("/service-providers/{providerId}/verify")
    public ResponseEntity<AdminProviderDto> verifyProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(adminService.verifyProvider(providerId));
    }

    @PatchMapping("/service-providers/{providerId}/reject")
    public ResponseEntity<AdminProviderDto> rejectProvider(
            @PathVariable Long providerId,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.rejectProvider(providerId, resolveReason(reason, body)));
    }

    @PatchMapping("/service-providers/{providerId}/activate")
    public ResponseEntity<AdminProviderDto> activateProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(adminService.activateProvider(providerId));
    }

    @PatchMapping("/service-providers/{providerId}/deactivate")
    public ResponseEntity<AdminProviderDto> deactivateProvider(
            @PathVariable Long providerId,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.deactivateProvider(providerId, resolveReason(reason, body)));
    }

    @PatchMapping("/service-providers/{providerId}/status")
    public ResponseEntity<AdminProviderDto> updateProviderStatus(
            @PathVariable Long providerId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.updateProviderStatus(
                providerId, active, verified, resolveReason(reason, body)));
    }

    @GetMapping("/service-providers/{providerId}/activity")
    public ResponseEntity<AdminProviderActivityDto> getProviderActivity(@PathVariable Long providerId) {
        return ResponseEntity.ok(adminService.getProviderActivity(providerId));
    }

    // ================= Service Management =================

    @GetMapping("/services")
    public ResponseEntity<Page<AdminServiceDto>> getAllServices(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Boolean availability,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllServices(
                keyword, status, availability, includeDeleted, page, size));
    }

    @GetMapping("/services/{serviceId}")
    public ResponseEntity<AdminServiceDto> getServiceDetails(@PathVariable Long serviceId) {
        return ResponseEntity.ok(adminService.getServiceDetails(serviceId));
    }

    @PatchMapping("/services/{serviceId}/disable")
    public ResponseEntity<AdminServiceDto> disableService(
            @PathVariable Long serviceId,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.disableService(serviceId, resolveReason(reason, body)));
    }

    @PatchMapping("/services/{serviceId}/enable")
    public ResponseEntity<AdminServiceDto> enableService(@PathVariable Long serviceId) {
        return ResponseEntity.ok(adminService.enableService(serviceId));
    }

    @PatchMapping("/services/{serviceId}/status")
    public ResponseEntity<AdminServiceDto> updateServiceStatus(
            @PathVariable Long serviceId,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Boolean availability,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.updateServiceStatus(
                serviceId, status, availability, resolveReason(reason, body)));
    }

    @DeleteMapping("/services/{serviceId}")
    public ResponseEntity<MessageResponseDto> deleteServiceByAdmin(
            @PathVariable Long serviceId,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        adminService.deleteServiceByAdmin(serviceId, resolveReason(reason, body));
        return ResponseEntity.ok(new MessageResponseDto("Service removed successfully."));
    }

    // ================= Booking Management =================

    @GetMapping("/bookings")
    public ResponseEntity<Page<AdminBookingResponseDto>> getAllBookings(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllBookings(status, page, size));
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<AdminBookingResponseDto> getBookingDetails(@PathVariable Long bookingId) {
        return ResponseEntity.ok(adminService.getBookingDetails(bookingId));
    }

    @PatchMapping("/bookings/{bookingId}/cancel")
    public ResponseEntity<AdminBookingResponseDto> cancelBookingByAdmin(
            @PathVariable Long bookingId,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) AdminReasonRequestDto body) {
        return ResponseEntity.ok(adminService.cancelBookingByAdmin(bookingId, resolveReason(reason, body)));
    }

    private String resolveReason(String queryReason, AdminReasonRequestDto body) {
        if (queryReason != null && !queryReason.isBlank()) {
            return queryReason;
        }
        return body != null ? body.getReason() : null;
    }
}
