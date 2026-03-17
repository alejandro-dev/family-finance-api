package com.alejandrodev.familyfinanceapi.services.user;

import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Component
public class UserAccessPolicy {

   private final SecurityUtil securityUtil;

   /**
    * Constructor for UserAccessPolicy.
    *
    * @param securityUtil Security utility for user roles and permissions.
    */
   public UserAccessPolicy(SecurityUtil securityUtil) {
      this.securityUtil = securityUtil;
   }

   /**
    * Validates if the user has access to the user.
    * If the user is not an admin, it checks if the expense belongs to the current user.
    * @throws ResourceNotFoundException if the user does not have access.
    * @param user
    * @return void
    */
   public void validateCanReadUser(User user) {
      // Si es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Consultamos el id de la familia del usuario
      UUID currentFamilyId = this.securityUtil.getCurrentFamilyId();

      // Verificamos si el usuario pertenece a alguien de la misma familia y si no lo es lanzamos una excepción
      if (user.getFamilyMember() == null || user.getFamilyMember().getFamily() == null || !user.getFamilyMember().getFamily().getId().equals(currentFamilyId)) throw new ResourceNotFoundException("User not found");
   }

   /**
    * Validates if the user has access to change the password of another user.
    * If the user is not an admin, it checks if the user is the target user.
    * @throws AccessDeniedException if the user does not have access.
    * @param targetUserId the id of the user to change the password of.
    * @return void
    */
   public void validateCanChangePassword(UUID targetUserId) {
      // Si es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Consultamos el id del usuario
      UUID currentUserId = this.securityUtil.getCurrentUserId();

      // Verificamos si el usuario es el mismo que el usuario a cambiar la contraseña
      if (!currentUserId.equals(targetUserId)) throw new AccessDeniedException("You cannot change another user's password");
   }
}
