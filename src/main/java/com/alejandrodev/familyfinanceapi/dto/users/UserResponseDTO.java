package com.alejandrodev.familyfinanceapi.dto.users;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
   UUID id, 
   String username, 
   String email, 
   boolean enable, 
   boolean isAdmin, 
   boolean isOwnerUser,
   UUID familyId,
   UUID familyMemberId,
   LocalDateTime createdAt
) {}
