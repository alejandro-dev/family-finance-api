package com.alejandrodev.familyfinanceapi.services.user;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.services.auth.IEmailVerificationService;

@Service
public class UserVerificationService {

   private final IEmailVerificationService emailVerificationService;
   private final UserRepository userRepository;

   /**
    * Constructor for UserVerificationService.
    *
    * @param emailVerificationService Email verification service for user registration.
    * @param userRepository Repository for User entities.
    */
   public UserVerificationService(IEmailVerificationService emailVerificationService, UserRepository userRepository) {
      this.emailVerificationService = emailVerificationService;
      this.userRepository = userRepository;
   }

   public void sendVerificationEmail(UUID userId) {
      User createdUser = this.userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found after registration"));
      this.emailVerificationService.createVerificationToken(createdUser);
   }
}
