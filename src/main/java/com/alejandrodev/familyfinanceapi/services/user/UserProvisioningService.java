package com.alejandrodev.familyfinanceapi.services.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;

@Service
public class UserProvisioningService {

   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;
   private final UserRoleService userRoleService;

   /**
    * Constructor for UserProvisioningService.
    *
    * @param userRepository Repository for User entities.
    * @param passwordEncoder Password encoder for hashing user passwords.
    * @param userRoleService Service for resolving user roles.
    */
   public UserProvisioningService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserRoleService userRoleService) {
      this.userRepository = userRepository;
      this.passwordEncoder = passwordEncoder;
      this.userRoleService = userRoleService;
   }

   /**
    * Creates a new user, encodes their password, assigns roles, 
    * and converts the saved entity to a DTO.
    * 
    * @param userDto the user data to create.
    * @param isOwnerUser true if the user is an owner user, false otherwise.
    * @return the created {@link User}.
    */
   public User createUser(UserCreateRequestDTO userDto, boolean isOwnerUser) {
      User newUser = new User();
      newUser.setUsername(userDto.username());
      newUser.setPassword(this.passwordEncoder.encode(userDto.password()));
      newUser.setEmail(userDto.email());
      newUser.setEnabled(true);
      newUser.setRoles(this.userRoleService.resolveRoles(false, isOwnerUser));

      return this.userRepository.save(newUser);
   }
}
