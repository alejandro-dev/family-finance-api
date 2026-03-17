package com.alejandrodev.familyfinanceapi.dto.auth;

import java.util.UUID;

public record MeResponseDTO(
   String username,
   String email,
   boolean isAdmin,
   UUID familyId,
   UUID familyMemberId
) {

}
