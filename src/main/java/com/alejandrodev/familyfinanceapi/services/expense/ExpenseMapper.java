package com.alejandrodev.familyfinanceapi.services.expense;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Expense;

@Component
public class ExpenseMapper {

   /**
    * Converts a {@link Expense} entity to {@link ExpenseResponseDTO}.
    *
    * @param expense the expense entity to convert.
    * @return the converted {@link ExpenseResponseDTO}.
    */
   public ExpenseResponseDTO toResponseDTO(Expense expense) {
      return new ExpenseResponseDTO(
            expense.getId(),
            expense.getDescription(),
            expense.getAmount(),
            expense.getCategory().getId(),
            expense.getCategory().getName(),
            expense.getFamilyMember().getId(),
            expense.getFamilyMember().getName(),
            expense.getDate(),
            expense.getIsRecurring(),
            expense.getCreatedAt());
   }
}
