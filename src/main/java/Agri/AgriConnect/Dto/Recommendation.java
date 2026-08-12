package Agri.AgriConnect.Dto;

import lombok.Data;

@Data
public class Recommendation {

    private String crop;
    private Double probability;

    // Getters & Setters
}