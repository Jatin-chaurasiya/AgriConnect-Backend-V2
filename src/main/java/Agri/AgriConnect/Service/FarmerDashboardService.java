package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDashboardResponseDto;

public interface FarmerDashboardService {

    FarmerDashboardResponseDto getDashboard(String email);
}
