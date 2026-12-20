package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.FarmerDto.FarmerDashboardResponseDto;
import Agri.AgriConnect.Service.FarmerDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/farmer")
@RequiredArgsConstructor
public class FarmerDashboardController {

    private final FarmerDashboardService farmerDashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<FarmerDashboardResponseDto> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(farmerDashboardService.getDashboard(authentication.getName()));
    }
}
