package com.alejandrodev.familyfinanceapi.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alejandrodev.familyfinanceapi.entities.Category;

/**
 * Repository for {@link Category} entity.
 * Provides CRUD operations through {@link JpaRepository}.
 */
public interface CategoryRepository extends JpaRepository<Category, UUID>, JpaSpecificationExecutor<Category> {
   Optional<Category> findByName(String name);
}
