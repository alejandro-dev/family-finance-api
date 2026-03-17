package com.alejandrodev.familyfinanceapi.dto.prediction;

import java.util.UUID;

public record PredictionRequestDTO(
   UUID familyId,
   UUID familyMemberId,
   UUID categoryId
) {}
