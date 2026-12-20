package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerRequest;
import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponse;

public interface CropPlannerService {

    CropPlannerResponse generatePlanner(CropPlannerRequest request);
}
