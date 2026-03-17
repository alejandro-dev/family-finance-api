package com.alejandrodev.familyfinanceapi.dto.family_member_invitations;

import jakarta.validation.constraints.Email;

public record FamilyMemberInvitationCreateDTO(
   @Email String email
) { }
