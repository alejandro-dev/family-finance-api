package com.alejandrodev.familyfinanceapi.services.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Service implementation for sending emails.
 * Uses Spring Mail with async execution for better performance.
 */
@Service
public class EmailServiceImpl implements IEmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an email verification message asynchronously.
     * The email contains a link with the verification token.
     * 
     * @param to               the recipient's email address
     * @param verificationLink the link to verify the email
     * @param username         the username of the recipient
     */
    @Override
    @Async
    public void sendEmail(String to, String link, String username, String subject, EmailType emailType) {
        try {
            // Creamos el mensaje de correo electrónico
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Configuramos el remitente y el destinatario del correo
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(this.buildEmailHtml(emailType, username, link), true);

            // Enviamos el correo
            this.mailSender.send(message);
            logger.info("Email sent to: {}", to);

        } catch (MessagingException e) {
            logger.error("Failed to send verification email to: {}", to, e);
            throw new RuntimeException("Failed to send verification email", e);

        }
    }

    /**
     * Builds the HTML content for the email based on the email type.
     * This method uses a switch expression to select the appropriate template builder.
     * @param type the email type
     * @param username the username of the recipient
     * @param link the link to verify the email
     * @return the HTML content of the email
     */
    private String buildEmailHtml(EmailType type, String username, String link) {
        return switch (type) {
            case VERIFY_ACCOUNT -> buildVerificationEmailHtml(username, link);
            case RESET_PASSWORD -> buildPasswordResetEmailHtml(username, link);
            case WELCOME -> buildWelcomeEmailHtml(username);
            case FAMILY_MEMBER_INVITATION -> buildFamilyInvitationEmailHtml(username, link);
        };
    }

    private String buildLogoHtml() {
        return """
                <img
                    src="%s/images/logo/logo.svg"
                    alt="Family Finance"
                    style="display:block; margin:0 auto; width:220px; max-width:100%%; height:auto;"
                />
                """
                .formatted(frontendUrl);
    }

    /**
     * Builds the HTML content for the verification email.
     */
    private String buildVerificationEmailHtml(String username, String verificationLink) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Verify your account</title>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                        .container { background-color: #f9f9f9; border-radius: 8px; padding: 30px; }
                        .header { text-align: center; margin-bottom: 30px; }
                        .header h1 { color: #4CAF50; margin: 0; }
                        .content { background-color: white; padding: 30px; border-radius: 8px; }
                        .button { display: inline-block; background-color: #4CAF50; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; margin: 20px 0; }
                        .button:hover { background-color: #45a049; }
                        .footer { text-align: center; margin-top: 30px; font-size: 12px; color: #666; }
                        .warning { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 10px; margin: 15px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            %s
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>Thank you for signing up for Family Finance. To complete your registration and activate your account, please verify your email address by clicking the following button:</p>

                            <div style="text-align: center;">
                                <a href="%s" class="button">Verify my account</a>
                            </div>

                            <div class="warning">
                                <strong>⚠️ Important:</strong> This link will expire in 15 minutes for security reasons.
                            </div>

                            <p>If you cannot click the button, copy and paste this link into your browser:</p>
                            <p style="word-break: break-all; background-color: #f5f5f5; padding: 10px; border-radius: 4px;">%s</p>

                            <p>If you did not request this account, you can ignore this email.</p>
                        </div>
                        <div class="footer">
                            <p>This is an automated email from Family Finance. Please do not reply to this message.</p>
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(buildLogoHtml(), username, verificationLink, verificationLink);
    }

    /**
     * Builds the HTML content for the welcome email.
     */
    private String buildWelcomeEmailHtml(String username) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Welcome to Family Finance</title>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                        .container { background-color: #f9f9f9; border-radius: 8px; padding: 30px; }
                        .header { text-align: center; margin-bottom: 30px; }
                        .header h1 { color: #4CAF50; margin: 0; }
                        .content { background-color: white; padding: 30px; border-radius: 8px; }
                        .success { background-color: #d4edda; border-left: 4px solid #28a745; padding: 15px; margin: 20px 0; }
                        .footer { text-align: center; margin-top: 30px; font-size: 12px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            %s
                        </div>
                        <div class="content">
                            <h2>Welcome, %s!</h2>

                            <div class="success">
                                <strong>✅ Your account has been verified successfully.</strong>
                            </div>

                            <p>You can now sign in and start managing your family finances.</p>

                            <p>With Family Finance you can:</p>
                            <ul>
                                <li>Track and categorize expenses</li>
                                <li>Create and manage families</li>
                                <li>View financial statistics</li>
                                <li>Collaborate with other family members</li>
                            </ul>

                            <p>Thank you for joining us!</p>
                        </div>
                        <div class="footer">
                            <p>This is an automated email from Family Finance.</p>
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(buildLogoHtml(), username);
    }

    /**
     * Builds the HTML content for the password reset email.
     */
    private String buildPasswordResetEmailHtml(String username, String resetLink) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Reset your password</title>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                        .container { background-color: #f9f9f9; border-radius: 8px; padding: 30px; }
                        .header { text-align: center; margin-bottom: 30px; }
                        .header h1 { color: #4CAF50; margin: 0; }
                        .content { background-color: white; padding: 30px; border-radius: 8px; }
                        .button { display: inline-block; background-color: #4CAF50; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; margin: 20px 0; }
                        .button:hover { background-color: #45a049; }
                        .footer { text-align: center; margin-top: 30px; font-size: 12px; color: #666; }
                        .warning { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 10px; margin: 15px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            %s
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>We received a request to reset your password. If this was you, click the button below to set a new password:</p>

                            <div style="text-align: center;">
                                <a href="%s" class="button">Reset password</a>
                            </div>

                            <div class="warning">
                                <strong>⚠️ Important:</strong> This link will expire in 15 minutes for security reasons.
                            </div>

                            <p>If you cannot click the button, copy and paste this link into your browser:</p>
                            <p style="word-break: break-all; background-color: #f5f5f5; padding: 10px; border-radius: 4px;">%s</p>

                            <p>If you did not request a password reset, you can ignore this email. Your current password will remain valid.</p>
                        </div>
                        <div class="footer">
                            <p>This is an automated email from Family Finance. Please do not reply to this message.</p>
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(buildLogoHtml(), username, resetLink, resetLink);
    }

    /**
     * Builds the HTML content for the family invitation email.
     */
    private String buildFamilyInvitationEmailHtml(String username, String invitationLink) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Invitation to Family Finance</title>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                        .container { background-color: #f9f9f9; border-radius: 8px; padding: 30px; }
                        .header { text-align: center; margin-bottom: 30px; }
                        .header h1 { color: #4CAF50; margin: 0; }
                        .content { background-color: white; padding: 30px; border-radius: 8px; }
                        .button { display: inline-block; background-color: #4CAF50; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; margin: 20px 0; }
                        .button:hover { background-color: #45a049; }
                        .footer { text-align: center; margin-top: 30px; font-size: 12px; color: #666; }
                        .warning { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 10px; margin: 15px 0; }
                        .info { background-color: #e8f5e9; border-left: 4px solid #4CAF50; padding: 10px; margin: 15px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            %s
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>You have received an invitation to join a family in Family Finance.</p>

                            <div class="info">
                                <strong>You have been invited to collaborate on family finance management.</strong>
                            </div>

                            <p>Click the button below to accept the invitation:</p>

                            <div style="text-align: center;">
                                <a href="%s" class="button">Accept invitation</a>
                            </div>

                            <div class="warning">
                                <strong>⚠️ Important:</strong> This link will expire in 15 minutes for security reasons.
                            </div>

                            <p>If you cannot click the button, copy and paste this link into your browser:</p>
                            <p style="word-break: break-all; background-color: #f5f5f5; padding: 10px; border-radius: 4px;">%s</p>

                            <p>If you were not expecting this invitation, you can ignore this email.</p>
                        </div>
                        <div class="footer">
                            <p>This is an automated email from Family Finance. Please do not reply to this message.</p>
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(buildLogoHtml(), username, invitationLink, invitationLink);
    }
}
