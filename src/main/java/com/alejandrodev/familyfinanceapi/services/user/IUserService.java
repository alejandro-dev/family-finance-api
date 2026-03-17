package com.alejandrodev.familyfinanceapi.services.user;

import java.util.UUID;

import org.springframework.data.domain.Page;

import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserUpdateRequestDTO;

/**
 * Service interface for user-related operations.
 */
public interface IUserService {
   /**
    * Retrieves all users.
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param search the search term for filtering users by username or email
    * @return an iterable of {@link UserResponseDTO} representing all users.
    */
   Page<UserResponseDTO> findAll(int page, int size, String search);

   /**
    * Finds a user by ID.
    *
    * @param id the user identifier
    * @return an Optional containing the user if found
    */
   UserResponseDTO findById(UUID id);

   /**
    * Finds a user by username.
    *
    * @param username the user
    * @return an Optional containing the user if found
    */
   UserResponseDTO findByUsername(String username);

   /**
    * Register a new user with role USER.
    *
    * @param user the user object to be saved
    * @return the saved user
    */
   UserResponseDTO register(UserCreateRequestDTO user);

   /**
    * Updates an existing user.
    *
    * @param user new data to update
    * @param id   identifier of the user to update
    * @return the updated user
    */
   UserResponseDTO update(UserUpdateRequestDTO user, UUID id);

   /**
    * Changes the password of a user.
    *
    * @param id the user identifier
    * @param newPassword the new password
    * @return the updated user
    */
   UserResponseDTO changePassword(String newPassword);

   /**
    * Deletes (disables) a user by ID.
    *
    * @param id the user identifier
    */
   void delete(UUID id);
}
