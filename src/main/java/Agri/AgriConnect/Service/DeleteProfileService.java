package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.DeleteAccountRequestDto;
import Agri.AgriConnect.Dto.FarmerDto.DeleteAccountResponseDto;

public interface DeleteProfileService {

    DeleteAccountResponseDto deleteFarmerAccount(
            String email,
            DeleteAccountRequestDto request
    );

    DeleteAccountResponseDto deleteProviderAccount(
            String email,
            DeleteAccountRequestDto request
    );

}