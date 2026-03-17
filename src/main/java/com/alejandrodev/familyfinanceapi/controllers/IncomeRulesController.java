package com.alejandrodev.familyfinanceapi.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.IncomeRule;
import com.alejandrodev.familyfinanceapi.services.incomes.income_rules.IIncomeRulesService;

import jakarta.validation.Valid;

/**
 * REST controller that exposes CRUD operations for {@link IncomeRule} entities.
 * Provides endpoints to create, read, update, and delete income rules.
 */
@RequestMapping("/api/income-rules")
@RestController
public class IncomeRulesController {

   private final IIncomeRulesService service;

   /**
    * Constructor for IncomeRulesController.
    *
    * @param service the service implementation for income rule operations
    */
   public IncomeRulesController(IIncomeRulesService service) {
      this.service = service;
   }

   /**
    * Retrieves all income rules from the system.
    * Accessible to users with roles ADMIN or USER.
    *
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param categoryId optional category identifier to filter income rules by
    * @param familyMemberId optional family member identifier to filter income rules by
    * @param familyId optional family identifier to filter income rules by
    * @param isActive optional flag to filter income rules by enabled status
    * @param familyMemberIsEnabled optional flag to filter income rules by enabled status
    * @return a {@link ResponseEntity} containing a list of all registered income rules
    */
   @GetMapping()
   public ResponseEntity<Page<IncomeRuleResponseDTO>> getIncomeRules(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size, 
      @RequestParam(required = false) UUID categoryId,
      @RequestParam(required = false) UUID familyMemberId,
      @RequestParam(required = false) UUID familyId,
      @RequestParam(required = false) Boolean isActive,
      @RequestParam(required = false) Boolean familyMemberIsEnabled
   ) {
      return ResponseEntity.ok(service.findAll(page, size, categoryId, familyMemberId, familyId, isActive, familyMemberIsEnabled));
   }

   /**
    * Retrieves an income rule by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income rule to retrieve
    * @return a {@link ResponseEntity} containing the income rule if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<IncomeRuleResponseDTO> findIncomeRule(@PathVariable UUID id) {
      return ResponseEntity.ok(service.findById(id));
   }

   /**
    * Creates a new income rule.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param incomeRule the {@link IncomeRuleCreateDTO} object to create
    * @return a {@link ResponseEntity} containing the created income rule with HTTP 201 status
    */
   @PostMapping()
   public ResponseEntity<IncomeRuleResponseDTO> createIncomeRule(@Valid @RequestBody IncomeRuleCreateRequestDTO incomeRule){
      return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(incomeRule));
   }

   /**
    * Updates an existing income rule by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income rule to update
    * @param incomeRule the updated {@link IncomeRuleCreateDTO} data
    * @return a {@link ResponseEntity} containing the updated income rule, or HTTP 404 if not found    
    */
   @PutMapping("/{id}")
   public ResponseEntity<IncomeRuleResponseDTO> updateIncomeRule(@PathVariable UUID id, @Valid @RequestBody IncomeRuleUpdateRequestDTO incomeRule) {
      // Actualizamos el ingreso recurrente y devolvemos el objeto actualizado
      IncomeRuleResponseDTO incomeRuleUpdated = this.service.update(incomeRule, id);
      return ResponseEntity.ok(incomeRuleUpdated);
   }

   /**
    * Deletes an income rule by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income rule to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteIncomeRule(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }

}
