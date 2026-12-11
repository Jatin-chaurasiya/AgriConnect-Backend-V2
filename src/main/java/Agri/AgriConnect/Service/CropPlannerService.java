package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.CropPlannerRequest;
import Agri.AgriConnect.Dto.CropPlannerResponse;

public interface CropPlannerService {

    CropPlannerResponse generatePlanner(CropPlannerRequest request);
}
