package com.alejandrodev.familyfinanceapi.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionItemResponseDTO;
import com.alejandrodev.familyfinanceapi.services.prediction.IPredictionService;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

   private final IPredictionService predictionService;

   /**
    * Constructor for PredictionController.
    *
    * @param predictionService Service for making predictions.
    */
   public PredictionController(IPredictionService predictionService) {
      this.predictionService = predictionService;
   }

   /**
    * Method to make a prediction using the prediction service.
    *
    * @param familyMemberId the family member identifier.
    * @param categoryId the category identifier.
    * @return the prediction result.
    */
   @GetMapping
   public ResponseEntity<List<PredictionItemResponseDTO>> predict(@RequestParam(required = false) UUID familyMemberId, @RequestParam(required = false) UUID categoryId) {
      // Realizamos la predicción
      return ResponseEntity.ok(this.predictionService.predict(familyMemberId, categoryId));
   }
}
