package com.alejandrodev.familyfinanceapi.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alejandrodev.familyfinanceapi.entities.Family;

/**
 * Repository for {@link Family} entity.
 * Provides CRUD operations through {@link JpaRepository}.
 */
public interface FamilyRepository extends JpaRepository<Family, UUID> {

}
