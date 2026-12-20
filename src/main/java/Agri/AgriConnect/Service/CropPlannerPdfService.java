package Agri.AgriConnect.Service;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponseDto;

public interface CropPlannerPdfService {

    byte[] generatePdf(CropPlannerResponseDto dto);

}