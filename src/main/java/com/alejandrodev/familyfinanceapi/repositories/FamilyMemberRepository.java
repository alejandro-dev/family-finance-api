package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;

/**
 * Repository interface for managing {@link FamilyMember} entities.
 * 
 * Extends both {@link JpaRepository} for CRUD and pagination support,
 * and {@link JpaSpecificationExecutor} for dynamic filtering using Specifications.
 * 
*/
public interface FamilyMemberRepository extends JpaRepository<FamilyMember, UUID>, JpaSpecificationExecutor<FamilyMember> {
   /**
    * Finds a {@link FamilyMember} by its user ID.
    * 
    * @param userId the user ID to search for
    * @return an {@link Optional} containing the {@link FamilyMember} if found, or an empty {@link Optional} otherwise
    * @throws ResourceNotFoundException if the {@link FamilyMember} is not found
    *
    */
   Optional<FamilyMember> findByUserId(UUID userId);
}
