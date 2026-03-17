package com.alejandrodev.familyfinanceapi.security.user;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

   private UUID id;
   private String username;
   private String password;
   private List<GrantedAuthority> authorities;

   public CustomUserDetails(UUID id, String username, String password,  List<GrantedAuthority> authorities) {
      this.id = id;
      this.username = username;
      this.password = password;
      this.authorities = authorities;
   }

   public CustomUserDetails(UUID id, String username,  List<GrantedAuthority> authorities) {
      this.id = id;
      this.username = username;
      this.password = null;
      this.authorities = authorities;
   }

   public UUID getId() {
      return id;
   }

   @Override
   public Collection<? extends GrantedAuthority> getAuthorities() {
      return authorities;
   }

   @Override
   public String getUsername() {
      return username;
   }

   @Override
   public boolean isAccountNonExpired() {
      return true;
   }

   @Override
   public boolean isAccountNonLocked() {
      return true;
   }

   @Override
   public boolean isCredentialsNonExpired() {
      return true;
   }

   @Override
   public boolean isEnabled() {
      return true;
   }

   @Override
   public String getPassword() {
      return password;
   }
}
