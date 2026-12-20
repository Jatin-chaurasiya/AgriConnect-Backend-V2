package Agri.AgriConnect.Dto.LgdDataDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VillageResponseDTO {
    private Integer stateCode;
    private String stateNameEnglish;
    private int offset;
    private int limit;
    private long total;
    private int count;
    private List<VillageDTO> villages;
}
