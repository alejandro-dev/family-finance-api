package com.alejandrodev.familyfinanceapi.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.family_member_invitations.FamilyMemberInvitationCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyMemberInvitationsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/family-member-invitations")
public class FamilyMemberInvitationsController {

   private final IFamilyMemberInvitationsService service;

   /**
    * Constructor for FamilyMemberInvitationsController.
    *
    * @param service the service implementation for family member invitations operations
    */
   public FamilyMemberInvitationsController(IFamilyMemberInvitationsService service) {
      this.service = service;
   }

   /**
    * Creates a new family member invitation in the system.
    * Accessible to users with roles ADMIN.
    * 
    * @param dto the data transfer object containing the email to invite
    * @return a {@link ResponseEntity} with HTTP 200 OK if the invitation was created successfully
    */
   @PostMapping("/invitation")
   public ResponseEntity<Void> sendFamilyMemberInvitation(@Valid @RequestBody FamilyMemberInvitationCreateDTO dto) {
      this.service.sendFamilyMemberInvitation(dto);
      return ResponseEntity.ok().build();
   }

   @PostMapping("/register")
   public ResponseEntity<Map<String, String>> createFamilyMemberInvitation(@RequestParam String token, @Valid @RequestBody UserCreateRequestDTO dto) {
      this.service.registerUserFromInvitation(token, dto);
      return ResponseEntity.ok(Map.of(
         "message", "Family member registered successfully",
         "username", dto.username()
      ));
   }

}
