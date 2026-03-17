package com.alejandrodev.familyfinanceapi.services.prediction;

import com.fasterxml.jackson.databind.JsonNode;
import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionRequestDTO;

public interface IPredictionClient {

   /**
    * Method to make a prediction using the prediction service.
    *
    * @param request the prediction request data.
    * @return the prediction result.
    */
   JsonNode predict(PredictionRequestDTO request);
}
