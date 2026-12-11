package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.CropPlannerResponse;

public interface GeminiService {

    String generateText(String prompt);

    CropPlannerResponse generateCropPlan(String prompt);
}
