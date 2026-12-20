package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponseDto;

public interface CultivationGuidePdfService {

    byte[] generatePdf(CropPlannerResponseDto dto);

}