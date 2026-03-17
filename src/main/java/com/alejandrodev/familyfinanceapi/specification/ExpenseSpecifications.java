package com.alejandrodev.familyfinanceapi.specification;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.Expense;

public class ExpenseSpecifications {

   public static Specification<Expense> hasCategory(UUID category) {
      // Filtra por categoría
      return (root, query, builder) ->
               builder.equal(root.get("category").get("id"), category);
   }

   public static Specification<Expense> isBetweenDates(LocalDate start, LocalDate end) {
      // Filtra por fecha
      return (root, query, builder) ->
               builder.between(root.get("date"), start, end);
   }

   public static Specification<Expense> isAfterDate(LocalDate start) {
      // Filtra por fecha de comienzo
      return (root, query, builder) ->
               builder.greaterThanOrEqualTo(root.get("date"), start);
   }

   public static Specification<Expense> isBeforeDate(LocalDate end) {
      // Filtra por fecha de fin
      return (root, query, builder) ->
               builder.lessThanOrEqualTo(root.get("date"), end);
   }

   public static Specification<Expense> hasFamilyMemberId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("id"), userId);
   }

   public static Specification<Expense> hasFamilyId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("family").get("id"), userId);
   }

   public static Specification<Expense> hasEnabled(UUID userId) {
      // Filtra por id del familiar asociado si el familiar está habilitado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("enabled"), true);
   }
}
