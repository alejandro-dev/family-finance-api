package com.alejandrodev.familyfinanceapi.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.services.auth.IEmailVerificationService;

/**
 * REST controller for email verification operations.
 */
@RestController
@RequestMapping("/api/auth")
public class EmailVerificationController {

    private final IEmailVerificationService emailVerificationService;

    public EmailVerificationController(IEmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    /**
     * Verifies a user's email using the verification token.
     * 
     * @param token the verification token sent via email
     * @return ResponseEntity with success message
     */
    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        User user = emailVerificationService.validateVerificationToken(token);
        
        return ResponseEntity.ok(Map.of(
            "message", "Email verificado exitosamente",
            "username", user.getUsername()
        ));
    }
}
