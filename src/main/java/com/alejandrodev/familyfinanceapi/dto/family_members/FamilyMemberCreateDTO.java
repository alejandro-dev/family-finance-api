package com.alejandrodev.familyfinanceapi.dto.family_members;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record FamilyMemberCreateDTO(
   @NotBlank String name,
   @NotNull @PastOrPresent LocalDate birthDate,
   @NotNull @JsonProperty("familyId") UUID familyId,
   @JsonProperty("userId") UUID userId
) {

}
