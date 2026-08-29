package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.CropProfileDto;
import Agri.AgriConnect.Service.CropProfileService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class CropProfileServiceImpl implements CropProfileService {

    private static final String FILE_PATH =
            "data/crop_profiles.csv";

    @Override
    public CropProfileDto getCropProfile(String cropName) {

        try {

            ClassPathResource resource =
                    new ClassPathResource(FILE_PATH);

            try (
                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            resource.getInputStream(),
                                            StandardCharsets.UTF_8
                                    )
                            );

                    CSVParser csvParser =
                            CSVFormat.DEFAULT.builder()
                                    .setHeader()
                                    .setSkipHeaderRecord(true)
                                    .setIgnoreSurroundingSpaces(true)
                                    .build()
                                    .parse(reader)
            ) {

                for (CSVRecord record : csvParser) {

                    String currentCrop =
                            record.get("crop_name").trim();

                    if (currentCrop.equalsIgnoreCase(
                            cropName.trim())) {

                        return CropProfileDto.builder()

                                .cropId(
                                        Integer.parseInt(
                                                record.get("crop_id").trim()
                                        )
                                )

                                .cropName(currentCrop)

                                .states(
                                        record.get("states").trim()
                                )

                                .seasons(
                                        record.get("seasons").trim()
                                )

                                .soilTypes(
                                        record.get("soil_types").trim()
                                )

                                .irrigation(
                                        record.get("irrigation").trim()
                                )

                                .tempMin(
                                        Double.parseDouble(
                                                record.get("temp_min").trim()
                                        )
                                )

                                .tempMax(
                                        Double.parseDouble(
                                                record.get("temp_max").trim()
                                        )
                                )

                                .humidityMin(
                                        Double.parseDouble(
                                                record.get("humidity_min").trim()
                                        )
                                )

                                .humidityMax(
                                        Double.parseDouble(
                                                record.get("humidity_max").trim()
                                        )
                                )

                                .rainfallMin(
                                        Double.parseDouble(
                                                record.get("rainfall_min").trim()
                                        )
                                )

                                .rainfallMax(
                                        Double.parseDouble(
                                                record.get("rainfall_max").trim()
                                        )
                                )

                                .previousCropSuitable(
                                        record.get(
                                                "previous_crop_suitable"
                                        ).trim()
                                )

                                .build();
                    }
                }
            }

            throw new RuntimeException(
                    "Crop profile not found for: " + cropName
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to read crop profile: " + cropName,
                    e
            );
        }
    }
}