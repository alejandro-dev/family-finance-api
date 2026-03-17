package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.alejandrodev.familyfinanceapi.entities.ResetPassword;
import com.alejandrodev.familyfinanceapi.entities.User;

public interface ResetPasswordRepository extends JpaRepository<ResetPassword, UUID> {

	/**
	 * Finds a reset password token by its token string.
	 * 
	 * @param user the user entity
	 * @return Optional containing the token if found
	 */
	Optional<ResetPassword> findByUser(User user);

	/**
	 * Finds a reset password token by its token string.
	 * 
	 * @param token the token string
	 * @return Optional containing the token if found
	 */
	Optional<ResetPassword> findByToken(String token);

	/**
	 * Deletes all tokens associated with a specific user.
	 * Useful when generating a new token to replace old ones.
	 * 
	 * @param user the user entity
	 */
	void deleteByUser(User user);
}
