package com.alejandrodev.familyfinanceapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionItemResponseDTO;
import com.alejandrodev.familyfinanceapi.services.prediction.IPredictionService;

class PredictionControllerTest {

   @Test
   void predictShouldReturnOkAndDelegateToService() {
      RecordingPredictionService service = new RecordingPredictionService();
      PredictionController controller = new PredictionController(service);

      UUID familyMemberId = UUID.randomUUID();
      UUID categoryId = UUID.randomUUID();
      List<PredictionItemResponseDTO> expected = List.of(
            new PredictionItemResponseDTO("2025-09", 1500.0, 500.0, 1000.0));
      service.nextPrediction = expected;

      ResponseEntity<List<PredictionItemResponseDTO>> response = controller.predict(familyMemberId, categoryId);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertSame(expected, response.getBody());
      assertEquals(familyMemberId, service.familyMemberIdInput);
      assertEquals(categoryId, service.categoryIdInput);
   }

   static class RecordingPredictionService implements IPredictionService {
      private UUID familyMemberIdInput;
      private UUID categoryIdInput;
      private List<PredictionItemResponseDTO> nextPrediction = List.of();

      @Override
      public List<PredictionItemResponseDTO> predict(UUID familyMemberId, UUID categoryId) {
         this.familyMemberIdInput = familyMemberId;
         this.categoryIdInput = categoryId;
         return this.nextPrediction;
      }
   }
}
