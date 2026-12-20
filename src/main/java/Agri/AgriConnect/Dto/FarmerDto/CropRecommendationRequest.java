package Agri.AgriConnect.Dto.FarmerDto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CropRecommendationRequest {

    private String state;

    private String district;

    private String village;

    private String season;

    @JsonProperty("soil_type")
    private String soilType;

    private String irrigation;

    @JsonProperty("previous_crop")
    private String previousCrop;

    private Double temperature;

    private Double humidity;

    private Double rainfall;
}