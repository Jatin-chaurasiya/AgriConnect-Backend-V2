package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceRequestDto;
import Agri.AgriConnect.Dto.ServiceProviderDto.ServiceResponseDto;
import Agri.AgriConnect.Service.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/provider")
@RequiredArgsConstructor
public class ProviderServiceController {

    private final ServiceService serviceService;

    @PostMapping("/addService")
    public ResponseEntity<ServiceResponseDto> addService(
            @RequestBody ServiceRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceService.addService(request));
    }
    @GetMapping("/myServices")
    public ResponseEntity<Page<ServiceResponseDto>> getMyServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "") String keyword
    ) {
        return ResponseEntity.ok(
                serviceService.getMyServices(page, size, keyword));
    }
    @GetMapping("/service/{id}")
    public ResponseEntity<ServiceResponseDto> getMyServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceService.getMyServiceById(id));
    }

    @PatchMapping("/service/{id}/status")
    public ResponseEntity<ServiceResponseDto> toggleServiceStatus(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Boolean availability) {
        return ResponseEntity.ok(serviceService.toggleServiceStatus(id, status, availability));
    }

    @PutMapping("/updateService/{id}")
    public ResponseEntity<ServiceResponseDto> updateService(
            @PathVariable Long id,
            @RequestBody ServiceRequestDto request) {

        return ResponseEntity.ok(serviceService.updateService(id, request));
    }
    @DeleteMapping("/deleteService/{id}")
    public ResponseEntity<String> deleteService(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {

        serviceService.deleteService(id, reason);

        return ResponseEntity.ok("Service deleted successfully.");
    }
}