package com.alejandrodev.familyfinanceapi.dto.expenses;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ExpenseResponseDTO(
   UUID id,
   String description,
   double amount,
   UUID categoryId,
   String categoryName,
   UUID familyMemberId,
   String familyMemberName,
   LocalDate date,
   boolean isRecurring,
   LocalDateTime createdAt
) {}