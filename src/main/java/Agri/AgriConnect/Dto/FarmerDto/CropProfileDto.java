package Agri.AgriConnect.Dto.FarmerDto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CropProfileDto {

    private Integer cropId;

    private String cropName;

    private String states;

    private String seasons;

    private String soilTypes;

    private String irrigation;

    private Double tempMin;
    private Double tempMax;

    private Double humidityMin;
    private Double humidityMax;

    private Double rainfallMin;
    private Double rainfallMax;

    private String previousCropSuitable;
}