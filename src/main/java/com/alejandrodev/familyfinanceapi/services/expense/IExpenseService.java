package com.alejandrodev.familyfinanceapi.services.expense;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.TotalExpensesResponseDTO;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;

public interface IExpenseService {
   /** 
   * Retrieves all categories 
   */
   Page<ExpenseResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId, LocalDate startDate, LocalDate endDate, Boolean isEnabled);

   /**
    * Finds a expense by ID.
    *
    * @param id the expense identifier
    * @return an Optional containing the expense if found
    */
   ExpenseResponseDTO findById(UUID id);

   /**
    * Saves a new expense.
    *
    * @param expense the expense object to be saved
    * @return the saved expense
    */
   ExpenseResponseDTO save(ExpenseCreateRequestDTO expense);

   /**
    * Updates an existing expense.
    *
    * @param expense new data to update
    * @param id identifier of the expense to update
    * @return an Optional containing the updated expense if found
    */
   ExpenseResponseDTO update(ExpenseCreateRequestDTO expense, UUID id);

   /**
    * Deletes (disables) a expense by ID.
    *
    * @param id the expense identifier
    */
   void delete(UUID id);

   /**
    * Retrieves the total expenses for a family.
    *
    * @param familyId the family identifier
    * @param categoryId the category identifier (optional)
    * @param startDate the start date for filtering (optional)
    * @param endDate the end date for filtering (optional)
    * @return an Optional containing the total expenses for the family
    * @throws BadRequestException if familyId is null for admin users
    */
   TotalExpensesResponseDTO getTotalExpenses(UUID familyId, UUID familyMemberId, UUID categoryId, LocalDate startDate, LocalDate endDate);
}
