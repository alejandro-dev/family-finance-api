package com.alejandrodev.familyfinanceapi.services.prediction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionItemResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionRequestDTO;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Service
public class PredictionServiceImpl implements IPredictionService {

   private final IPredictionClient predictionClient;
   private final PredictionAccessPolicy predictionAccessPolicy;
   private final SecurityUtil securityUtil;

   /**
    * Constructor for PredictionServiceImpl.
    *
    * @param predictionClient Client for making predictions.
    * @param predictionAccessPolicy Access policy for prediction operations.
    * @param securityUtil Security utility for user roles and permissions.
    */
   public PredictionServiceImpl(IPredictionClient predictionClient, PredictionAccessPolicy predictionAccessPolicy, SecurityUtil securityUtil) {
      this.predictionClient = predictionClient;
      this.predictionAccessPolicy = predictionAccessPolicy;
      this.securityUtil = securityUtil;
   }

   /**
    * Method to make a prediction using the prediction service.
    *
    * @param familyMemberId the family member identifier.
    * @param categoryId the category identifier.
    * @return the prediction result.
    */
   @Override
   @Transactional(readOnly = true)
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public List<PredictionItemResponseDTO> predict(UUID familyMemberId, UUID categoryId) {
      // Comprobamos que la familia no sea nula
      //if (familyId == null) throw new BadRequestException("familyId is required");
      UUID familyId = null;
      if (familyMemberId == null && categoryId == null){
         familyId = this.securityUtil.getCurrentFamilyId();

         // Comprobamos que el usuario tenga acceso a la familia
         if (familyId != null) this.predictionAccessPolicy.validateFamilyAccess(familyId);
      } 

      // Realizamos la predicción
      JsonNode response = this.predictionClient.predict(new PredictionRequestDTO(familyId, familyMemberId, categoryId));

      // Comprobamos que la respuesta no sea nula
      if (response == null || response.isNull()) throw new RuntimeException("Prediction service returned an empty response");

      // Comprobamos que la respuesta sea un objeto y que no tenga un campo "error"
      if (response.isObject() && response.hasNonNull("error")) throw new BadRequestException(response.get("error").asText());

      // Comprobamos que la respuesta sea un array
      if (!response.isArray()) throw new RuntimeException("Prediction service returned an unexpected response format");

      // Creamos una lista para almacenar los resultados de la predicción
      List<PredictionItemResponseDTO> predictions = new ArrayList<>();

      // Recorremos cada elemento del array y lo convertimos a un DTO
      for (JsonNode item : response) {
         predictions.add(new PredictionItemResponseDTO(
               item.path("date").asText(),
               item.path("predicted_income").asDouble(),
               item.path("predicted_expenses").asDouble(),
               item.path("predicted_balance").asDouble()
         ));
      }

      return predictions;
   }
}
