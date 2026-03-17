package com.alejandrodev.familyfinanceapi.dto.income_rules;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

public record IncomeRuleUpdateRequestDTO(
   @NotBlank String description,
   @NotNull @Positive double amount,
   @NotNull @JsonProperty("categoryId") UUID categoryId,
   @JsonProperty("familyMemberId") UUID familyMemberId,
   @NotNull @PastOrPresent LocalDate date,
   @NotNull boolean isActive
) {

}
