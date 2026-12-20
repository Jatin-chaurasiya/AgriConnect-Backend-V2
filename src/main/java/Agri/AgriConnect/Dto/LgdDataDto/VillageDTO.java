package Agri.AgriConnect.Dto.LgdDataDto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VillageDTO {
    private String villageCode;
    private String villageNameEnglish;
    private String villageNameLocal;
    private String subdistrictCode;
    private String subdistrictNameEnglish;
    private String districtCode;
    private String districtNameEnglish;
    private String stateCode;
    private String stateNameEnglish;
}
