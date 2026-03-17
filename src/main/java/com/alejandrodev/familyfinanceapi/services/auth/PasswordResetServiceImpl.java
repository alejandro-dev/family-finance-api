package com.alejandrodev.familyfinanceapi.services.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alejandrodev.familyfinanceapi.dto.auth.ChangeResetPasswordRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.ResetPassword;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.ResourceGoneException;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.ResetPasswordRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.services.email.EmailType;
import com.alejandrodev.familyfinanceapi.services.email.IEmailService;

import jakarta.transaction.Transactional;

@Service
public class PasswordResetServiceImpl implements IPasswordResetService {

    private final ResetPasswordRepository resetPasswordRepository;
    private final UserRepository userRepository;
    private final IEmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public PasswordResetServiceImpl(ResetPasswordRepository resetPasswordRepository, UserRepository userRepository, IEmailService emailService, PasswordEncoder passwordEncoder) {
        this.resetPasswordRepository = resetPasswordRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Sends a password reset email to the specified user.
     * 
     * @param to the email address of the user to reset the password for
     * @throws ResourceNotFoundException if the user is not found
     */
    @Override
    @Transactional
    public void sendChangePasswordEmail(String to) {
        // Buscamos el usuario por su email y si no existe lanzamos una excepción
        User user = userRepository.findByEmail(to).orElseThrow(() -> new
                                            ResourceNotFoundException("User not found"));

        // Borramos todos los tokens existentes para el usuario
        this.resetPasswordRepository.deleteByUser(user);

        // Creamos un nuevo token para el usuario
        ResetPassword resetPassword = new ResetPassword();
        resetPassword.setUser(user);
        this.resetPasswordRepository.save(resetPassword);

        // Enviamo el email
        String link = frontendUrl + "/change-password?token=" + resetPassword.getToken();
        this.emailService.sendEmail(to, link, user.getUsername(), "Reset your password - Family Finance", EmailType.RESET_PASSWORD);
    } 

    /**
     * Verifies the password reset token and updates the user's password.
     * 
     * @param token the token to verify
     * @param password the new password
     * @throws ResourceNotFoundException if the token is not found
     */
    @Override
    @Transactional
    public void verifyPasswordResetToken(String token, ChangeResetPasswordRequestDTO request) {
        // Buscamos el token por su token y si no existe lanzamos una excepción
        ResetPassword resetPassword = this.resetPasswordRepository.findByToken(token).orElseThrow(() -> new
                                            ResourceNotFoundException("Not found reset password token"));

        // Comprobamos si el token ha expirado
        if(resetPassword.isExpired()) throw new ResourceGoneException("Reset password token expired");

        // Comprobamos si el token ya ha sido utilizado
        if(resetPassword.isUsed()) throw new ResourceGoneException("Reset password token already used");

        // Actualizamos la contraseña del usuario
        User user = resetPassword.getUser();
        user.setPassword(passwordEncoder.encode(request.password()));
        this.userRepository.save(user);

        // Marcamos el token como utilizado
        resetPassword.setUsed(true);
        this.resetPasswordRepository.save(resetPassword);
    }
}
