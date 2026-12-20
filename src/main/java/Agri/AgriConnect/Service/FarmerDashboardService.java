package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.FarmerDashboardResponseDto;

public interface FarmerDashboardService {

    FarmerDashboardResponseDto getDashboard(String email);
}
