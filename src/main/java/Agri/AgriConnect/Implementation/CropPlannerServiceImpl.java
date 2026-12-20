package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerRequest;
import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponse;
import Agri.AgriConnect.Dto.FarmerDto.CropProfileDto;
import Agri.AgriConnect.Dto.FarmerDto.WeatherResponse;
import Agri.AgriConnect.Entity.LgdDistrict;
import Agri.AgriConnect.Entity.LgdState;
import Agri.AgriConnect.Entity.LgdSubdistrict;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.LgdDistrictRepository;
import Agri.AgriConnect.Repository.LgdStateRepository;
import Agri.AgriConnect.Repository.LgdSubdistrictRepository;
import Agri.AgriConnect.Service.CropPlannerService;
import Agri.AgriConnect.Service.CropProfileService;
import Agri.AgriConnect.Service.DistrictRainfallService;
import Agri.AgriConnect.Service.GeminiService;
import Agri.AgriConnect.Service.WeatherService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class CropPlannerServiceImpl implements CropPlannerService {

    private static final Map<String, Integer> IRRIGATION_LEVELS = Map.of(
            "low", 1,
            "moderate", 2,
            "medium", 2,
            "high", 3);

    private final GeminiService geminiService;
    private final CropProfileService cropProfileService;
    private final WeatherService weatherService;
    private final DistrictRainfallService districtRainfallService;
    private final LgdStateRepository lgdStateRepository;
    private final LgdDistrictRepository lgdDistrictRepository;
    private final LgdSubdistrictRepository lgdSubdistrictRepository;

    public CropPlannerServiceImpl(
            GeminiService geminiService,
            CropProfileService cropProfileService,
            WeatherService weatherService,
            DistrictRainfallService districtRainfallService,
            LgdStateRepository lgdStateRepository,
            LgdDistrictRepository lgdDistrictRepository,
            LgdSubdistrictRepository lgdSubdistrictRepository) {
        this.geminiService = geminiService;
        this.cropProfileService = cropProfileService;
        this.weatherService = weatherService;
        this.districtRainfallService = districtRainfallService;
        this.lgdStateRepository = lgdStateRepository;
        this.lgdDistrictRepository = lgdDistrictRepository;
        this.lgdSubdistrictRepository = lgdSubdistrictRepository;
    }

    @Override
    public CropPlannerResponse generatePlanner(CropPlannerRequest request) {
        validateSelectedCropContext(request);
        resolveFarmerLocation(request);
        resolveWeatherDetails(request);

        CropProfileDto profile = cropProfileService.getCropProfile(request.getSelectedCrop());
        ConditionComparison comparison = compareConditions(request, profile);

        String prompt = buildPrompt(request, profile, comparison);
        CropPlannerResponse response = geminiService.generateCropPlan(prompt);

        response.setSelectedCrop(profile.getCropName());
        mergeConditionAnalysis(response, comparison);
        return response;
    }

    private void resolveWeatherDetails(CropPlannerRequest request) {
        CropPlannerRequest.FarmerDetails farmer = request.getFarmerDetails();
        CropPlannerRequest.WeatherDetails weather = request.getWeatherDetails();
        if (weather == null) {
            weather = new CropPlannerRequest.WeatherDetails();
            request.setWeatherDetails(weather);
        }

        if (weather.getTemperature() == null || weather.getHumidity() == null) {
            WeatherResponse liveWeather = weatherService.getWeatherData(
                    farmer.getState(),
                    farmer.getDistrict(),
                    farmer.getVillage());
            if (weather.getTemperature() == null) {
                weather.setTemperature(liveWeather.getTemperature());
            }
            if (weather.getHumidity() == null) {
                weather.setHumidity((double) liveWeather.getHumidity());
            }
        }

        if (weather.getRainfall() == null) {
            Double rainfall = districtRainfallService.getRainfall(
                    farmer.getState(),
                    farmer.getDistrict(),
                    farmer.getSeason());
            weather.setRainfall(rainfall);
        }
    }

    private void resolveFarmerLocation(CropPlannerRequest request) {
        CropPlannerRequest.FarmerDetails farmer = request.getFarmerDetails();

        if (farmer.getStateCode() != null) {
            LgdState state = lgdStateRepository.findByStateCode(farmer.getStateCode())
                    .orElseThrow(() -> new CropPlannerException(
                            HttpStatus.NOT_FOUND,
                            "State not found for LGD stateCode: " + farmer.getStateCode()));
            farmer.setState(state.getStateNameEnglish());
        } else if (farmer.getState() == null || farmer.getState().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "State or stateCode is required");
        }

        if (farmer.getDistrictCode() != null) {
            LgdDistrict district = lgdDistrictRepository.findByDistrictCode(farmer.getDistrictCode())
                    .orElseThrow(() -> new CropPlannerException(
                            HttpStatus.NOT_FOUND,
                            "District not found for LGD districtCode: " + farmer.getDistrictCode()));
            if (farmer.getStateCode() != null && !farmer.getStateCode().equals(district.getStateCode())) {
                throw new CropPlannerException(
                        HttpStatus.BAD_REQUEST,
                        "District code " + farmer.getDistrictCode() + " does not belong to state code " + farmer.getStateCode());
            }
            farmer.setDistrict(district.getDistrictNameEnglish());
        } else if (farmer.getDistrict() == null || farmer.getDistrict().isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "District or districtCode is required");
        }

        if (farmer.getSubdistrictCode() != null) {
            LgdSubdistrict subdistrict = lgdSubdistrictRepository.findBySubdistrictCode(farmer.getSubdistrictCode())
                    .orElseThrow(() -> new CropPlannerException(
                            HttpStatus.NOT_FOUND,
                            "Subdistrict not found for LGD subdistrictCode: " + farmer.getSubdistrictCode()));
            if (farmer.getDistrictCode() != null && !farmer.getDistrictCode().equals(subdistrict.getDistrictCode())) {
                throw new CropPlannerException(
                        HttpStatus.BAD_REQUEST,
                        "Subdistrict code " + farmer.getSubdistrictCode() + " does not belong to district code " + farmer.getDistrictCode());
            }
            farmer.setSubdistrict(subdistrict.getSubdistrictNameEnglish());
        }
    }

    private void validateSelectedCropContext(CropPlannerRequest request) {
        List<String> recommended = request.getRecommendedCrops();
        if (recommended == null || recommended.isEmpty()) {
            return;
        }
        if (recommended.size() > 3) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    "Recommended crops list must contain at most 3 crops from the recommendation model");
        }

        String selected = request.getSelectedCrop().trim();
        boolean foundInTop3 = recommended.stream()
                .filter(c -> c != null && !c.isBlank())
                .anyMatch(c -> c.trim().equalsIgnoreCase(selected));

        if (!foundInTop3) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    "Selected crop '" + selected + "' does not belong to the top 3 recommended crops");
        }
    }

    private ConditionComparison compareConditions(CropPlannerRequest request, CropProfileDto profile) {
        CropPlannerRequest.FarmerDetails farmer = request.getFarmerDetails();
        CropPlannerRequest.WeatherDetails weather = request.getWeatherDetails();

        List<String> matching = new ArrayList<>();
        List<String> mismatching = new ArrayList<>();
        List<String> risks = new ArrayList<>();
        List<String> missingInfo = new ArrayList<>();
        List<String> precautions = new ArrayList<>();

        // 1. State suitability
        if (containsIgnoreCase(profile.getStates(), farmer.getState())) {
            matching.add("State (" + farmer.getState() + ") is among the suitable states for " + profile.getCropName());
        } else {
            mismatching.add("State (" + farmer.getState() + ") is outside the primary reference states ("
                    + profile.getStates() + ")");
            risks.add("Regional agro-climatic practices and local variety availability may differ in "
                    + farmer.getState());
            precautions.add("Consult the local KVK or state agriculture department for locally adapted varieties.");
        }

        // 2. Season suitability
        if (containsIgnoreCase(profile.getSeasons(), farmer.getSeason())) {
            matching.add("Season (" + farmer.getSeason() + ") matches the recommended season (" + profile.getSeasons()
                    + ")");
        } else {
            mismatching.add("Season (" + farmer.getSeason() + ") does not match the recommended season ("
                    + profile.getSeasons() + ")");
            risks.add("Off-season cultivation increases stress from temperature, photoperiod, and pest pressure");
        }

        // 3. Soil compatibility
        if (containsIgnoreCase(profile.getSoilTypes(), farmer.getSoilType())) {
            matching.add("Soil type (" + farmer.getSoilType() + ") is compatible (" + profile.getSoilTypes() + ")");
        } else {
            mismatching.add("Soil type (" + farmer.getSoilType() + ") differs from ideal soils ("
                    + profile.getSoilTypes() + ")");
            risks.add("Suboptimal water retention, drainage, or nutrient availability in " + farmer.getSoilType()
                    + " soil");
            precautions.add("Perform soil testing and amend organic matter/drainage as recommended by local experts.");
        }

        // 4. Irrigation compatibility
        compareIrrigation(farmer.getIrrigation(), profile.getIrrigation(), matching, mismatching, risks, precautions);

        // 5. Temperature range
        double temp = weather.getTemperature();
        if (temp >= profile.getTempMin() && temp <= profile.getTempMax()) {
            matching.add(String.format("Temperature (%.1f°C) is within the suitable range (%.1f–%.1f°C)",
                    temp, profile.getTempMin(), profile.getTempMax()));
        } else {
            mismatching.add(String.format("Temperature (%.1f°C) is outside the suitable range (%.1f–%.1f°C)",
                    temp, profile.getTempMin(), profile.getTempMax()));
            risks.add(temp < profile.getTempMin()
                    ? "Low temperature may delay germination and vegetative growth"
                    : "High temperature may cause heat stress, moisture loss, and flower drop");
        }

        // 6. Humidity range
        double humidity = weather.getHumidity();
        if (humidity >= profile.getHumidityMin() && humidity <= profile.getHumidityMax()) {
            matching.add(String.format("Humidity (%.1f%%) is within the suitable range (%.1f–%.1f%%)",
                    humidity, profile.getHumidityMin(), profile.getHumidityMax()));
        } else {
            mismatching.add(String.format("Humidity (%.1f%%) is outside the suitable range (%.1f–%.1f%%)",
                    humidity, profile.getHumidityMin(), profile.getHumidityMax()));
            risks.add(humidity > profile.getHumidityMax()
                    ? "Excess humidity increases fungal and bacterial disease risk"
                    : "Low humidity increases evapotranspiration and moisture stress");
        }

        // 7. Rainfall range
        double rainfall = weather.getRainfall();
        if (rainfall >= profile.getRainfallMin() && rainfall <= profile.getRainfallMax()) {
            matching.add(String.format("Rainfall (%.1f mm) is within the suitable range (%.1f–%.1f mm)",
                    rainfall, profile.getRainfallMin(), profile.getRainfallMax()));
        } else {
            mismatching.add(String.format("Rainfall (%.1f mm) is outside the suitable range (%.1f–%.1f mm)",
                    rainfall, profile.getRainfallMin(), profile.getRainfallMax()));
            risks.add(rainfall < profile.getRainfallMin()
                    ? "Rainfall deficit will require supplemental irrigation"
                    : "Excess rainfall may cause waterlogging and root rot; ensure field drainage");
        }

        // 8. Previous crop compatibility
        if (farmer.getPreviousCrop() == null || farmer.getPreviousCrop().isBlank()) {
            missingInfo.add(
                    "Previous crop was not provided; soil nutrient carryover and pest cycle risks cannot be verified.");
            precautions.add("Conduct a soil health test before finalizing basal fertilizer application.");
        } else if (containsIgnoreCase(profile.getPreviousCropSuitable(), farmer.getPreviousCrop())) {
            matching.add(
                    "Previous crop (" + farmer.getPreviousCrop() + ") is compatible with " + profile.getCropName());
        } else {
            mismatching
                    .add("Previous crop (" + farmer.getPreviousCrop() + ") is not listed among ideal preceding crops ("
                            + profile.getPreviousCropSuitable() + ")");
            risks.add("Potential nutrient depletion or shared pest/disease carryover from " + farmer.getPreviousCrop());
            precautions
                    .add("Inspect field residue, practice deep summer ploughing if needed, and consider soil testing.");
        }

        if (farmer.getVillage() == null || farmer.getVillage().isBlank()) {
            missingInfo
                    .add("Village name was not provided; micro-level local advisory is generalized to district level.");
        }

        return new ConditionComparison(matching, mismatching, risks, missingInfo, precautions);
    }

    private void compareIrrigation(
            String farmerIrrigation,
            String requiredIrrigation,
            List<String> matching,
            List<String> mismatching,
            List<String> risks,
            List<String> precautions) {

        Integer farmerLevel = IRRIGATION_LEVELS.get(farmerIrrigation.trim().toLowerCase(Locale.ROOT));
        Integer requiredLevel = IRRIGATION_LEVELS.get(requiredIrrigation.trim().toLowerCase(Locale.ROOT));

        if (farmerLevel != null && requiredLevel != null) {
            if (farmerLevel >= requiredLevel) {
                matching.add("Irrigation availability (" + farmerIrrigation + ") meets the crop requirement ("
                        + requiredIrrigation + ")");
            } else {
                mismatching.add("Irrigation availability (" + farmerIrrigation
                        + ") is lower than the crop requirement (" + requiredIrrigation + ")");
                risks.add(
                        "Insufficient water availability during critical growth stages may reduce crop establishment and yield");
                precautions.add(
                        "Plan moisture conservation (mulching, scheduling at critical stages) or verify supplemental water access.");
            }
        } else if (farmerIrrigation.trim().equalsIgnoreCase(requiredIrrigation.trim())) {
            matching.add("Irrigation availability (" + farmerIrrigation + ") matches the crop requirement ("
                    + requiredIrrigation + ")");
        } else {
            mismatching.add("Irrigation availability (" + farmerIrrigation + ") differs from crop requirement ("
                    + requiredIrrigation + ")");
            risks.add("Irrigation mismatch requires careful water scheduling");
        }
    }

    private boolean containsIgnoreCase(String pipeDelimitedValues, String target) {
        if (pipeDelimitedValues == null || target == null || target.isBlank()) {
            return false;
        }
        String normalizedTarget = target.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(pipeDelimitedValues.split("\\|"))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .anyMatch(v -> v.equals(normalizedTarget));
    }

    private void mergeConditionAnalysis(CropPlannerResponse response, ConditionComparison comparison) {
        CropPlannerResponse.ConditionAnalysis analysis = response.getConditionAnalysis();

        Set<String> mergedMatching = new LinkedHashSet<>(comparison.matchingConditions());
        mergedMatching.addAll(analysis.getMatchingConditions());
        analysis.setMatchingConditions(new ArrayList<>(mergedMatching));

        Set<String> mergedMismatching = new LinkedHashSet<>(comparison.mismatchingConditions());
        mergedMismatching.addAll(analysis.getMismatchingConditions());
        analysis.setMismatchingConditions(new ArrayList<>(mergedMismatching));

        Set<String> mergedRisks = new LinkedHashSet<>(comparison.potentialRisks());
        mergedRisks.addAll(analysis.getPotentialRisks());
        analysis.setPotentialRisks(new ArrayList<>(mergedRisks));
    }

    private String buildPrompt(
            CropPlannerRequest request,
            CropProfileDto profile,
            ConditionComparison comparison) {

        CropPlannerRequest.FarmerDetails farmer = request.getFarmerDetails();
        CropPlannerRequest.WeatherDetails weather = request.getWeatherDetails();

        return """
                You are an expert Indian agricultural cultivation planning assistant.
                Generate a practical, honest, and personalized cultivation plan ONLY for the selected crop: "%s".

                STRICT RULES:
                1. Plan ONLY for "%s". Do NOT recommend or switch to another crop.
                2. Do NOT classify the crop as completely suitable if there are mismatching conditions or risks; state mismatches and risks honestly.
                3. Personalize land preparation, seed needs, fertilizer guidance, irrigation, and estimated expenses for the farmer's exact land area (%.2f acres) and available budget (₹%.2f INR).
                4. Clearly identify potentially expensive activities. If estimated costs may exceed ₹%.2f, explicitly warn the farmer in budgetBreakdown, recommendations, and importantPrecautions, and suggest practical cost-management alternatives.
                5. Do NOT guarantee profit, yield, or income.
                6. Do NOT invent exact chemical fertilizer dosages or unverified prices; where exact dosages or local input prices depend on soil health or local market rates, advise consulting the nearest Krishi Vigyan Kendra (KVK) or local agricultural expert.
                7. Return ONLY a valid JSON object matching the exact schema below. Do not include markdown fences or extra text.

                FARMER & WEATHER CONTEXT:
                - State: %s
                - District: %s
                - Village: %s
                - Season: %s
                - Soil Type: %s
                - Irrigation Availability: %s
                - Previous Crop: %s
                - Temperature: %.1f °C
                - Humidity: %.1f %%
                - Rainfall: %.1f mm
                - Land Area: %.2f acres
                - Available Budget: ₹%.2f INR

                REFERENCE CROP PROFILE (FROM VERIFIED PROJECT CSV):
                - Crop Name: %s
                - Suitable States: %s
                - Suitable Seasons: %s
                - Suitable Soil Types: %s
                - Required Irrigation: %s
                - Temperature Range: %.1f - %.1f °C
                - Humidity Range: %.1f - %.1f %%
                - Rainfall Range: %.1f - %.1f mm
                - Suitable Previous Crops: %s

                CONDITION COMPARISON & IDENTIFIED RISKS:
                - Matching Conditions: %s
                - Mismatching Conditions: %s
                - Potential Risks: %s
                - Missing Information: %s
                - Additional Precautions: %s

                REQUIRED JSON OUTPUT SCHEMA:
                {
                  "selectedCrop": "%s",
                  "overallSuitability": "Suitable | Moderately Suitable | High Risk / Not Ideal",
                  "suitabilityExplanation": "Clear explanation based on farmer conditions vs crop profile, covering why it fits or where mismatches exist.",
                  "conditionAnalysis": {
                    "matchingConditions": ["string"],
                    "mismatchingConditions": ["string"],
                    "potentialRisks": ["string"]
                  },
                  "cultivationPlan": {
                    "preparation": "Pre-cultivation checks, soil testing, seed treatment, and risk readiness",
                    "landPreparation": "Land preparation steps tailored to %.2f acres and %s soil",
                    "sowing": "Sowing/transplanting timing, spacing, and seed requirement guidance for %.2f acres",
                    "fertilizerManagement": "Practical nutrient management guidance with KVK/soil-test advisory",
                    "irrigationManagement": "Irrigation schedule tailored to %s availability and %.1f mm rainfall",
                    "weedManagement": "Practical weed control schedule",
                    "pestAndDiseaseManagement": "Key pests/diseases to monitor under current weather and preventive steps",
                    "harvesting": "Maturity signs, harvesting method, and pre-harvest precautions"
                  },
                  "growthTimeline": [
                    {
                      "stage": "Stage name",
                      "timeframe": "e.g. Days 1-15",
                      "activities": "Key farmer actions in this stage"
                    }
                  ],
                  "budgetBreakdown": [
                    {
                      "category": "e.g. Land Preparation / Seeds / Nutrients / Irrigation / Pest Control / Harvesting & Labor",
                      "estimatedCostInr": "Estimated range in INR for %.2f acres (note if budget is tight/exceeded)",
                      "allocationNotes": "Practical allocation and cost-saving tips within ₹%.2f"
                    }
                  ],
                  "riskManagement": ["Practical risk mitigation actions"],
                  "recommendations": ["Actionable farmer-specific recommendations including budget/KVK advice"],
                  "importantPrecautions": ["Critical pre-sowing, weather, and pre-harvest precautions"]
                }
                """
                .formatted(
                        profile.getCropName(),
                        profile.getCropName(),
                        request.getLandArea(),
                        request.getBudget(),
                        request.getBudget(),
                        farmer.getState(),
                        farmer.getDistrict(),
                        (farmer.getVillage() == null || farmer.getVillage().isBlank()) ? "Not provided"
                                : farmer.getVillage(),
                        farmer.getSeason(),
                        farmer.getSoilType(),
                        farmer.getIrrigation(),
                        (farmer.getPreviousCrop() == null || farmer.getPreviousCrop().isBlank()) ? "Not provided"
                                : farmer.getPreviousCrop(),
                        weather.getTemperature(),
                        weather.getHumidity(),
                        weather.getRainfall(),
                        request.getLandArea(),
                        request.getBudget(),
                        profile.getCropName(),
                        profile.getStates(),
                        profile.getSeasons(),
                        profile.getSoilTypes(),
                        profile.getIrrigation(),
                        profile.getTempMin(),
                        profile.getTempMax(),
                        profile.getHumidityMin(),
                        profile.getHumidityMax(),
                        profile.getRainfallMin(),
                        profile.getRainfallMax(),
                        profile.getPreviousCropSuitable(),
                        comparison.matchingConditions(),
                        comparison.mismatchingConditions(),
                        comparison.potentialRisks(),
                        comparison.missingInformation(),
                        comparison.additionalPrecautions(),
                        profile.getCropName(),
                        request.getLandArea(),
                        farmer.getSoilType(),
                        request.getLandArea(),
                        farmer.getIrrigation(),
                        weather.getRainfall(),
                        request.getLandArea(),
                        request.getBudget());
    }

    private record ConditionComparison(
            List<String> matchingConditions,
            List<String> mismatchingConditions,
            List<String> potentialRisks,
            List<String> missingInformation,
            List<String> additionalPrecautions) {
    }
}
