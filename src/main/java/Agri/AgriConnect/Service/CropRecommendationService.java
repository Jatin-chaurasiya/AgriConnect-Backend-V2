package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.CropRecommendationRequest;
import Agri.AgriConnect.Dto.CropRecommendationResponse;

public interface CropRecommendationService {

    CropRecommendationResponse recommendCrop(CropRecommendationRequest request);

}