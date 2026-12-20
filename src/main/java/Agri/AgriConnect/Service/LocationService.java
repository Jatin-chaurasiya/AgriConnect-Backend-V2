package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.LgdDataDto.LgdDistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdStateDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdSubdistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.VillageResponseDTO;

import java.util.List;

public interface LocationService {

    List<LgdStateDto> getAllStates();

    LgdStateDto getStateByCode(Integer stateCode);

    List<LgdDistrictDto> getDistrictsByState(Integer stateCode);

    LgdDistrictDto getDistrictByCode(Integer districtCode);

    List<LgdSubdistrictDto> getSubdistrictsByDistrict(Integer districtCode);

    List<LgdSubdistrictDto> getSubdistrictsByState(Integer stateCode);

    LgdSubdistrictDto getSubdistrictByCode(Integer subdistrictCode);

    VillageResponseDTO getVillagesByState(Integer stateCode, Integer offset, Integer limit);
}
