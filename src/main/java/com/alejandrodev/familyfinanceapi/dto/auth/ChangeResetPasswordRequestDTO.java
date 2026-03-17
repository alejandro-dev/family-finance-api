package com.alejandrodev.familyfinanceapi.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeResetPasswordRequestDTO(
   @NotBlank @Size(min = 5, message = "size must be greater than 6") String password
) { }
