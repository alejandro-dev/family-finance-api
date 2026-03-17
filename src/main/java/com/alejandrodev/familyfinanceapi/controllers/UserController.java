package com.alejandrodev.familyfinanceapi.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.users.ChangePasswordRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.services.user.IUserService;

import jakarta.validation.Valid;

/**
 * REST controller for managing {@link User} entities.
 * Provides CRUD operations and endpoints to access users by ID or username.
 */
@RequestMapping("/api/users")
@RestController
public class UserController {

   private final IUserService userService;

   /**
    * Constructor for UserController.
    *
    * @param userService the service implementation for user operations
    */
   public UserController(IUserService userService) {
      this.userService = userService;
   }

   /**
    * Retrieves all users from the system.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param search the search term for filtering users by username or email
    * @return a {@link ResponseEntity} containing a list of all registered users
    */
   @GetMapping()
   public ResponseEntity<Iterable<UserResponseDTO>> getUsers(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String search
   ) {
      return ResponseEntity.ok(userService.findAll(page, size, search));
   }

   /**
    * Retrieves a user by their UUID.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param id the UUID of the user to retrieve
    * @return a {@link ResponseEntity} containing the user if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<UserResponseDTO> findUser(@PathVariable UUID id) {
      return ResponseEntity.ok(userService.findById(id));
   }

   /**
    * Retrieves a user by their username (email)
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param username the username/email of the user
    * @return a {@link ResponseEntity} containing the user if found, or HTTP 404 if not found
    */
   @GetMapping("/username/{username}")
   public ResponseEntity<UserResponseDTO> findUserByEmail(@PathVariable String username) {
      return ResponseEntity.ok(userService.findByUsername(username));
   }

   /**
    * Updates an existing user by their UUID.
    * Accessible only to users with the ADMIN role.
    *
    * @param id the UUID of the user to update
    * @param user the updated {@link User} data
    * @return a {@link ResponseEntity} containing the updated user, or HTTP 404 if not found
    */
   @PutMapping("/{id}")
   public ResponseEntity<UserResponseDTO> updateUser(@PathVariable UUID id, @Valid @RequestBody UserUpdateRequestDTO user) {
      UserResponseDTO updatedUser = this.userService.update(user, id);
      return ResponseEntity.ok(updatedUser); // 200 OK
   }

   /**
    * Deletes a user by their UUID.
    * Accessible only to users with the ADMIN role.
    *
    * @param id the UUID of the user to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
      this.userService.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }

   @PostMapping("/change-password")
   public ResponseEntity<Void> ChangePassword(@Valid @RequestBody ChangePasswordRequestDTO dto) {
      this.userService.changePassword(dto.password());
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }
}
