package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Config.VillageApiConfig;
import Agri.AgriConnect.Dto.LgdDataDto.LgdDistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdStateDto;
import Agri.AgriConnect.Dto.LgdDataDto.LgdSubdistrictDto;
import Agri.AgriConnect.Dto.LgdDataDto.VillageResponseDTO;
import Agri.AgriConnect.Entity.LgdDistrict;
import Agri.AgriConnect.Entity.LgdState;
import Agri.AgriConnect.Entity.LgdSubdistrict;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Repository.LgdDistrictRepository;
import Agri.AgriConnect.Repository.LgdStateRepository;
import Agri.AgriConnect.Repository.LgdSubdistrictRepository;
import Agri.AgriConnect.Service.LocationService;
import Agri.AgriConnect.Service.VillageApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final LgdStateRepository lgdStateRepository;
    private final LgdDistrictRepository lgdDistrictRepository;
    private final LgdSubdistrictRepository lgdSubdistrictRepository;
    private final VillageApiService villageApiService;
    private final VillageApiConfig villageApiConfig;

    @Override
    public List<LgdStateDto> getAllStates() {
        return lgdStateRepository.findAllByOrderByStateNameEnglishAsc()
                .stream()
                .map(this::toStateDto)
                .toList();
    }

    @Override
    public LgdStateDto getStateByCode(Integer stateCode) {
        validatePositiveCode(stateCode, "stateCode");
        LgdState state = lgdStateRepository.findByStateCode(stateCode)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "State not found for LGD stateCode: " + stateCode
                ));
        return toStateDto(state);
    }

    @Override
    public List<LgdDistrictDto> getDistrictsByState(Integer stateCode) {
        validatePositiveCode(stateCode, "stateCode");
        if (lgdStateRepository.findByStateCode(stateCode).isEmpty()) {
            throw new CropPlannerException(
                    HttpStatus.NOT_FOUND,
                    "State not found for LGD stateCode: " + stateCode
            );
        }
        return lgdDistrictRepository.findByStateCodeOrderByDistrictNameEnglishAsc(stateCode)
                .stream()
                .map(this::toDistrictDto)
                .toList();
    }

    @Override
    public LgdDistrictDto getDistrictByCode(Integer districtCode) {
        validatePositiveCode(districtCode, "districtCode");
        LgdDistrict district = lgdDistrictRepository.findByDistrictCode(districtCode)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "District not found for LGD districtCode: " + districtCode
                ));
        return toDistrictDto(district);
    }

    @Override
    public List<LgdSubdistrictDto> getSubdistrictsByDistrict(Integer districtCode) {
        validatePositiveCode(districtCode, "districtCode");
        if (lgdDistrictRepository.findByDistrictCode(districtCode).isEmpty()) {
            throw new CropPlannerException(
                    HttpStatus.NOT_FOUND,
                    "District not found for LGD districtCode: " + districtCode
            );
        }
        return lgdSubdistrictRepository.findByDistrictCodeOrderBySubdistrictNameEnglishAsc(districtCode)
                .stream()
                .map(this::toSubdistrictDto)
                .toList();
    }

    @Override
    public List<LgdSubdistrictDto> getSubdistrictsByState(Integer stateCode) {
        validatePositiveCode(stateCode, "stateCode");
        if (lgdStateRepository.findByStateCode(stateCode).isEmpty()) {
            throw new CropPlannerException(
                    HttpStatus.NOT_FOUND,
                    "State not found for LGD stateCode: " + stateCode
            );
        }
        return lgdSubdistrictRepository.findByStateCodeOrderBySubdistrictNameEnglishAsc(stateCode)
                .stream()
                .map(this::toSubdistrictDto)
                .toList();
    }

    @Override
    public LgdSubdistrictDto getSubdistrictByCode(Integer subdistrictCode) {
        validatePositiveCode(subdistrictCode, "subdistrictCode");
        LgdSubdistrict subdistrict = lgdSubdistrictRepository.findBySubdistrictCode(subdistrictCode)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "Subdistrict not found for LGD subdistrictCode: " + subdistrictCode
                ));
        return toSubdistrictDto(subdistrict);
    }

    @Override
    public VillageResponseDTO getVillagesByState(Integer stateCode, Integer offset, Integer limit) {
        validatePositiveCode(stateCode, "stateCode");
        int effectiveOffset = (offset == null || offset < 0) ? 0 : offset;
        int effectiveLimit = (limit == null || limit <= 0)
                ? villageApiConfig.getDefaultLimit()
                : Math.min(limit, 5000);

        LgdState state = lgdStateRepository.findByStateCode(stateCode)
                .orElseThrow(() -> new CropPlannerException(
                        HttpStatus.NOT_FOUND,
                        "State not found for LGD stateCode: " + stateCode
                ));

        return villageApiService.fetchVillagesByStateName(
                state.getStateCode(),
                state.getStateNameEnglish(),
                effectiveOffset,
                effectiveLimit
        );
    }

    private void validatePositiveCode(Integer code, String fieldName) {
        if (code == null || code <= 0) {
            throw new CropPlannerException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive LGD code."
            );
        }
    }

    private LgdStateDto toStateDto(LgdState state) {
        return LgdStateDto.builder()
                .stateCode(state.getStateCode())
                .stateNameEnglish(state.getStateNameEnglish())
                .stateNameLocal(state.getStateNameLocal())
                .stateOrUt(state.getStateOrUt())
                .build();
    }

    private LgdDistrictDto toDistrictDto(LgdDistrict district) {
        return LgdDistrictDto.builder()
                .districtCode(district.getDistrictCode())
                .districtNameEnglish(district.getDistrictNameEnglish())
                .districtNameLocal(district.getDistrictNameLocal())
                .stateCode(district.getStateCode())
                .build();
    }

    private LgdSubdistrictDto toSubdistrictDto(LgdSubdistrict subdistrict) {
        return LgdSubdistrictDto.builder()
                .subdistrictCode(subdistrict.getSubdistrictCode())
                .subdistrictNameEnglish(subdistrict.getSubdistrictNameEnglish())
                .subdistrictNameLocal(subdistrict.getSubdistrictNameLocal())
                .districtCode(subdistrict.getDistrictCode())
                .stateCode(subdistrict.getStateCode())
                .build();
    }
}
