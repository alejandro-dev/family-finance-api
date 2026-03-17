package com.alejandrodev.familyfinanceapi.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDTO(
   @NotBlank @Size(min = 6, message = "size must be greater than 6") String password
) {

}
