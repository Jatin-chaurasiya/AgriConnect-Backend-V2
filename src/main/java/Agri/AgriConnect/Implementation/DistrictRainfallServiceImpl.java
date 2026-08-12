package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Service.DistrictRainfallService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class DistrictRainfallServiceImpl implements DistrictRainfallService {

    @Override
    public Double getRainfall(
            String state,
            String district,
            String season) {

        try {

            ClassPathResource resource =
                    new ClassPathResource("district_rainfall.csv");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            resource.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            // Skip header
            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                // state,district,season,rainfall
                if (data.length < 4) {
                    continue;
                }

                String csvState = data[0].trim();
                String csvDistrict = data[1].trim();
                String csvSeason = data[2].trim();

                Double rainfall =
                        Double.parseDouble(data[3].trim());

                if (csvState.equalsIgnoreCase(state)
                        && csvDistrict.equalsIgnoreCase(district)
                        && csvSeason.equalsIgnoreCase(season)) {

                    return rainfall;
                }
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to fetch rainfall for "
                            + state + ", "
                            + district + ", "
                            + season,
                    e
            );
        }

        throw new RuntimeException(
                "Rainfall data not found for "
                        + state + ", "
                        + district + ", "
                        + season
        );
    }
}