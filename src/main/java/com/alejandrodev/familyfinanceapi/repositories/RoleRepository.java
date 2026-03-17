package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.alejandrodev.familyfinanceapi.entities.Role;

/**
 * Repository for {@link Role} entity.
 * Provides CRUD operations through {@link CrudRepository}.
 */
public interface RoleRepository extends CrudRepository<Role, UUID> {
   /**
     * Finds a role by its name.
     *
     * @param name the name of the role to find
     * @return an {@link Optional} containing the role if found, or empty if not found
   */
   public Optional<Role> findByName(String name);
}
