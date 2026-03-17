package com.alejandrodev.familyfinanceapi.dto.expenses;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

public record ExpenseCreateRequestDTO(
   @NotBlank String description,
   @NotNull @Positive double amount,
   @NotNull @JsonProperty("categoryId") UUID categoryId,
   @NotNull @JsonProperty("familyMemberId") UUID familyMemberId,
   @NotNull @PastOrPresent LocalDate date,
   @NotNull boolean isRecurring
) {}