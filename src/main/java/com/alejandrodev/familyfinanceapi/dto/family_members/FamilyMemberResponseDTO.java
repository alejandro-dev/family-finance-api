package com.alejandrodev.familyfinanceapi.dto.family_members;

import java.time.LocalDate;
import java.util.UUID;

public record FamilyMemberResponseDTO(
   UUID id,
   String name,
   LocalDate birthDate,
   String email,
   UUID familyId,
   UUID userId,
   boolean isEnabled,
   boolean isOwner
) {

}
