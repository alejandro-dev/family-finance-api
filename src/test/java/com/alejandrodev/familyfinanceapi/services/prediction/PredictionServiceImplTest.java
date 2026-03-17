package com.alejandrodev.familyfinanceapi.services.prediction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionItemResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionRequestDTO;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class PredictionServiceImplTest {

   private final ObjectMapper objectMapper = new ObjectMapper();

   @Test
   void predictShouldUseAuthenticatedFamilyWhenNoFiltersAreProvided() {
      UUID expectedFamilyId = UUID.randomUUID();
      RecordingPredictionClient client = new RecordingPredictionClient(arrayNode(
            """
            [
              {
                "date": "2025-09",
                "predicted_income": 1500.0,
                "predicted_expenses": 500.0,
                "predicted_balance": 1000.0
              }
            ]
            """));
      RecordingPredictionAccessPolicy accessPolicy = new RecordingPredictionAccessPolicy();

      PredictionServiceImpl service = new PredictionServiceImpl(
            client,
            accessPolicy,
            new StubSecurityUtil(expectedFamilyId, false));

      List<PredictionItemResponseDTO> result = service.predict(null, null);

      assertEquals(1, result.size());
      assertEquals("2025-09", result.get(0).date());
      assertEquals(expectedFamilyId, client.lastRequest.familyId());
      assertEquals(null, client.lastRequest.familyMemberId());
      assertEquals(null, client.lastRequest.categoryId());
      assertEquals(expectedFamilyId, accessPolicy.validatedFamilyId);
   }

   @Test
   void predictShouldTranslateErrorResponseIntoBadRequest() {
      RecordingPredictionClient client = new RecordingPredictionClient(objectNode(
            """
            {
              "error": "Not enough data"
            }
            """));

      PredictionServiceImpl service = new PredictionServiceImpl(
            client,
            new RecordingPredictionAccessPolicy(),
            new StubSecurityUtil(UUID.randomUUID(), false));

      BadRequestException exception = assertThrows(BadRequestException.class, () -> service.predict(null, null));

      assertEquals("Not enough data", exception.getMessage());
   }

   @Test
   void predictShouldSkipFamilyLookupWhenExplicitFiltersAreProvided() {
      UUID familyMemberId = UUID.randomUUID();
      UUID categoryId = UUID.randomUUID();
      RecordingPredictionClient client = new RecordingPredictionClient(arrayNode("[]"));
      RecordingPredictionAccessPolicy accessPolicy = new RecordingPredictionAccessPolicy();

      PredictionServiceImpl service = new PredictionServiceImpl(
            client,
            accessPolicy,
            new StubSecurityUtil(UUID.randomUUID(), false));

      service.predict(familyMemberId, categoryId);

      assertEquals(null, client.lastRequest.familyId());
      assertEquals(familyMemberId, client.lastRequest.familyMemberId());
      assertEquals(categoryId, client.lastRequest.categoryId());
      assertTrue(!accessPolicy.wasCalled);
   }

   private JsonNode arrayNode(String json) {
      try {
         return this.objectMapper.readTree(json);
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
   }

   private JsonNode objectNode(String json) {
      try {
         return this.objectMapper.readTree(json);
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
   }

   static class RecordingPredictionClient implements IPredictionClient {
      private final JsonNode nextResponse;
      private PredictionRequestDTO lastRequest;

      RecordingPredictionClient(JsonNode nextResponse) {
         this.nextResponse = nextResponse;
      }

      @Override
      public JsonNode predict(PredictionRequestDTO request) {
         this.lastRequest = request;
         return this.nextResponse;
      }
   }

   static class RecordingPredictionAccessPolicy extends PredictionAccessPolicy {
      private UUID validatedFamilyId;
      private boolean wasCalled;

      RecordingPredictionAccessPolicy() {
         super(new SecurityUtil());
      }

      @Override
      public void validateFamilyAccess(UUID familyId) {
         this.wasCalled = true;
         this.validatedFamilyId = familyId;
      }
   }

   static class StubSecurityUtil extends SecurityUtil {
      private final UUID familyId;
      private final boolean admin;

      StubSecurityUtil(UUID familyId, boolean admin) {
         this.familyId = familyId;
         this.admin = admin;
      }

      @Override
      public UUID getCurrentFamilyId() {
         return this.familyId;
      }

      @Override
      public boolean isAdmin() {
         return this.admin;
      }
   }
}
