package com.alejandrodev.familyfinanceapi.dto.users;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record UserCreateRequestDTO(
   @NotBlank String username,
   @NotBlank @Size(min = 6, message = "size must be greater than 6") String password, 
   @NotBlank @Email String email,
   @NotBlank String familyName, 
   @NotNull @PastOrPresent LocalDate birthDate
) {}
