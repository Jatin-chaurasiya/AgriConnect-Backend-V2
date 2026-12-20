package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.BecomeProviderRequestDto;
import Agri.AgriConnect.Dto.FarmerDto.BecomeProviderResponseDto;
import Agri.AgriConnect.Dto.FarmerDto.ProfileDto;

public interface ProfileService {

    ProfileDto getProfileByEmail(String email);

    ProfileDto updateProfile(String email, ProfileDto profileDto);
    BecomeProviderResponseDto becomeProvider(
            String email,
            BecomeProviderRequestDto request
    );
}
