package com.alejandrodev.familyfinanceapi.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.projection.IncomesSummary;
import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IncomeSourceType;

public interface IncomeEntryRepository extends JpaRepository<IncomeEntry, UUID>, JpaSpecificationExecutor<IncomeEntry> {
   /**
    * Checks whether a generated income entry already exists for a rule and period.
    * 
    * @param incomeRuleId    the income rule identifier
    * @param sourceType      the source type to check
    * @param periodYearMonth the period marker in format YYYY-MM
    * @return true if a matching entry exists, false otherwise
    */
   boolean existsByIncomeRuleIdAndSourceTypeAndPeriodYearMonth(
         UUID incomeRuleId,
         IncomeSourceType sourceType,
         String periodYearMonth);

   /**
    * Sum expenses of a family by family member and dates
    * 
    * @param familyId
    * @param startDate
    * @param endDate
    * @return the total amount of expenses for the given family ID and dates
    * @throws ResourceNotFoundException if the family is not found
    *                                   SELECT COALESCE(SUM(e.amount), 0)
    */
   @Query("""
         SELECT
               COALESCE(SUM(ie.amount), 0) AS totalAmount,
               ie.category.name AS categoryName
         FROM IncomeEntry ie
         WHERE ie.familyMember.family.id = :familyId
               AND (:familyMemberId IS NULL OR ie.familyMember.id = :familyMemberId)
         AND (:categoryId IS NULL OR ie.category.id = :categoryId)
         AND (:startDate IS NULL OR ie.date >= :startDate)
         AND (:endDate IS NULL OR ie.date <= :endDate)
         GROUP BY ie.category.name
   """)
   List<IncomesSummary> sumTotalAmount(
         @Param("familyId") UUID familyId,
         @Param("familyMemberId") UUID familyMemberId,
         @Param("categoryId") UUID categoryId,
         @Param("startDate") LocalDate startDate,
         @Param("endDate") LocalDate endDate);
}
