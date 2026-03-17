package com.alejandrodev.familyfinanceapi.dto.families;

import jakarta.validation.constraints.NotBlank;

public record FamilyCreateRequestDTO(
   @NotBlank String name
) {

}
