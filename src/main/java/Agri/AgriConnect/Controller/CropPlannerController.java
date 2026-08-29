package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.CropPlannerRequest;
import Agri.AgriConnect.Service.CropPlannerService;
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
    public ResponseEntity<String> generatePlanner(
            @RequestBody CropPlannerRequest request) {

        String response =
                cropPlannerService.generatePlanner(request);

        return ResponseEntity.ok(response);
    }
}