package com.alejandrodev.familyfinanceapi.services.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.entities.EmailVerificationToken;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.AuthenticationException;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.EmailVerificationTokenRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.services.email.EmailType;
import com.alejandrodev.familyfinanceapi.services.email.IEmailService;

/**
 * Service implementation for managing email verification tokens.
 * Handles token creation, validation, and user activation.
 */
@Service
public class EmailVerificationServiceImpl implements IEmailVerificationService {

    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationServiceImpl.class);

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final IEmailService emailService;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public EmailVerificationServiceImpl(EmailVerificationTokenRepository tokenRepository, UserRepository userRepository, IEmailService emailService) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * Creates a new verification token for the user, deletes any existing tokens,
     * and sends the verification email.
     * 
     * @param user the user to create the token for
     */
    @Override
    @Transactional
    public void createVerificationToken(User user) {
        // Eliminamos tokens anteriores para el usuario
        this.deleteExistingTokens(user);

        // Creamos un nuevo token para el usuario
        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setUser(user);
        
        // Guardamos el token en la base de datos
        this.tokenRepository.save(verificationToken);
        
        logger.info("Created verification token for user: {}", user.getEmail());

        // Enviamos el correo electrónico de verificación
        String verificationLink = frontendUrl + "/verify-email?token=" + verificationToken.getToken();
        this.emailService.sendEmail(user.getEmail(), verificationLink, user.getUsername(), "Verify your account - Family Finance", EmailType.VERIFY_ACCOUNT);
    }

    /**
     * Validates a verification token and activates the user account if valid.
     * Checks if token exists, is not used, and is not expired.
     * 
     * @param token the token string to validate
     * @return the verified user
     * @throws RuntimeException if token is invalid, expired, or already used
     */
    @Override
    @Transactional
    public User validateVerificationToken(String token) {
        // Buscamos el token por su token y si no existe lanzamos una excepción
        EmailVerificationToken verificationToken = this.tokenRepository.findByToken(token).orElseThrow(() -> new ResourceNotFoundException("Invalid verification token"));

        // Comprobamos si el token ya ha sido utilizado
        if (verificationToken.isUsed()) {
            logger.warn("Verification token already used: {}", token);
            throw new AuthenticationException("Este token ya ha sido utilizado");
        }

        // Comprobamos si el token ha expirado
        if (verificationToken.isExpired()) {
            logger.warn("Verification token expired: {}", token);
            throw new AuthenticationException("The token has expired. Please request a new one");
        }

        // Activamos el usuario
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        this.userRepository.save(user);

        // Marcamos el token como utilizado
        verificationToken.setUsed(true);
        this.tokenRepository.save(verificationToken);

        logger.info("Email verified successfully for user: {}", user.getEmail());

        // Enviamos el correo electrónico de bienvenida
        this.emailService.sendEmail(user.getEmail(), "", user.getUsername(), "Welcome to Family Finance!", EmailType.WELCOME);

        // Retornamos el usuario
        return user;
    }

    /**
     * Deletes all existing tokens for a user.
     * 
     * @param user the user whose tokens should be deleted
     */
    @Override
    @Transactional
    public void deleteExistingTokens(User user) {
        // Eliminamos todos los tokens existentes para el usuario
        this.tokenRepository.deleteByUser(user);
        logger.debug("Deleted existing tokens for user: {}", user.getEmail());
    }
}
