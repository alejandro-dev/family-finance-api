package com.alejandrodev.familyfinanceapi.dto.auth;

import jakarta.validation.constraints.Email;

public record ResetPasswordRequestDTO(
   @Email String email
) {}
