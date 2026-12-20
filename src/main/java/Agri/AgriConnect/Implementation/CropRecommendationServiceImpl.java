package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.CropRecommendationRequest;
import Agri.AgriConnect.Dto.FarmerDto.CropRecommendationResponse;
import Agri.AgriConnect.Dto.FarmerDto.WeatherResponse;
import Agri.AgriConnect.Service.CropRecommendationService;
import Agri.AgriConnect.Service.DistrictRainfallService;
import Agri.AgriConnect.Service.WeatherService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class CropRecommendationServiceImpl
        implements CropRecommendationService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private DistrictRainfallService districtRainfallService;

    @Value("${fastapi.base-url}")
    private String fastApiUrl;

    @Override
    public CropRecommendationResponse recommendCrop(
            CropRecommendationRequest request) {

        // ==========================================
        // 1. GET WEATHER DATA
        // ==========================================

        WeatherResponse weather =
                weatherService.getWeatherData(
                        request.getState(),
                        request.getDistrict(),
                        request.getVillage()
                );

        // ==========================================
        // 2. AUTOMATIC TEMPERATURE + HUMIDITY
        // ==========================================

        request.setTemperature(
                weather.getTemperature()
        );

        request.setHumidity(
                (double) weather.getHumidity()
        );

        // ==========================================
        // 3. AUTOMATIC RAINFALL FROM CSV
        // ==========================================

        Double rainfall =
                districtRainfallService.getRainfall(
                        request.getState(),
                        request.getDistrict(),
                        request.getSeason()
                );

        request.setRainfall(rainfall);

        // ==========================================
        // 4. SEND FINAL DATA TO FASTAPI
        // ==========================================

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CropRecommendationRequest> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<CropRecommendationResponse> response =
                restTemplate.postForEntity(
                        fastApiUrl + "/predict",
                        entity,
                        CropRecommendationResponse.class
                );

        return response.getBody();
    }
}