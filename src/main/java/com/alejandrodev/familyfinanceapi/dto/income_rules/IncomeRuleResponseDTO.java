package com.alejandrodev.familyfinanceapi.dto.income_rules;

import java.time.LocalDate;
import java.util.UUID;

public record IncomeRuleResponseDTO(
   UUID id,
   String description,
   double amount,
   UUID categoryId,
   String categoryName,
   UUID familyMemberId,
   String familyMemberName,
   LocalDate date,
   boolean isActive
) {

}
