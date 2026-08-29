package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.CropPlannerRequest;

public interface CropPlannerService {

    String generatePlanner(CropPlannerRequest request);
}