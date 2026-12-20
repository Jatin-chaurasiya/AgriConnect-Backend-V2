package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderDashboardResponseDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileUpdateDto;
import Agri.AgriConnect.Service.ServiceProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/provider", "/service-provider"})
@RequiredArgsConstructor
public class ServiceProviderController {

    private final ServiceProviderService serviceProviderService;

    @GetMapping("/profile")
    public ResponseEntity<ServiceProviderProfileDto> getOwnProfile(Authentication authentication) {
        return ResponseEntity.ok(serviceProviderService.getOwnProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<ServiceProviderProfileDto> updateOwnProfile(
            Authentication authentication,
            @Valid @RequestBody ServiceProviderProfileUpdateDto request) {
        return ResponseEntity.ok(serviceProviderService.updateOwnProfile(authentication.getName(), request));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ServiceProviderDashboardResponseDto> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(serviceProviderService.getDashboard(authentication.getName()));
    }
}
