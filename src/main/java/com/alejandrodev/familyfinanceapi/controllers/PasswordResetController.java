package com.alejandrodev.familyfinanceapi.controllers;

import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.auth.ChangeResetPasswordRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.auth.ResetPasswordRequestDTO;
import com.alejandrodev.familyfinanceapi.services.auth.IPasswordResetService;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/reset-password")
public class PasswordResetController {

   private final IPasswordResetService service;   

   public PasswordResetController(IPasswordResetService service) {
      this.service = service;
   }

   /**
    * Endpoint to request a password reset. Accepts an email address and processes the reset request.
    * @param request the password reset request containing the email address
    */
   @PostMapping()
   public ResponseEntity<Map<String, Object>> requestReset(@Valid @RequestBody ResetPasswordRequestDTO request) {
      this.service.sendChangePasswordEmail(request.email());
      return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
          "message", "An email with a link to change your password has been sent."
      ));
   }
   
   @PutMapping()
   public ResponseEntity<Map<String, Object>> changePassword(@RequestParam String token, @Valid @RequestBody ChangeResetPasswordRequestDTO request) {
      this.service.verifyPasswordResetToken(token, request);
      return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
          "message", "Password changed successfully."
      ));
   }
   
}
