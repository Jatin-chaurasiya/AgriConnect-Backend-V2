package Agri.AgriConnect.Dto.LgdDataDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LgdSubdistrictDto {
    private Integer subdistrictCode;
    private String subdistrictNameEnglish;
    private String subdistrictNameLocal;
    private Integer districtCode;
    private Integer stateCode;
}
