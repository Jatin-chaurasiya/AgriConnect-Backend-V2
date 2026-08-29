package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.CropPlannerRequest;
import Agri.AgriConnect.Dto.CropProfileDto;
import Agri.AgriConnect.Service.CropPlannerService;
import Agri.AgriConnect.Service.CropProfileService;
import Agri.AgriConnect.Service.GeminiService;
import org.springframework.stereotype.Service;

@Service
public class CropPlannerServiceImpl implements CropPlannerService {

    private final GeminiService geminiService;
    private final CropProfileService cropProfileService;

    public CropPlannerServiceImpl(
            GeminiService geminiService,
            CropProfileService cropProfileService) {

        this.geminiService = geminiService;
        this.cropProfileService = cropProfileService;
    }

    @Override
    public String generatePlanner(CropPlannerRequest request) {

        // 1. Get selected crop profile
        CropProfileDto cropProfile =
                cropProfileService.getCropProfile(
                        request.getSelectedCrop()
                );

        // 2. Build personalized prompt
        String prompt = buildPrompt(request, cropProfile);

        // 3. Generate planner using Gemini
        return geminiService.generateText(prompt);
    }

    private String buildPrompt(
            CropPlannerRequest request,
            CropProfileDto profile) {

        return """
                You are an expert agricultural farming assistant
                specializing in practical farming recommendations for Indian farmers.

                Your task is to create a personalized and practical
                crop cultivation planner based on the farmer's actual information.

                IMPORTANT INSTRUCTIONS
                ----------------------
                - Give highest priority to the farmer's actual data.
                - Use the crop profile only as internal agricultural reference.
                - Do not show or mention the crop profile to the farmer.
                - Do not create a comparison table.
                - Do not expose internal crop requirements or technical reference data.
                - Do not change or replace farmer-provided values.
                - Do not invent missing farmer or weather information.
                - The selected crop must remain the main crop of the planner.
                - Consider the farmer's actual land area and budget.
                - Personalize recommendations according to location, season,
                  soil, irrigation, previous crop and weather.
                - Keep the language simple, practical and farmer-friendly.
                - Avoid unnecessary technical explanations.
                - If any condition requires special attention, explain the
                  practical action the farmer should take instead of showing
                  internal comparison data.

                ==========================================
                FARMER INFORMATION
                ==========================================

                State: %s
                District: %s
                Village: %s

                Season: %s
                Soil Type: %s
                Irrigation: %s
                Previous Crop: %s

                ==========================================
                CURRENT WEATHER DATA
                ==========================================

                Temperature: %s °C
                Humidity: %s %%
                Rainfall: %s mm

                ==========================================
                SELECTED CROP
                ==========================================

                Crop: %s

                ==========================================
                FARMER RESOURCES
                ==========================================

                Land Area: %s acres
                Budget: ₹%s

                ==========================================
                INTERNAL CROP PROFILE REFERENCE
                ==========================================

                Crop Name: %s
                Suitable States: %s
                Suitable Seasons: %s
                Suitable Soil Types: %s
                Recommended Irrigation: %s

                Temperature Range: %s - %s °C
                Humidity Range: %s - %s %%
                Rainfall Range: %s - %s mm

                Suitable Previous Crops: %s

                ==========================================
                PLANNER GENERATION
                ==========================================

                Generate ONLY a personalized farming planner.

                Include the following sections:

                1. Crop Suitability Summary

                Explain briefly why the selected crop is suitable
                for the farmer's current farming conditions.

                2. Land Preparation

                Give practical steps according to the selected crop,
                soil type and land area.

                3. Seed Selection and Sowing

                Provide suitable seed and sowing guidance.

                4. Fertilizer and Nutrient Management

                Provide a practical fertilizer and nutrient plan
                suitable for the crop and given land area.

                5. Irrigation Plan

                Give irrigation guidance based on crop, soil,
                irrigation availability and rainfall.

                6. Weed Management

                Provide practical weed management steps.

                7. Pest and Disease Precautions

                Mention important risks based on the crop and
                current weather conditions and provide practical
                preventive actions.

                8. Crop Cultivation Timeline

                Provide a simple timeline from sowing to harvesting.

                9. Budget Plan

                Allocate the farmer's given total budget according
                to the given land area.

                The total estimated expenditure MUST NOT exceed
                the farmer's provided budget.

                10. Expected Yield

                Give a realistic expected yield range for the
                given land area.

                11. Harvesting Guidance

                Explain when and how the crop should be harvested.

                12. Important Farmer-Specific Recommendations

                Give the most important recommendations specifically
                based on this farmer's location, weather, soil,
                irrigation, previous crop, land area and budget.

                ==========================================
                FINAL RESPONSE RULES
                ==========================================

                - Do not show crop profile data.
                - Do not show requirement ranges.
                - Do not show comparison tables.
                - Do not mention that an internal crop profile was used.
                - Do not repeat all farmer input values unnecessarily.
                - Focus on actionable farming guidance.
                - Keep the response well structured.
                - Use headings, bullet points and tables where useful.
                - Make the planner easy for an Indian farmer to understand.
                """.formatted(

                // Farmer information
                request.getState(),
                request.getDistrict(),
                request.getVillage(),
                request.getSeason(),
                request.getSoilType(),
                request.getIrrigation(),
                request.getPreviousCrop(),

                // Weather
                request.getTemperature(),
                request.getHumidity(),
                request.getRainfall(),

                // Selected crop
                request.getSelectedCrop(),

                // Farmer resources
                request.getLandArea(),
                request.getBudget(),

                // Internal crop profile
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

                profile.getPreviousCropSuitable()
        );
    }
}