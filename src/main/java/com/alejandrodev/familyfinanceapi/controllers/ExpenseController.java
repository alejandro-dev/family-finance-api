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

import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.TotalExpensesResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Expense;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.services.expense.IExpenseService;

import jakarta.validation.Valid;

/**
 * REST controller that exposes CRUD operations for {@link Expense} entities.
 * Provides endpoints to create, read, update, and delete expenses.
 */
@RequestMapping("/api/expenses")
@RestController
public class ExpenseController {

   private final IExpenseService service;

   /**
    * Constructor for ExpenseController.
    *
    * @param service the service implementation for expense operations
    */
   public ExpenseController(IExpenseService service) {
      this.service = service;
   }

   /**
    * Retrieves all expenses from the system.
    * Accessible to users with roles ADMIN or USER.
    *
    * @return a {@link ResponseEntity} containing a list of all registered expenses
    */
   @GetMapping()
   public ResponseEntity<Page<ExpenseResponseDTO>> getExpenses(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size, 
      @RequestParam(required = false) UUID categoryId,
      @RequestParam(required = false) UUID familyMemberId,
      @RequestParam(required = false) UUID familyId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @RequestParam(required = false) Boolean isEnabled
   ) {
      return ResponseEntity.ok(service.findAll(page, size, categoryId, familyMemberId, familyId, startDate, endDate, isEnabled));
   }

   /**
    * Retrieves an expense by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the expense to retrieve
    * @return a {@link ResponseEntity} containing the expense if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<ExpenseResponseDTO> findExpense(@PathVariable UUID id) {
      return ResponseEntity.ok(service.findById(id));
   }

   /**
    * Creates a new expense.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param expense the {@link ExpenseCreateDTO} object to create
    * @return a {@link ResponseEntity} containing the created expense with HTTP 201 status
    */
   @PostMapping()
   public ResponseEntity<ExpenseResponseDTO> createExpense(@Valid @RequestBody ExpenseCreateRequestDTO expense){
      return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(expense));
   }

   /**
    * Updates an existing expense by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the expense to update
    * @param expense the updated {@link ExpenseCreateDTO} data
    * @return a {@link ResponseEntity} containing the updated expense, or HTTP 404 if not found
    */
   @PutMapping("/{id}")
   public ResponseEntity<ExpenseResponseDTO> updateExpense(@PathVariable UUID id, @Valid @RequestBody ExpenseCreateRequestDTO expense) {
      // Actualizamos el gasto y devolvemos el objeto actualizado
      ExpenseResponseDTO expenseUpdated = this.service.update(expense, id);
      return ResponseEntity.ok(expenseUpdated);
   }

   /**
    * Deletes an expense by its UUID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the expense to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteExpense(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }

   /**
    * Retrieves the total expenses for a family.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param familyId the family identifier
    * @return a {@link ResponseEntity} containing the total expenses for the family
    * @throws BadRequestException if familyId is null for admin users
    */
   @GetMapping("/total")
   public ResponseEntity<TotalExpensesResponseDTO> getTotalExpenses(
      @RequestParam(required = false) UUID familyId, 
      @RequestParam(required = false) UUID familyMemberId,
      @RequestParam(required = false) UUID categoryId, 
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate, 
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
   ) {
      return ResponseEntity.ok(this.service.getTotalExpenses(familyId, familyMemberId, categoryId, startDate, endDate));
   }
}
