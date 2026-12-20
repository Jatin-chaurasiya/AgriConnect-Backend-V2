package Agri.AgriConnect.Dto.FarmerDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CropPlannerRequest {

    @Valid
    @NotNull(message = "Farmer details are required")
    private FarmerDetails farmerDetails;

    @Valid
    private WeatherDetails weatherDetails;

    @NotBlank(message = "Selected crop is required")
    private String selectedCrop;

    @NotNull(message = "Land area is required")
    @Positive(message = "Land area must be greater than 0 acres")
    private Double landArea;

    @NotNull(message = "Available budget is required")
    @Positive(message = "Budget must be greater than 0 INR")
    private Double budget;

    /**
     * Optional top-3 crops returned by the CatBoost recommendation endpoint.
     * When provided, selectedCrop is validated against this list.
     */
    private List<String> recommendedCrops;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FarmerDetails {

        private Integer stateCode;

        private String state;

        private Integer districtCode;

        private String district;

        private Integer subdistrictCode;

        private String subdistrict;

        private String village;

        @NotBlank(message = "Season is required")
        private String season;

        @NotBlank(message = "Soil type is required")
        private String soilType;

        @NotBlank(message = "Irrigation level is required")
        private String irrigation;

        private String previousCrop;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WeatherDetails {

        @DecimalMin(value = "-10.0", message = "Temperature must be at least -10°C")
        @DecimalMax(value = "60.0", message = "Temperature must not exceed 60°C")
        private Double temperature;

        @DecimalMin(value = "0.0", message = "Humidity must be at least 0%")
        @DecimalMax(value = "100.0", message = "Humidity must not exceed 100%")
        private Double humidity;

        @DecimalMin(value = "0.0", message = "Rainfall cannot be negative")
        private Double rainfall;
    }
}
