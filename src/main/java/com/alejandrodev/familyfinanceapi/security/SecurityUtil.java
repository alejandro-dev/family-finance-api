package com.alejandrodev.familyfinanceapi.security;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;
import com.alejandrodev.familyfinanceapi.security.user.CustomUserDetails;

@Component
public class SecurityUtil {

   // Devuelve un usuario "actual" homogéneo para código legado. Si el principal viene como CustomAuthData (flujo JWT), lo adaptamos a CustomUserDetails.
   public CustomUserDetails getCurrentUser() {
      Object principal = this.getPrincipalOrThrow();

      // Caso clásico: autenticación de Spring con CustomUserDetails
      if (principal instanceof CustomUserDetails userDetails) return userDetails;

      // Caso JWT validado: el principal es CustomAuthData y lo convertimos a UserDetails
      if (principal instanceof CustomAuthData authData) {
         List<GrantedAuthority> authorities = authData.getRoles() == null
               ? List.of()
               : authData.getRoles().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());

         return new CustomUserDetails(authData.getUserId(), authData.getUsername(), authorities);
      }

      // Si llega otro tipo, fallamos explícitamente para detectar errores de configuración
      throw this.unsupportedPrincipalType(principal);
   }

   // Devuelve el ID del usuario "actual" homogéneo para código legado.
   public UUID getCurrentUserId(){
      Object principal = this.getPrincipalOrThrow();

      if (principal instanceof CustomAuthData authData) return authData.getUserId();
      if (principal instanceof CustomUserDetails userDetails) return userDetails.getId();

      throw this.unsupportedPrincipalType(principal);
   }

   // Devuelve datos de autenticación (familyId, roles, etc.). Si el principal es CustomUserDetails, construye un CustomAuthData mínimo.
   private CustomAuthData getAuthData() {
      Object principal = this.getPrincipalOrThrow();

      if (principal instanceof CustomAuthData authData) return authData;

      if (principal instanceof CustomUserDetails userDetails) {
         List<String> roles = userDetails.getAuthorities() == null
               ? List.of()
               : userDetails.getAuthorities().stream().map(authority -> authority.getAuthority()).collect(Collectors.toList());

         return new CustomAuthData(userDetails.getId(), userDetails.getUsername(), null, null, null, roles);
      }

      throw this.unsupportedPrincipalType(principal);
   }

   // Punto único para validar que existe autenticación en el SecurityContext.
   private Object getPrincipalOrThrow() {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      if (authentication == null || authentication.getPrincipal() == null) {
         throw new AuthenticationCredentialsNotFoundException("No authentication principal found in SecurityContext");
      }
      return authentication.getPrincipal();
   }

   // Mensaje de error consistente cuando el principal no coincide con los tipos esperados.
   private IllegalStateException unsupportedPrincipalType(Object principal) {
      return new IllegalStateException("Unsupported authentication principal type: " + principal.getClass().getName());
   }

   public UUID getCurrentFamilyId() {
      return this.getAuthData().getFamilyId();
   }

   public UUID getCurrentFamilyMemberId() {
      return this.getAuthData().getFamilyMemberId();
   }

   public boolean isAdmin() {
      return this.getAuthData().getRoles().stream().anyMatch(r -> r.equals("ROLE_ADMIN"));
   }

   public boolean isOwnerUser() {
      return this.getAuthData().getRoles().stream().anyMatch(r -> r.equals("ROLE_OWNER_USER"));
   }
}
