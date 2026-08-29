package Agri.AgriConnect.Dto;

import lombok.Data;

@Data
public class CropPlannerRequest {

    private String state;
    private String district;
    private String village;

    private String season;
    private String soilType;
    private String irrigation;
    private String previousCrop;

    private Double temperature;
    private Double humidity;
    private Double rainfall;

    private String selectedCrop;

    private Double landArea;
    private Double budget;
}