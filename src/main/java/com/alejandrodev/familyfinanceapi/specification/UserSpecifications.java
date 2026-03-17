package com.alejandrodev.familyfinanceapi.specification;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.User;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class UserSpecifications {

   public static Specification<User> belongsToFamily(UUID family) {
      // Filtra por familia
      return (root, query, builder) -> {
         // JOIN User -> FamilyMember
         Join<Object, Object> familyMemberJoin = root.join("familyMember", JoinType.LEFT);

         // JOIN FamilyMember -> Family
         Join<Object, Object> familyJoin = familyMemberJoin.join("family", JoinType.LEFT);

         // WHERE family.id = :familyId
         return builder.equal(familyJoin.get("id"), family);
      };      
   }

   public static Specification<User> textSearch(String query) {
      // Filtro por texto de username e email
      return (root, q, builder) -> {
         if (query == null || query.trim().isEmpty()) {
               return builder.conjunction(); // no filtra nada
         }

         String like = "%" + query.toLowerCase() + "%";

         // Username
         Predicate usernameMatch = builder.like(builder.lower(root.get("username")), like);

         // Email
         Predicate emailMatch = builder.like(builder.lower(root.get("email")), like);;

         return builder.or(usernameMatch, emailMatch);
      };
   }

}
