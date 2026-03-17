package com.alejandrodev.familyfinanceapi.specification;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;

public class IncomeEntriesSpecifications {
   public static Specification<IncomeEntry> hasCategory(UUID category) {
      // Filtra por categoría
      return (root, query, builder) ->
               builder.equal(root.get("category").get("id"), category);
   }

   public static Specification<IncomeEntry> hasFamilyMemberId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("id"), userId);
   }

   public static Specification<IncomeEntry> hasFamilyId(UUID userId) {
      // Filtra por id del familiar asociado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("family").get("id"), userId);
   }

   public static Specification<IncomeEntry> hasEnabled(UUID userId) {
      // Filtra por id del familiar asociado si el familiar está habilitado
      return (root, query, builder) ->
               builder.equal(root.get("familyMember").get("enabled"), true);
   }
}
