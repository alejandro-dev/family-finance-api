package com.alejandrodev.familyfinanceapi.services.auth;

import com.alejandrodev.familyfinanceapi.dto.auth.ChangeResetPasswordRequestDTO;

public interface IPasswordResetService {
	/**
	 * Sends a password reset email asynchronously.
	 * 
	 * @param to               the recipient's email address
	 * @param verificationLink the link to verify the email
	 * @param username         the username of the recipient
	 */
	void sendChangePasswordEmail(String to);

	/**
	 * Verifies the password reset token and updates the user's password.
	 *
	 * @param token
	 * @param password
	 */
	void verifyPasswordResetToken(String token, ChangeResetPasswordRequestDTO request);
}
