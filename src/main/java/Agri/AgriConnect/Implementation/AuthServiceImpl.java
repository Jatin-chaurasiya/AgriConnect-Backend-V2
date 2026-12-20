package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.AuthResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.LoginRequestDto;
import Agri.AgriConnect.Dto.FarmerDto.MessageResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.RegisterRequestDto;
import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Entity.tbl_provider_details;
import Agri.AgriConnect.Enum.Role;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Repository.ProviderDetailsRepository;
import Agri.AgriConnect.Service.AuthService;
import Agri.AgriConnect.Service.EmailService;
import Agri.AgriConnect.Util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ProfileRepository profileRepository;
    private final ProviderDetailsRepository providerDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Override
    @Transactional
    public MessageResponseDto register(RegisterRequestDto request) {
        if (request.getRole() == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Role is required.");
        }
        return registerForRole(request, request.getRole());
    }

    @Override
    @Transactional
    public MessageResponseDto registerForRole(RegisterRequestDto request, Role targetRole) {
        if (targetRole == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Role is required.");
        }
        if (targetRole == Role.ADMIN) {
            throw new CropPlannerException(HttpStatus.FORBIDDEN, "Admin registration is not allowed.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Email is required.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Password is required.");
        }

        if (targetRole == Role.PROVIDER) {
            validateProviderFields(request);
        }

        Optional<tbl_profiles> existingOpt = profileRepository.findByEmail(request.getEmail().trim());
        if (existingOpt.isPresent()) {
            return addRoleToExistingProfile(existingOpt.get(), request, targetRole);
        }

        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Username is required.");
        }
        if (profileRepository.existsByUsername(request.getUsername().trim())) {
            throw new CropPlannerException(HttpStatus.CONFLICT, "Username already exists.");
        }

        String language = (request.getLanguage() == null || request.getLanguage().isBlank())
                ? "en"
                : request.getLanguage().trim();

        tbl_profiles profile = tbl_profiles.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .language(language)
                .role(targetRole)
                .profileImageUrl(request.getProfileImageUrl())
                .build();
        profile.addRole(targetRole);
        profile = profileRepository.save(profile);

        if (targetRole == Role.PROVIDER) {
            tbl_provider_details provider = tbl_provider_details.builder()
                    .profile(profile)
                    .businessName(request.getBusinessName().trim())
                    .phone(request.getPhone().trim())
                    .address(request.getAddress().trim())
                    .verified(false)
                    .build();
            providerDetailsRepository.save(provider);
            emailService.sendProviderRegistrationEmail(profile.getEmail(), provider.getBusinessName());
        } else {
            emailService.sendFarmerRegistrationEmail(profile.getEmail(), profile.getUsername());
        }

        return new MessageResponseDto("User registered successfully");
    }

    private MessageResponseDto addRoleToExistingProfile(
            tbl_profiles existing,
            RegisterRequestDto request,
            Role targetRole) {

        if (!passwordEncoder.matches(request.getPassword(), existing.getPassword())) {
            throw new CropPlannerException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists. Provide the matching account password to add this role."
            );
        }

        if (targetRole == Role.FARMER) {
            if (existing.hasRole(Role.FARMER)) {
                throw new CropPlannerException(HttpStatus.CONFLICT, "Farmer account already exists for this email.");
            }
            existing.addRole(Role.FARMER);
            profileRepository.save(existing);
            emailService.sendFarmerRegistrationEmail(existing.getEmail(), existing.getUsername());
            return new MessageResponseDto("Farmer role linked to existing account successfully");
        }

        if (targetRole == Role.PROVIDER) {
            if (existing.hasRole(Role.PROVIDER) || providerDetailsRepository.findByProfile(existing).isPresent()) {
                throw new CropPlannerException(HttpStatus.CONFLICT, "Service Provider account already exists for this email.");
            }
            existing.addRole(Role.PROVIDER);
            profileRepository.save(existing);

            tbl_provider_details provider = tbl_provider_details.builder()
                    .profile(existing)
                    .businessName(request.getBusinessName().trim())
                    .phone(request.getPhone().trim())
                    .address(request.getAddress().trim())
                    .verified(false)
                    .build();
            providerDetailsRepository.save(provider);
            emailService.sendProviderRegistrationEmail(existing.getEmail(), provider.getBusinessName());
            return new MessageResponseDto("Service Provider role linked to existing account successfully");
        }

        throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Unsupported role for registration.");
    }

    private void validateProviderFields(RegisterRequestDto request) {
        if (request.getBusinessName() == null || request.getBusinessName().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Business Name is required.");
        }
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Phone Number is required.");
        }
        if (request.getAddress() == null || request.getAddress().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Address is required.");
        }
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        if (request.getRole() == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Role is required.");
        }
        return loginForRole(request, request.getRole());
    }

    @Override
    public AuthResponseDto loginForRole(LoginRequestDto request, Role targetRole) {
        if (targetRole == null) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Login role is required.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Email and password are required.");
        }

        tbl_profiles profile = profileRepository.findByEmail(request.getEmail().trim())
                .orElseThrow(() -> new CropPlannerException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), profile.getPassword())) {
            throw new CropPlannerException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!profile.isAccountActive()) {
            throw new CropPlannerException(HttpStatus.FORBIDDEN, "Account is deactivated. Please contact administrator.");
        }

        Optional<tbl_provider_details> providerOpt = providerDetailsRepository.findByProfile(profile);
        boolean isProvider = providerOpt.isPresent();

        if (targetRole == Role.FARMER) {
            if (!profile.hasRole(Role.FARMER)) {
                throw new CropPlannerException(HttpStatus.FORBIDDEN, "This account is not registered as a Farmer.");
            }
        } else if (targetRole == Role.PROVIDER) {
            if (!isProvider && !profile.hasRole(Role.PROVIDER)) {
                throw new CropPlannerException(HttpStatus.FORBIDDEN, "This account is not registered as a Service Provider.");
            }
            if (!isProvider) {
                throw new CropPlannerException(HttpStatus.FORBIDDEN, "Service Provider profile is missing for this account.");
            }
        } else if (targetRole == Role.ADMIN) {
            if (!profile.hasRole(Role.ADMIN)) {
                throw new CropPlannerException(HttpStatus.FORBIDDEN, "This account is not registered as an Admin.");
            }
        }

        Long providerId = providerOpt.map(tbl_provider_details::getId).orElse(null);
        String token = jwtUtil.generateToken(profile.getEmail(), profile.getId(), targetRole, providerId);

        return new AuthResponseDto(
                token,
                profile.getUsername(),
                targetRole,
                isProvider,
                profile.getId(),
                providerId
        );
    }
}
