package com.alejandrodev.familyfinanceapi.services.family;

import com.alejandrodev.familyfinanceapi.dto.family_member_invitations.FamilyMemberInvitationCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.User;

/**
 * Service interface for email verification token operations.
 */
public interface IFamilyMemberInvitationsService {

    /**
     * Send a family member invitation email with a verification token.
     * 
     * @param dto the data transfer object containing the email to invite
   */
    void sendFamilyMemberInvitation(FamilyMemberInvitationCreateDTO dto);

    /**
     * Registers a new user from a family member invitation.
     * 
     * @param token the token string to validate
     * @param dto the data transfer object containing the user data
     * 
     * @return the created user
     * @throws RuntimeException if token is invalid, expired, or already used
     */
    User registerUserFromInvitation(String token, UserCreateRequestDTO dto);

    /**
     * Deletes all existing invitations for a email.
     * 
     * @param email the email whose invitations should be deleted
     */
    void deleteExistingInvitations(String email);
}
