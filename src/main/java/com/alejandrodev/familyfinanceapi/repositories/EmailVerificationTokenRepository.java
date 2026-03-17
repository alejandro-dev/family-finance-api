package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alejandrodev.familyfinanceapi.entities.EmailVerificationToken;
import com.alejandrodev.familyfinanceapi.entities.User;

/**
 * Repository interface for managing {@link EmailVerificationToken} entities.
 * 
 * Extends {@link JpaRepository} for CRUD and pagination support.
 * Provides methods to find tokens by token string or user.
 */
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    /**
     * Finds a verification token by its token string.
     * 
     * @param token the token string (UUID)
     * @return Optional containing the token if found
     */
    Optional<EmailVerificationToken> findByToken(String token);

    /**
     * Finds a verification token by the associated user.
     * 
     * @param user the user entity
     * @return Optional containing the token if found
     */
    Optional<EmailVerificationToken> findByUser(User user);

    /**
     * Deletes all tokens associated with a specific user.
     * Useful when generating a new token to replace old ones.
     * 
     * @param user the user entity
     */
    void deleteByUser(User user);
}
