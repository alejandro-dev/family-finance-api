package com.alejandrodev.familyfinanceapi.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.alejandrodev.familyfinanceapi.entities.Expense;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.projection.ExpenseSummary;

/**
 * Repository interface for managing {@link Expense} entities.
 * 
 * Extends both {@link JpaRepository} for CRUD and pagination support,
 * and {@link JpaSpecificationExecutor} for dynamic filtering using
 * Specifications.
 * 
 */
public interface ExpenseRepository extends JpaRepository<Expense, UUID>, JpaSpecificationExecutor<Expense> {

	/**
	 * Finds expenses by their recurring status and recurring source ID.
	 * 
	 * @param today the current date
	 * @return a list of expenses with recurring status and recurring source ID
	*/
	List<Expense> findByIsRecurringTrueAndRecurringSourceIdIsNullAndDateLessThanEqual(LocalDate today);

	/**
	 * Finds expenses by their recurring status, recurring source ID, and period.
	 * 
	 * @param recurringSourceId the ID of the recurring source expense
	 * @param periodYearMonth the period of the recurring source expense
	 * @return a list of expenses with recurring status, recurring source ID, and period
	 */ 
	boolean existsByRecurringSourceIdAndPeriodYearMonth(UUID recurringSourceId, String periodYearMonth);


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
			        COALESCE(SUM(e.amount), 0) AS totalAmount,
			        e.category.name AS categoryName
			    FROM Expense e
			    WHERE e.familyMember.family.id = :familyId
				   AND (:familyMemberId IS NULL OR e.familyMember.id = :familyMemberId)
			      AND (:categoryId IS NULL OR e.category.id = :categoryId)
			      AND (:startDate IS NULL OR e.date >= :startDate)
			      AND (:endDate IS NULL OR e.date <= :endDate)
			    GROUP BY e.category.name
			""")
	List<ExpenseSummary> sumTotalAmount(
			@Param("familyId") UUID familyId,
			@Param("familyMemberId") UUID familyMemberId,
			@Param("categoryId") UUID categoryId,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);
}