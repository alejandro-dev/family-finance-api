package com.alejandrodev.familyfinanceapi.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;
import com.alejandrodev.familyfinanceapi.security.user.CustomUserDetails;

class SecurityUtilTest {

   private final SecurityUtil securityUtil = new SecurityUtil();

   @AfterEach
   void tearDown() {
      SecurityContextHolder.clearContext();
   }

   @Test
   void shouldResolveCurrentUserAndFamilyDataFromCustomAuthDataPrincipal() {
      UUID userId = UUID.randomUUID();
      UUID familyId = UUID.randomUUID();
      UUID familyMemberId = UUID.randomUUID();

      CustomAuthData authData = new CustomAuthData(
            userId,
            "alex",
            "alex@test.com",
            familyId,
            familyMemberId,
            List.of("ROLE_ADMIN", "ROLE_OWNER_USER"));

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            authData,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_OWNER_USER")));

      SecurityContextHolder.getContext().setAuthentication(authentication);

      assertEquals(userId, securityUtil.getCurrentUserId());
      assertEquals(familyId, securityUtil.getCurrentFamilyId());
      assertEquals(familyMemberId, securityUtil.getCurrentFamilyMemberId());
      assertTrue(securityUtil.isAdmin());
      assertTrue(securityUtil.isOwnerUser());
   }

   @Test
   void shouldResolveCurrentUserFromCustomUserDetailsPrincipal() {
      UUID userId = UUID.randomUUID();
      CustomUserDetails principal = new CustomUserDetails(
            userId,
            "alex",
            List.of(new SimpleGrantedAuthority("ROLE_OWNER_USER")));

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            principal,
            null,
            principal.getAuthorities());

      SecurityContextHolder.getContext().setAuthentication(authentication);

      assertEquals(userId, securityUtil.getCurrentUserId());
      assertTrue(securityUtil.isOwnerUser());
   }

   @Test
   void shouldThrowWhenAuthenticationIsMissing() {
      SecurityContextHolder.clearContext();

      assertThrows(AuthenticationCredentialsNotFoundException.class, () -> securityUtil.getCurrentUserId());
   }

   @Test
   void shouldThrowWhenPrincipalTypeIsUnsupported() {
      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken("anonymousUser", null);
      SecurityContextHolder.getContext().setAuthentication(authentication);

      IllegalStateException exception = assertThrows(IllegalStateException.class, () -> securityUtil.getCurrentUserId());
      assertTrue(exception.getMessage().contains(String.class.getName()));
   }
}
