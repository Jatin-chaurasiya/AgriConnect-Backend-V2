package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.CropProfileDto;

public interface CropProfileService {

    CropProfileDto getCropProfile(String cropName);
}