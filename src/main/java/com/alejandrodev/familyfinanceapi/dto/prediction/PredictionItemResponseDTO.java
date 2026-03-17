package com.alejandrodev.familyfinanceapi.dto.prediction;

public record PredictionItemResponseDTO(
   String date,
   double predictedIncome,
   double predictedExpenses,
   double predictedBalance
) {}
