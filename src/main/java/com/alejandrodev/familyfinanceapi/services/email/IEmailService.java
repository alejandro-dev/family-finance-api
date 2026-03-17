package com.alejandrodev.familyfinanceapi.services.email;

/**
 * Service interface for email-related operations.
 */
public interface IEmailService {

    /**
     * Sends an email verification message to the user.
     * 
     * @param to the recipient's email address
     * @param link the link to verify the email
     * @param username the username of the recipient
     * @param subject the email subject
     */
    void sendEmail(String to, String verificationLink, String username, String subject, EmailType emailType);
}
