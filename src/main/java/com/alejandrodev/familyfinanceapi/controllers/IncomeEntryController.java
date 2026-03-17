package com.alejandrodev.familyfinanceapi.controllers;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.TotalIncomesResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IIncomeEntriesService;

import jakarta.validation.Valid;

/**
 * REST controller that exposes CRUD operations for {@link IncomeEntry} entities.
 * Provides endpoints to create, read, update, and delete income entrys.
 */
@RequestMapping("/api/income-entries")
@RestController
public class IncomeEntryController {

   private final IIncomeEntriesService service;

   /**
    * Constructor for IncomeEntryController.
    *
    * @param service the service implementation for income entry operations
    */
   public IncomeEntryController(IIncomeEntriesService service) {
      this.service = service;
   }

   /**
    * Retrieves all income entrys from the system.
    * Accessible to users with roles ADMIN or USER.
    *
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param categoryId optional category identifier to filter income entrys by
    * @param familyMemberId optional family member identifier to filter income entrys by
    * @param familyId optional family identifier to filter income entrys by
    * @param isActive optional flag to filter income entrys by enabled status
    * @param familyMemberIsEnabled optional flag to filter income entrys by enabled status
    * @return a {@link ResponseEntity} containing a list of all registered income entrys
    */
   @GetMapping()
   public ResponseEntity<Page<IncomeEntryResponseDTO>> getIncomeEntrys(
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
    * Retrieves an income entry by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income entry to retrieve
    * @return a {@link ResponseEntity} containing the income entry if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<IncomeEntryResponseDTO> findIncomeEntry(@PathVariable UUID id) {
      return ResponseEntity.ok(service.findById(id));
   }

   /**
    * Creates a new income entry.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param incomeEntry the {@link IncomeEntryCreateRequestDTO} object to create
    * @return a {@link ResponseEntity} containing the created income entry with HTTP 201 status
    */
   @PostMapping()
   public ResponseEntity<IncomeEntryResponseDTO> createIncomeEntry(@Valid @RequestBody IncomeEntryCreateRequestDTO incomeEntry){
      return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(incomeEntry));
   }

   /**
    * Updates an existing income entry by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income entry to update
    * @param incomeEntry the updated {@link IncomeEntryCreateRequestDTO} data
    * @return a {@link ResponseEntity} containing the updated income entry, or HTTP 404 if not found    
    */
   @PutMapping("/{id}")
   public ResponseEntity<IncomeEntryResponseDTO> updateIncomeEntry(@PathVariable UUID id, @Valid @RequestBody IncomeEntryCreateRequestDTO incomeEntry) {
      // Actualizamos el ingreso y devolvemos el objeto actualizado
      IncomeEntryResponseDTO incomeEntryUpdated = this.service.update(incomeEntry, id);
      return ResponseEntity.ok(incomeEntryUpdated);
   }

   /**
    * Deletes an income entry by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the income entry to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteIncomeEntry(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }   

   /**
    * Retrieves the total incomes.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param familyId the family identifier
    * @param familyMemberId the family member identifier
    * @param categoryId the category identifier (optional)
    * @param startDate the start date for filtering (optional)
    * @param endDate the end date for filtering (optional)
    * @return a {@link ResponseEntity} containing the total expenses for the family
    * @throws BadRequestException if familyId is null for admin users
    */
   @GetMapping("/total")
   public ResponseEntity<TotalIncomesResponseDTO> getTotalExpenses(
      @RequestParam(required = false) UUID familyId, 
      @RequestParam(required = false) UUID familyMemberId,
      @RequestParam(required = false) UUID categoryId, 
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate, 
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
   ) {
      return ResponseEntity.ok(this.service.getTotalIncomes(familyId, familyMemberId, categoryId, startDate, endDate));
   }
}
