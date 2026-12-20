package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderDashboardResponseDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceProviderProfileUpdateDto;

public interface ServiceProviderService {

    ServiceProviderProfileDto getOwnProfile(String email);

    ServiceProviderProfileDto updateOwnProfile(String email, ServiceProviderProfileUpdateDto request);

    ServiceProviderDashboardResponseDto getDashboard(String email);
}
