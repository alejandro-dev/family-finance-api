package com.alejandrodev.familyfinanceapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.alejandrodev.familyfinanceapi.dto.auth.MeResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_member_invitations.FamilyMemberInvitationCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyMemberInvitationsService;
import com.alejandrodev.familyfinanceapi.services.user.IUserService;
import com.alejandrodev.familyfinanceapi.services.user.UserVerificationService;

class AuthControllerTest {

   @Test
   void meShouldReturnDataFromCustomAuthDataPrincipal() {
      AuthController controller = new AuthController(
            new NoopUserService(),
            new NoopFamilyMemberInvitationsService(),
            new UserVerificationService(null, null));

      UUID userId = UUID.randomUUID();
      UUID familyId = UUID.randomUUID();
      UUID familyMemberId = UUID.randomUUID();

      CustomAuthData authData = new CustomAuthData(
            userId,
            "alex",
            "alex@test.com",
            familyId,
            familyMemberId,
            java.util.List.of("ROLE_OWNER_USER"));

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            authData,
            null,
            java.util.List.of(new SimpleGrantedAuthority("ROLE_OWNER_USER")));

      ResponseEntity<MeResponseDTO> response = controller.me(authentication);

      assertEquals(200, response.getStatusCode().value());
      assertNotNull(response.getBody());
      assertEquals("alex", response.getBody().username());
      assertEquals("alex@test.com", response.getBody().email());
      assertFalse(response.getBody().isAdmin());
      assertEquals(familyId, response.getBody().familyId());
      assertEquals(familyMemberId, response.getBody().familyMemberId());
   }

   static class NoopUserService implements IUserService {
      @Override
      public Page<UserResponseDTO> findAll(int page, int size, String search) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO findById(UUID id) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO findByUsername(String username) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO register(UserCreateRequestDTO user) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO update(UserUpdateRequestDTO user, UUID id) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO changePassword(String newPassword) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void delete(UUID id) {
         throw new UnsupportedOperationException();
      }
   }

   static class NoopFamilyMemberInvitationsService implements IFamilyMemberInvitationsService {
      @Override
      public void sendFamilyMemberInvitation(FamilyMemberInvitationCreateDTO dto) {
         throw new UnsupportedOperationException();
      }

      @Override
      public User registerUserFromInvitation(String token, UserCreateRequestDTO dto) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void deleteExistingInvitations(String email) {
         throw new UnsupportedOperationException();
      }
   }
}
