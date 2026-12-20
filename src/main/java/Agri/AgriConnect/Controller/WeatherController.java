package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.FarmerDto.WeatherResponse;
import Agri.AgriConnect.Dto.LgdDataDto.LgdDistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdStateDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdSubdistrictDto;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Service.LocationService;
import Agri.AgriConnect.Service.WeatherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
@CrossOrigin
public class WeatherController {

    private final WeatherService weatherService;
    private final LocationService locationService;

    public WeatherController(WeatherService weatherService, LocationService locationService) {
        this.weatherService = weatherService;
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<WeatherResponse> getWeather(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer stateCode,
            @RequestParam(required = false) Integer districtCode,
            @RequestParam(required = false) Integer subdistrictCode,
            @RequestParam(required = false) String village) {

        String resolvedState = state;
        String resolvedCity = city;

        if (stateCode != null) {
            LgdStateDto stateDto = locationService.getStateByCode(stateCode);
            resolvedState = stateDto.getStateNameEnglish();
        }
        if (districtCode != null) {
            LgdDistrictDto districtDto = locationService.getDistrictByCode(districtCode);
            resolvedCity = districtDto.getDistrictNameEnglish();
            if (resolvedState == null || resolvedState.isBlank()) {
                resolvedState = locationService.getStateByCode(districtDto.getStateCode()).getStateNameEnglish();
            }
        }
        if (subdistrictCode != null) {
            // Validate subdistrictCode without treating subdistrict name as city for OpenWeather
            LgdSubdistrictDto subdistrictDto = locationService.getSubdistrictByCode(subdistrictCode);
            if (resolvedCity == null || resolvedCity.isBlank()) {
                resolvedCity = locationService.getDistrictByCode(subdistrictDto.getDistrictCode()).getDistrictNameEnglish();
            }
            if (resolvedState == null || resolvedState.isBlank()) {
                resolvedState = locationService.getStateByCode(subdistrictDto.getStateCode()).getStateNameEnglish();
            }
        }

        if (resolvedState == null || resolvedState.isBlank() || resolvedCity == null || resolvedCity.isBlank()) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    "Provide either state/city or LGD stateCode/districtCode.");
        }

        return ResponseEntity.ok(
                weatherService.getWeatherData(resolvedState, resolvedCity, village)
        );
    }
    @GetMapping("/test")
    public String test() {
        return "Weather Working";
    }
    @GetMapping("/debug")
    public String debug() {
        try {
            weatherService.getWeatherData(
                    "Uttar Pradesh",
                    "Lucknow",
                    null
            );
            return "SUCCESS";
        } catch (Exception e) {
            return e.toString();
        }
    }
}