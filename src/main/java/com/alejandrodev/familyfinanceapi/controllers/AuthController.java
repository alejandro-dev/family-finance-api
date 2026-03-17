package com.alejandrodev.familyfinanceapi.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.auth.MeResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyMemberInvitationsService;
import com.alejandrodev.familyfinanceapi.services.user.IUserService;
import com.alejandrodev.familyfinanceapi.services.user.UserVerificationService;

import jakarta.validation.Valid;

@RequestMapping("/api/auth")
@RestController
public class AuthController {

   private final IUserService service;
   private final IFamilyMemberInvitationsService familyMemberInvitationsService;
   private final UserVerificationService userVerificationService;

   public AuthController(IUserService service, IFamilyMemberInvitationsService familyMemberInvitationsService, UserVerificationService userVerificationService) {
      this.service = service;
      this.familyMemberInvitationsService = familyMemberInvitationsService;
      this.userVerificationService = userVerificationService;
   }

   /**
    * Registers new user.
    * 
    * @param user the user data to register
    * @return a {@link ResponseEntity} containing the created user's data and a success message
    */
   @PostMapping("/register")
   public ResponseEntity<Map<String, Object>> registerOwner(@Valid @RequestBody UserCreateRequestDTO user) {
      UserResponseDTO userResponse = this.service.register(user);

      // Enviamos el correo electrónico de verificación
      this.userVerificationService.sendVerificationEmail(userResponse.id());

      return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
          "message", "User registered successfully. Please check your email to verify your account.",
          "user", userResponse
      ));
   }

   /**
    * Registers a user from a valid family invitation token.
    *
    * @param token the invitation token
    * @param user the user data to register
    * @return a {@link ResponseEntity} containing a success message
    */
   @PostMapping("/register-invited")
   public ResponseEntity<Map<String, Object>> registerInvited(@RequestBody @Valid UserCreateRequestDTO user, @RequestParam String token) {
      // Buscamos el usuario invitado por el token
      User invitedUser = this.familyMemberInvitationsService.registerUserFromInvitation(token, user);

      // Enviamos el correo electrónico de verificación
      this.userVerificationService.sendVerificationEmail(invitedUser.getId());

      return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
          "message", "Family member registered successfully. Please check your email to verify your account.",
          "username", invitedUser.getUsername(),
          "userId", invitedUser.getId()
      ));
   }

   /**
    * Retrieves the authenticated user's data.
    * 
    * @param authentication the authentication object containing the user's data
    * @return a {@link ResponseEntity} containing the user's data and a success message
    */
   @GetMapping("/me")
   public ResponseEntity<MeResponseDTO> me(Authentication authentication) {
      // Obtenemos los datos del usuario autenticado desde el contexto de seguridad
      CustomAuthData user = (CustomAuthData) authentication.getPrincipal();

      // Verificamos si el email del usuario está verificado
      boolean isAdmin = user.getRoles().contains("ROLE_ADMIN");

      // Creamos un objeto MeResponseDTO con los datos del usuario
      return ResponseEntity.ok(
         new MeResponseDTO(
            user.getUsername(),
            user.getEmail(),
            isAdmin,
            user.getFamilyId(),
            user.getFamilyMemberId()
         )
      );
   }
}
