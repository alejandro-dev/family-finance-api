package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alejandrodev.familyfinanceapi.entities.FamilyMemberInvitation;

public interface FamilyMemberInvitationRepository extends JpaRepository<FamilyMemberInvitation, UUID> {
	/**
	 * Finds a invitation by its token string.
	 * 
	 * @param token the token string (UUID)
	 * @return Optional containing the token if found
	 */
	Optional<FamilyMemberInvitation> findByToken(String token);


	/**
	 * Finds a invitation by its email string.
	 * 
	 * @param email the email string
	 * @return Optional containing the token if found
	 */
	Optional<FamilyMemberInvitation> findByEmail(String token);

	/**
	 * Finds a verification token by the associated user.
	 * 
	 * @param user the user entity
	 * @return Optional containing the token if found
	 */
	// Optional<EmailVerificationToken> findByUser(User user);

	/**
	 * Deletes all invitations associated with a specific email.
	 * Useful when generating a new invitation to replace old ones.
	 * 
	 * @param email the email of the user whose invitations should be deleted
	 */
	void deleteByEmail(String email);
}
