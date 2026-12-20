package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.FarmerDto.AuthResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.LoginRequestDto;
import Agri.AgriConnect.Dto.FarmerDto.MessageResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.RegisterRequestDto;
import Agri.AgriConnect.Enum.Role;
import Agri.AgriConnect.Service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<MessageResponseDto> register(
            @RequestBody RegisterRequestDto request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/farmer/register")
    public ResponseEntity<MessageResponseDto> registerFarmer(
            @RequestBody RegisterRequestDto request) {
        return ResponseEntity.ok(authService.registerForRole(request, Role.FARMER));
    }

    @PostMapping("/farmer/login")
    public ResponseEntity<AuthResponseDto> loginFarmer(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.loginForRole(request, Role.FARMER));
    }

    @PostMapping("/service-provider/register")
    public ResponseEntity<MessageResponseDto> registerServiceProvider(
            @RequestBody RegisterRequestDto request) {
        return ResponseEntity.ok(authService.registerForRole(request, Role.PROVIDER));
    }

    @PostMapping("/service-provider/login")
    public ResponseEntity<AuthResponseDto> loginServiceProvider(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.loginForRole(request, Role.PROVIDER));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<AuthResponseDto> loginAdmin(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.loginForRole(request, Role.ADMIN));
    }
}
