package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceRequestDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceResponseDto;
import org.springframework.data.domain.Page;

public interface ServiceService {

    ServiceResponseDto addService(ServiceRequestDto request);

    Page<ServiceResponseDto> getMyServices(
            int page,
            int size,
            String keyword
    );
    Page<ServiceResponseDto> getAllServices(
            int page,
            int size,
            String keyword
    );
    ServiceResponseDto getServiceById(Long id);
    ServiceResponseDto getMyServiceById(Long id);
    ServiceResponseDto updateService(Long id, ServiceRequestDto request);
    ServiceResponseDto toggleServiceStatus(Long id, Boolean status, Boolean availability);
    void deleteService(Long id);
    void deleteService(Long id, String reason);
}