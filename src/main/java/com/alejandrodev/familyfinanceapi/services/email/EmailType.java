package com.alejandrodev.familyfinanceapi.services.email;

/**
 * Enum that defines the types of emails that can be sent by the application.
 * Used to differentiate email templates and content based on the email's purpose.
 */
public enum EmailType {
   VERIFY_ACCOUNT,
   RESET_PASSWORD,
   WELCOME,
   FAMILY_MEMBER_INVITATION
}