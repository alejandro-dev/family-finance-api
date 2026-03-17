package com.alejandrodev.familyfinanceapi.dto.income_entries;

import java.time.LocalDate;
import java.util.UUID;

import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IncomeSourceType;

public record IncomeEntryResponseDTO(
   UUID id,
   String description,
   double amount,
   UUID categoryId,
   String categoryName,
   UUID familyMemberId,
   String familyMemberName,
   UUID incomeRuleId,
   LocalDate date,
   IncomeSourceType sourceType,
   boolean isActive
) {

}
