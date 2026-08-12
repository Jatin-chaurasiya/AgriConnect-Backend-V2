package Agri.AgriConnect.Dto;

import lombok.Data;

import java.util.List;

@Data
public class CropRecommendationResponse {

    private String predicted_crop;
    private List<Recommendation> recommendations;

    // Getters & Setters
}