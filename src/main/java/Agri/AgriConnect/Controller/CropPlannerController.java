package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerRequest;
import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponse;
import Agri.AgriConnect.Service.CropPlannerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crop-planner")
public class CropPlannerController {

    private final CropPlannerService cropPlannerService;

    public CropPlannerController(CropPlannerService cropPlannerService) {
        this.cropPlannerService = cropPlannerService;
    }

    @PostMapping("/generate")
    public ResponseEntity<CropPlannerResponse> generatePlanner(
            @Valid @RequestBody CropPlannerRequest request) {

        CropPlannerResponse response = cropPlannerService.generatePlanner(request);
        return ResponseEntity.ok(response);
    }
}
