package com.alejandrodev.familyfinanceapi.services.prediction;

import java.util.List;
import java.util.UUID;

import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionItemResponseDTO;

public interface IPredictionService {

   List<PredictionItemResponseDTO> predict(UUID familyMemberId, UUID categoryId);
}
