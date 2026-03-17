package com.alejandrodev.familyfinanceapi.specification;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.FamilyMember;

public class FamilyMemberSpecifications {

   public static Specification<FamilyMember> hasFamilyId(UUID family) {
      // Filtra por familia
      return (root, query, builder) ->
               builder.equal(root.get("family").get("id"), family);
   }

   public static Specification<FamilyMember> isEnabled() {
      // Filtra por estado habilitado
      return (root, query, cb) ->
         cb.isTrue(root.get("enabled"));
   }

   public static Specification<FamilyMember> isDisabled() {
      // Filtra por estado deshabilitado
    return (root, query, cb) ->
        cb.isFalse(root.get("enabled"));
}
}
