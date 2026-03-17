package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alejandrodev.familyfinanceapi.entities.User;

/**
 * Repository interface for managing {@link User} entities.
 * 
 * Extends both {@link JpaRepository} for CRUD and pagination support,
 * and {@link JpaSpecificationExecutor} for dynamic filtering using Specifications.
 * 
*/
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User>{
   /**
    * Finds a user by username.
    *
    * @param username the username of the user to find
    */
   public Optional<User> findByUsername(String username);

   /**
    * Finds a user by email.
    *
    * @param email the email of the user to find
    */
   public Optional<User> findByEmail(String email);
}
