package com.alejandrodev.familyfinanceapi.specification;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.alejandrodev.familyfinanceapi.entities.Category;

public class CategoriesSpecifications {
   public static Specification<Category> textSearch(String query) {
      // Filtro por texto de username e email
      return (root, q, builder) -> {
         if (query == null || query.trim().isEmpty()) {
            return builder.conjunction(); // no filtra nada
         }

         String like = "%" + query.toLowerCase() + "%";

         // Name
         Predicate nameMatch = builder.like(builder.lower(root.get("name")), like);

         return builder.or(nameMatch);
      };
}
}
