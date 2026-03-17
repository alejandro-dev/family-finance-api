package com.alejandrodev.familyfinanceapi.dto.family_members;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record FamilyMemberUpdateDTO(
   @NotBlank String name,
   @NotNull @PastOrPresent LocalDate birthDate,
   boolean isEnabled
) {

}
