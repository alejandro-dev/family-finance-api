package com.alejandrodev.familyfinanceapi.entities;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * JPA entity that represents a category in the system.
 * 
 * A category can be assigned to multiple expenses via a Many-to-Many relationship
 * defined in the {@link Category} entity.
*/
@Entity
@Table(name="categories")
public class Category {
   /** Unique identifier of the category */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Name of the category */
   @NotBlank
   private String name;

   /** Category of the expense */
   @OneToMany(mappedBy = "category")
   @JsonIgnore
   private List<Expense> expenses;

   // Getters and Setters
   public UUID getId() {
      return id;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public List<Expense> getExpenses() {
      return expenses;
   }

   public void setExpenses(List<Expense> expenses) {
      this.expenses = expenses;
   }
}
