package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.CropProfileDto;

public interface CropProfileService {

    CropProfileDto getCropProfile(String cropName);
}