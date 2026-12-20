package Agri.AgriConnect.Dto.FarmerDto;

import lombok.Data;

import java.util.List;

@Data
public class CropRecommendationResponse {

    private String predicted_crop;
    private List<Recommendation> recommendations;
}