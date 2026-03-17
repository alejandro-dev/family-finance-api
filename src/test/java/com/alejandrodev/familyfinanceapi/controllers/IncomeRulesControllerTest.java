package com.alejandrodev.familyfinanceapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.services.incomes.income_rules.IIncomeRulesService;

class IncomeRulesControllerTest {

   @Test
   void getIncomeRulesShouldReturnOkAndDelegateToService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);

      IncomeRuleResponseDTO responseDTO = buildIncomeRuleResponseDTO();
      Page<IncomeRuleResponseDTO> expectedPage = new PageImpl<>(List.of(responseDTO));
      service.nextFindAll = expectedPage;

      UUID categoryId = UUID.randomUUID();
      UUID familyMemberId = UUID.randomUUID();
      UUID familyId = UUID.randomUUID();
      boolean isActive = true;
      boolean familyMemberIsEnabled = false;

      ResponseEntity<Page<IncomeRuleResponseDTO>> response = controller.getIncomeRules(
            2,
            20,
            categoryId,
            familyMemberId,
            familyId,
            isActive,
            familyMemberIsEnabled);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertSame(expectedPage, response.getBody());
      assertEquals(2, service.findAllPage);
      assertEquals(20, service.findAllSize);
      assertEquals(categoryId, service.findAllCategoryId);
      assertEquals(familyMemberId, service.findAllFamilyMemberId);
      assertEquals(familyId, service.findAllFamilyId);
      assertEquals(isActive, service.findAllIsActive);
      assertEquals(familyMemberIsEnabled, service.findAllFamilyMemberIsEnabled);
   }

   @Test
   void findIncomeRuleShouldReturnOkAndDelegateToService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);

      UUID incomeRuleId = UUID.randomUUID();
      IncomeRuleResponseDTO expected = buildIncomeRuleResponseDTO();
      service.nextFindById = expected;

      ResponseEntity<IncomeRuleResponseDTO> response = controller.findIncomeRule(incomeRuleId);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertSame(expected, response.getBody());
      assertEquals(incomeRuleId, service.findByIdInput);
   }

   @Test
   void createIncomeRuleShouldReturnCreatedAndDelegateToService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);

      IncomeRuleCreateRequestDTO request = buildIncomeRuleCreateRequestDTO();
      IncomeRuleResponseDTO expected = buildIncomeRuleResponseDTO();
      service.nextSave = expected;

      ResponseEntity<IncomeRuleResponseDTO> response = controller.createIncomeRule(request);

      assertEquals(HttpStatus.CREATED, response.getStatusCode());
      assertSame(expected, response.getBody());
      assertSame(request, service.saveInput);
   }

   @Test
   void updateIncomeRuleShouldReturnOkAndDelegateToService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);

      UUID incomeRuleId = UUID.randomUUID();
      IncomeRuleUpdateRequestDTO request = buildIncomeRuleUpdateRequestDTO();
      IncomeRuleResponseDTO expected = buildIncomeRuleResponseDTO();
      service.nextUpdate = expected;

      ResponseEntity<IncomeRuleResponseDTO> response = controller.updateIncomeRule(incomeRuleId, request);

      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertSame(expected, response.getBody());
      assertEquals(incomeRuleId, service.updateIdInput);
      assertSame(request, service.updateInput);
   }

   @Test
   void deleteIncomeRuleShouldReturnNoContentAndDelegateToService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);

      UUID incomeRuleId = UUID.randomUUID();

      ResponseEntity<Void> response = controller.deleteIncomeRule(incomeRuleId);

      assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
      assertEquals(incomeRuleId, service.deleteIdInput);
   }

   @Test
   void findIncomeRuleShouldPropagateExceptionFromService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);
      service.throwOnFindById = true;

      UUID incomeRuleId = UUID.randomUUID();

      assertThrows(ResourceNotFoundException.class, () -> controller.findIncomeRule(incomeRuleId));
      assertEquals(incomeRuleId, service.findByIdInput);
   }

   @Test
   void updateIncomeRuleShouldPropagateExceptionFromService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);
      service.throwOnUpdate = true;

      UUID incomeRuleId = UUID.randomUUID();
      IncomeRuleUpdateRequestDTO request = buildIncomeRuleUpdateRequestDTO();

      assertThrows(ResourceNotFoundException.class, () -> controller.updateIncomeRule(incomeRuleId, request));
      assertEquals(incomeRuleId, service.updateIdInput);
      assertSame(request, service.updateInput);
   }

   @Test
   void deleteIncomeRuleShouldPropagateExceptionFromService() {
      RecordingIncomeRulesService service = new RecordingIncomeRulesService();
      IncomeRulesController controller = new IncomeRulesController(service);
      service.throwOnDelete = true;

      UUID incomeRuleId = UUID.randomUUID();

      assertThrows(ResourceNotFoundException.class, () -> controller.deleteIncomeRule(incomeRuleId));
      assertEquals(incomeRuleId, service.deleteIdInput);
   }

   private static IncomeRuleCreateRequestDTO buildIncomeRuleCreateRequestDTO() {
      return new IncomeRuleCreateRequestDTO(
            "Nomina",
            1000.50,
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 3, 10));
   }

   private static IncomeRuleUpdateRequestDTO buildIncomeRuleUpdateRequestDTO() {
      return new IncomeRuleUpdateRequestDTO(
            "Nomina",
            1000.50,
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 3, 10),
            true);
   }

   private static IncomeRuleResponseDTO buildIncomeRuleResponseDTO() {
      return new IncomeRuleResponseDTO(
            UUID.randomUUID(),
            "Nomina",
            1000.50,
            UUID.randomUUID(),
            "Salary",
            UUID.randomUUID(),
            "Alex",
            LocalDate.of(2026, 3, 10),
            true);
   }

   static class RecordingIncomeRulesService implements IIncomeRulesService {
      private int findAllPage;
      private int findAllSize;
      private UUID findAllCategoryId;
      private UUID findAllFamilyMemberId;
      private UUID findAllFamilyId;
      private Boolean findAllIsActive;
      private Boolean findAllFamilyMemberIsEnabled;
      private UUID findByIdInput;
      private IncomeRuleCreateRequestDTO saveInput;
      private UUID updateIdInput;
      private IncomeRuleUpdateRequestDTO updateInput;
      private UUID deleteIdInput;

      private Page<IncomeRuleResponseDTO> nextFindAll = Page.empty();
      private IncomeRuleResponseDTO nextFindById;
      private IncomeRuleResponseDTO nextSave;
      private IncomeRuleResponseDTO nextUpdate;

      private boolean throwOnFindById;
      private boolean throwOnUpdate;
      private boolean throwOnDelete;

      @Override
      public Page<IncomeRuleResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId,
            Boolean isActive, Boolean familyMemberIsEnabled) {
         this.findAllPage = page;
         this.findAllSize = size;
         this.findAllCategoryId = categoryId;
         this.findAllFamilyMemberId = familyMemberId;
         this.findAllFamilyId = familyId;
         this.findAllIsActive = isActive;
         this.findAllFamilyMemberIsEnabled = familyMemberIsEnabled;
         return this.nextFindAll;
      }

      @Override
      public IncomeRuleResponseDTO findById(UUID id) {
         this.findByIdInput = id;
         if (this.throwOnFindById) throw new ResourceNotFoundException("Income rule not found");
         return this.nextFindById;
      }

      @Override
      public IncomeRuleResponseDTO save(IncomeRuleCreateRequestDTO incomeRuleDto) {
         this.saveInput = incomeRuleDto;
         return this.nextSave;
      }

      @Override
      public IncomeRuleResponseDTO update(IncomeRuleUpdateRequestDTO incomeRuleDto, UUID id) {
         this.updateInput = incomeRuleDto;
         this.updateIdInput = id;
         if (this.throwOnUpdate) throw new ResourceNotFoundException("Income rule not found");
         return this.nextUpdate;
      }

      @Override
      public void delete(UUID id) {
         this.deleteIdInput = id;
         if (this.throwOnDelete) throw new ResourceNotFoundException("Income rule not found");
      }
   }
}
