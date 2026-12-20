package Agri.AgriConnect.Dto.FarmerDto;

import lombok.Data;

@Data
public class Recommendation {

    private String crop;
    private Double probability;

    // Getters & Setters
}