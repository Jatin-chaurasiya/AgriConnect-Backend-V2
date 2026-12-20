package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.LgdDataDto.VillageResponseDTO;

public interface VillageApiService {

    VillageResponseDTO fetchVillagesByStateName(Integer stateCode, String stateNameEnglish, int offset, int limit);
}
