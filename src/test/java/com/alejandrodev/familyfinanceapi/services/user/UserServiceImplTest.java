package com.alejandrodev.familyfinanceapi.services.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Role;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;

class UserServiceImplTest {

   @AfterEach
   void tearDown() {
      SecurityContextHolder.clearContext();
   }

   @Test
   void changePasswordShouldWorkWithCustomAuthDataPrincipal() {
      UUID userId = UUID.randomUUID();
      String rawPassword = "my-new-password";
      String encodedPassword = "encoded-password";

      CustomAuthData authData = new CustomAuthData(
            userId,
            "alex",
            "alex@test.com",
            UUID.randomUUID(),
            UUID.randomUUID(),
            List.of("ROLE_USER"));

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            authData,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));

      SecurityContextHolder.getContext().setAuthentication(authentication);

      User persistedUser = buildUser(userId);
      AtomicReference<User> storedUser = new AtomicReference<>(persistedUser);
      AtomicReference<String> encodedInput = new AtomicReference<>();

      UserRepository userRepository = (UserRepository) Proxy.newProxyInstance(
            UserRepository.class.getClassLoader(),
            new Class<?>[] { UserRepository.class },
            (proxy, method, args) -> {
               return switch (method.getName()) {
                  case "findById" -> Optional.of(storedUser.get());
                  case "save" -> {
                     User updated = (User) args[0];
                     storedUser.set(updated);
                     yield updated;
                  }
                  case "toString" -> "UserRepositoryStub";
                  case "hashCode" -> System.identityHashCode(proxy);
                  case "equals" -> proxy == args[0];
                  default -> throw new UnsupportedOperationException("Unsupported repository method in test: " + method.getName());
               };
            });

      PasswordEncoder passwordEncoder = new PasswordEncoder() {
         @Override
         public String encode(CharSequence rawPasswordValue) {
            encodedInput.set(rawPasswordValue.toString());
            return encodedPassword;
         }

         @Override
         public boolean matches(CharSequence rawPasswordValue, String encodedPasswordValue) {
            return false;
         }
      };

      UserServiceImpl userService = new UserServiceImpl(
            userRepository,
            passwordEncoder,
            new SecurityUtil(),
            null,
            new UserMapper(),
            null,
            null);

      UserResponseDTO result = userService.changePassword(rawPassword);

      assertNotNull(result);
      assertEquals(userId, result.id());
      assertEquals(encodedPassword, storedUser.get().getPassword());
      assertEquals(rawPassword, encodedInput.get());
   }

   private User buildUser(UUID userId) {
      User user = new User();
      user.setId(userId);
      user.setUsername("alex");
      user.setEmail("alex@test.com");
      user.setPassword("old-password");
      user.setEnabled(true);
      user.setCreatedAt(LocalDateTime.now());

      Role role = new Role();
      role.setName("ROLE_USER");
      user.setRoles(List.of(role));
      return user;
   }
}
