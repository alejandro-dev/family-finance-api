package com.alejandrodev.familyfinanceapi.dto.users;

import jakarta.validation.constraints.NotNull;

public record UserUpdateRequestDTO(
   @NotNull boolean enable, 
   @NotNull boolean admin,
   @NotNull boolean isOwnerUser
) {}
