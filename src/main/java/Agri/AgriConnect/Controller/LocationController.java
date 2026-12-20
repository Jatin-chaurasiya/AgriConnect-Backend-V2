package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.LgdDataDto.LgdDistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdStateDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdSubdistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.VillageResponseDTO;
import Agri.AgriConnect.Service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping("/states")
    public ResponseEntity<List<LgdStateDto>> getAllStates() {
        return ResponseEntity.ok(locationService.getAllStates());
    }

    @GetMapping("/districts/{stateCode}")
    public ResponseEntity<List<LgdDistrictDto>> getDistrictsByState(@PathVariable Integer stateCode) {
        return ResponseEntity.ok(locationService.getDistrictsByState(stateCode));
    }

    @GetMapping("/subdistricts/{districtCode}")
    public ResponseEntity<List<LgdSubdistrictDto>> getSubdistrictsByDistrict(@PathVariable Integer districtCode) {
        return ResponseEntity.ok(locationService.getSubdistrictsByDistrict(districtCode));
    }

    @GetMapping("/subdistricts/by-state/{stateCode}")
    public ResponseEntity<List<LgdSubdistrictDto>> getSubdistrictsByState(@PathVariable Integer stateCode) {
        return ResponseEntity.ok(locationService.getSubdistrictsByState(stateCode));
    }

    @GetMapping("/villages")
    public ResponseEntity<VillageResponseDTO> getVillages(
            @RequestParam Integer stateCode,
            @RequestParam(defaultValue = "0") Integer offset,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(locationService.getVillagesByState(stateCode, offset, limit));
    }
}
