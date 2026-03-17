package com.alejandrodev.familyfinanceapi.services.user;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Role;
import com.alejandrodev.familyfinanceapi.entities.User;

@Component
public class UserMapper {

   /**
    * Converts a {@link User} entity to {@link UserResponseDTO}.
    *
    * @param user the user entity to convert.
    * @return the converted {@link UserResponseDTO}.
    */
   public UserResponseDTO toResponseDTO(User user) {
      Set<String> roleNames = user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toSet());

      boolean isAdmin = roleNames.contains("ROLE_ADMIN");
      boolean isOwnerUser = roleNames.contains("ROLE_OWNER_USER");

      UUID familyId = null;
      UUID familyMemberId = null;

      if (user.getFamilyMember() != null && user.getFamilyMember().getFamily() != null) {
         familyId = user.getFamilyMember().getFamily().getId();
         familyMemberId = user.getFamilyMember().getId();
      }

      return new UserResponseDTO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.isEnabled(),
            isAdmin,
            isOwnerUser,
            familyId,
            familyMemberId,
            user.getCreatedAt());
   }
}
