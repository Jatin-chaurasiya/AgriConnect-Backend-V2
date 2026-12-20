package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.CropRecommendationRequest;
import Agri.AgriConnect.Dto.FarmerDto.CropRecommendationResponse;

public interface CropRecommendationService {

    CropRecommendationResponse recommendCrop(CropRecommendationRequest request);

}