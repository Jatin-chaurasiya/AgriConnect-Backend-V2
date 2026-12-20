package Agri.AgriConnect.Dto.LgdDataDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LgdStateDto {
    private Integer stateCode;
    private String stateNameEnglish;
    private String stateNameLocal;
    private String stateOrUt;
}
