package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.CropProfileDto;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Service.CropProfileService;
import jakarta.annotation.PostConstruct;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class CropProfileServiceImpl implements CropProfileService {

    private static final Logger log = LoggerFactory.getLogger(CropProfileServiceImpl.class);
    private static final String FILE_PATH = "data/crop_profiles.csv";

    private Map<String, CropProfileDto> cropProfilesCache = Collections.emptyMap();
    private String loadError;

    @PostConstruct
    public void loadCropProfiles() {
        ClassPathResource resource = new ClassPathResource(FILE_PATH);
        if (!resource.exists()) {
            loadError = "Crop profiles dataset not found at classpath:" + FILE_PATH;
            log.error(loadError);
            return;
        }

        Map<String, CropProfileDto> loaded = new HashMap<>();
        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)
                );
                CSVParser csvParser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setIgnoreSurroundingSpaces(true)
                        .get()
                        .parse(reader)
        ) {
            for (CSVRecord record : csvParser) {
                String cropName = record.get("crop_name").trim();
                if (cropName.isEmpty()) {
                    continue;
                }

                CropProfileDto dto = CropProfileDto.builder()
                        .cropId(Integer.parseInt(record.get("crop_id").trim()))
                        .cropName(cropName)
                        .states(record.get("states").trim())
                        .seasons(record.get("seasons").trim())
                        .soilTypes(record.get("soil_types").trim())
                        .irrigation(record.get("irrigation").trim())
                        .tempMin(Double.parseDouble(record.get("temp_min").trim()))
                        .tempMax(Double.parseDouble(record.get("temp_max").trim()))
                        .humidityMin(Double.parseDouble(record.get("humidity_min").trim()))
                        .humidityMax(Double.parseDouble(record.get("humidity_max").trim()))
                        .rainfallMin(Double.parseDouble(record.get("rainfall_min").trim()))
                        .rainfallMax(Double.parseDouble(record.get("rainfall_max").trim()))
                        .previousCropSuitable(record.get("previous_crop_suitable").trim())
                        .build();

                loaded.put(cropName.toLowerCase(Locale.ROOT), dto);
            }

            this.cropProfilesCache = Collections.unmodifiableMap(loaded);
            this.loadError = null;
            log.info("Loaded and cached {} crop profiles from {}", cropProfilesCache.size(), FILE_PATH);
        } catch (Exception e) {
            this.loadError = "Failed to load crop profiles from CSV";
            log.error("Failed to parse {}", FILE_PATH, e);
        }
    }

    @Override
    public CropProfileDto getCropProfile(String cropName) {
        if (loadError != null) {
            throw new CropPlannerException(HttpStatus.INTERNAL_SERVER_ERROR, loadError);
        }

        if (cropName == null || cropName.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Selected crop name must not be blank");
        }

        CropProfileDto profile = cropProfilesCache.get(cropName.trim().toLowerCase(Locale.ROOT));
        if (profile == null) {
            throw new CropPlannerException(
                    HttpStatus.NOT_FOUND,
                    "Crop profile not found for selected crop: " + cropName.trim()
            );
        }

        return profile;
    }
}
