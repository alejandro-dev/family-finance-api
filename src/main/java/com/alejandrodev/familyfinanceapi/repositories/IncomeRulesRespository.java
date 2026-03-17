package com.alejandrodev.familyfinanceapi.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alejandrodev.familyfinanceapi.entities.IncomeRule;

/**
 * Repository interface for managing {@link IncomeRule} entities.
 * 
 * Extends both {@link JpaRepository} for CRUD and pagination support,
 * and {@link JpaSpecificationExecutor} for dynamic filtering using
 * Specifications.
 * 
 */
public interface IncomeRulesRespository extends JpaRepository<IncomeRule, UUID>, JpaSpecificationExecutor<IncomeRule> {
   
   /**
    * Finds income rules by their date and active status.
    * 
    * @param today the current date
    * @return a list of {@link IncomeRule} representing all income rules.
    */
   List<IncomeRule> findByIsActiveTrueAndDateLessThanEqual(LocalDate today);
}
