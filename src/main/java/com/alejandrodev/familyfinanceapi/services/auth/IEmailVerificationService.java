package com.alejandrodev.familyfinanceapi.services.auth;

import com.alejandrodev.familyfinanceapi.entities.User;

/**
 * Service interface for email verification token operations.
 */
public interface IEmailVerificationService {

    /**
     * Creates a new verification token for the user and sends verification email.
     * 
     * @param user the user to create the token for
     */
    void createVerificationToken(User user);

    /**
     * Validates a verification token and activates the user account if valid.
     * 
     * @param token the token string to validate
     * @return the verified user
     * @throws RuntimeException if token is invalid, expired, or already used
     */
    User validateVerificationToken(String token);

    /**
     * Deletes all existing tokens for a user.
     * 
     * @param user the user whose tokens should be deleted
     */
    void deleteExistingTokens(User user);
}
