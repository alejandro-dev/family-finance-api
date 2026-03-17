package com.alejandrodev.familyfinanceapi.services.user;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.specification.UserSpecifications;

/**
 * Service implementation for managing {@link User} entities.
 */
@Service
public class UserServiceImpl implements IUserService {

   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;
   private final SecurityUtil securityUtil;
   private final UserRoleService userRoleService;
   private final UserMapper userMapper;
   private final UserAccessPolicy userAccessPolicy;
   private final UserRegistrationService userRegistrationService;

   /**
    * Constructor for UserServiceImpl.
    *
    * @param userRepository Repository for User entities.
    * @param passwordEncoder Password encoder for hashing user passwords.
    * @param securityUtil Security utility for user roles and permissions.
    * @param userRoleService Service for resolving user roles.
    * @param userMapper Mapper for converting user entities to DTOs.
    * @param userAccessPolicy Access policy for user operations.
    * @param userRegistrationService Service for user registration.
    */
   public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, SecurityUtil securityUtil, UserRoleService userRoleService, UserMapper userMapper, UserAccessPolicy userAccessPolicy, UserRegistrationService userRegistrationService) {
      this.userRepository = userRepository;
      this.passwordEncoder = passwordEncoder;
      this.securityUtil = securityUtil;
      this.userRoleService = userRoleService;
      this.userMapper = userMapper;
      this.userAccessPolicy = userAccessPolicy;
      this.userRegistrationService = userRegistrationService;
   }

   /** 
    * Retrieves all users from the database and converts them to DTOs.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param search the search term for filtering users by username or email
    * @return an iterable of {@link UserResponseDTO} representing all users.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Transactional(readOnly = true)
   @Override
   public Page<UserResponseDTO> findAll(int page, int size, String search) {
      Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

      Specification<User> spec = Specification.allOf();

      if (this.securityUtil.isOwnerUser()) {
         spec = spec.and(UserSpecifications.belongsToFamily(this.securityUtil.getCurrentFamilyId()));
      }

      if (search != null && !search.isBlank()) {
         spec = spec.and(UserSpecifications.textSearch(search));
      }

      return this.userRepository.findAll(spec, pageable).map(this.userMapper::toResponseDTO);
   }

   /** 
    * Finds a user by their ID and converts it to a DTO.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param id UUID of the user to find.
    * @return an {@link Optional} containing {@link UserResponseDTO} if found.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Transactional(readOnly = true)
   @Override
   public UserResponseDTO findById(UUID id) {
      User user = this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
      this.userAccessPolicy.validateCanReadUser(user);
      return this.userMapper.toResponseDTO(user);
   }

   /** 
    * Finds a user by their username (username) and converts it to a DTO.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param username the username/username of the user.
    * @return an {@link Optional} containing {@link UserResponseDTO} if found.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Transactional(readOnly = true)
   @Override
   public UserResponseDTO findByUsername(String username) {
      User user = this.userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
      this.userAccessPolicy.validateCanReadUser(user);
      return this.userMapper.toResponseDTO(user);
   }

   /** 
    * Rgisters a new user in the system.
    *
    * @param user the user entity to create.
    * @return the created {@link UserResponseDTO}.
    */
   @Transactional
   @Override
   public UserResponseDTO register(UserCreateRequestDTO user) {
      return this.userRegistrationService.register(user);
   }

   /** 
    * Updates an existing user's name and roles.
    *
    * @param user user entity containing updated data.
    * Accessible to users with roles ADMIN.
    * @param id UUID of the user to update.
    * @return an {@link Optional} containing the updated {@link UserResponseDTO}.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public UserResponseDTO update(UserUpdateRequestDTO user, UUID id) {
      User userBd = this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

      userBd.setEnabled(user.enable());
      userBd.setRoles(this.userRoleService.resolveRoles(user.admin(), user.isOwnerUser()));

      User userUpdated = this.userRepository.save(userBd);
      return this.userMapper.toResponseDTO(userUpdated);
   }

   /** 
    * Deletes a user by ID.
    * Accessible to users with roles ADMIN.
    *
    * @param id UUID of the user to delete.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public void delete(UUID id) {
      User user = this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

      user.setEnabled(false);
      this.userRepository.save(user);
   }

   /** 
    * Changes the password of a user.
    *
    * @param id the user identifier
    * @param newPassword the new password
    * @return the updated user
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional
   @Override
   public UserResponseDTO changePassword(String newPassword) {
      UUID currentUserId = this.securityUtil.getCurrentUserId();

      // Buscamos el usario y si no existe lanzamos una excepcion
      User user = this.userRepository.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));

      // Actualizamos la contraseña
      user.setPassword(this.passwordEncoder.encode(newPassword));
      return this.userMapper.toResponseDTO(this.userRepository.save(user));
   }
}
