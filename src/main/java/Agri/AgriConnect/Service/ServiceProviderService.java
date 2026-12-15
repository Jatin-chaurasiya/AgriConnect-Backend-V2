package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.ServiceProviderDashboardResponseDto;
import Agri.AgriConnect.Dto.ServiceProviderProfileDto;
import Agri.AgriConnect.Dto.ServiceProviderProfileUpdateDto;

public interface ServiceProviderService {

    ServiceProviderProfileDto getOwnProfile(String email);

    ServiceProviderProfileDto updateOwnProfile(String email, ServiceProviderProfileUpdateDto request);

    ServiceProviderDashboardResponseDto getDashboard(String email);
}
