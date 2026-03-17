package com.alejandrodev.familyfinanceapi.security.context;

import java.util.List;
import java.util.UUID;

public class CustomAuthData {
   private UUID userId;
   private String username;
   private String email;
   private UUID familyId;
   private UUID familyMemberId;
   private List<String> roles;

   public CustomAuthData(UUID userId, String username, String email,  UUID familyId, UUID familyMemberId, List<String> roles) {
      this.userId = userId;
      this.username = username;
      this.email = email;
      this.familyId = familyId;
      this.familyMemberId = familyMemberId;
      this.roles = roles;
   }

   public UUID getUserId() {
      return userId;
   }

   public UUID getFamilyId() {
      return familyId;
   }

   public UUID getFamilyMemberId() {
      return familyMemberId;
   }

   public String getUsername() {
      return username;
   }

   public List<String> getRoles() {
      return roles;
   }

   public String getEmail() {
      return email;
   }
}
