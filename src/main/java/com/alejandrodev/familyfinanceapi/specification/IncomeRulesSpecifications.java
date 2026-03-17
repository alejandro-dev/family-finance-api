package com.alejandrodev.familyfinanceapi.specification;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.IncomeRule;

public class IncomeRulesSpecifications {
   public static Specification<IncomeRule> hasCategory(UUID category) {
      // Filtra por categoría
      return (root, query, builder) ->
               builder.equal(root.get("category").get("id"), category);
   }

   public static Specification<IncomeRule> hasFamilyMemberId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("id"), userId);
   }

   public static Specification<IncomeRule> hasFamilyId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("family").get("id"), userId);
   }

   public static Specification<IncomeRule> hasEnabled(UUID userId) {
      // Filtra por id del familiar asociado si el familiar está habilitado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("enabled"), true);
   }
}
