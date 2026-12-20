package Agri.AgriConnect.Dto.LgdDataDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LgdDistrictDto {
    private Integer districtCode;
    private String districtNameEnglish;
    private String districtNameLocal;
    private Integer stateCode;
}
