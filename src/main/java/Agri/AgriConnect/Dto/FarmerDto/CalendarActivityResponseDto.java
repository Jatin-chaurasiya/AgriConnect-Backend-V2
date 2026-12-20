package Agri.AgriConnect.Dto.FarmerDto;

import lombok.Data;

@Data
public class CalendarActivityResponseDto {

    private Long id;
    private Integer dayNumber;
    private String activity;
    private String description;

}