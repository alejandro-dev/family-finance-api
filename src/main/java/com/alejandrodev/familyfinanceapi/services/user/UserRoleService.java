package com.alejandrodev.familyfinanceapi.services.user;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alejandrodev.familyfinanceapi.entities.Role;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.RoleRepository;

@Service
public class UserRoleService {

   private final RoleRepository roleRepository;

   /**
    * Constructor for UserRoleService.
    *
    * @param roleRepository Repository for Role entities.
    */
   public UserRoleService(RoleRepository roleRepository) {
      this.roleRepository = roleRepository;
   }

   /**
    * Resolves the roles for a user based on their permissions.
    *
    * @param isAdmin true if the user has the ADMIN role, false otherwise.
    * @param isOwnerUser true if the user has the OWNER_USER role, false otherwise.
    * @return a list of {@link Role} assigned to the user.
    */
   public List<Role> resolveRoles(boolean isAdmin, boolean isOwnerUser) {
      // Creamos una lista vacía para almacenar los roles
      List<Role> roles = new ArrayList<>();

      // Añadimos el rol USER por defecto
      roles.add(this.getRequiredRole("ROLE_USER"));

      // Añadimos el rol ADMIN si el usuario es admin
      if (isAdmin) roles.add(this.getRequiredRole("ROLE_ADMIN"));
      // Añadimos el rol OWNER_USER si el usuario es propietario de la familia
      else if (isOwnerUser) roles.add(this.getRequiredRole("ROLE_OWNER_USER"));

      return roles;
   }

   /**
    * Helper method to retrieve a role by its name.
    *
    * @param roleName the name of the role to retrieve.
    * @return the role with the given name.
    * @throws ResourceNotFoundException if the role does not exist.
    */
   private Role getRequiredRole(String roleName) {
      // Buscamos el rol por su nombre y lanzamos una excepción si no existe
      return this.roleRepository.findByName(roleName)
            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
   }
}
