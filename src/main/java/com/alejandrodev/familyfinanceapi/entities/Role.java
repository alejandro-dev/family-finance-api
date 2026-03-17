package com.alejandrodev.familyfinanceapi.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity that represents a role in the system.
 * 
 * A role can be assigned to multiple users via a Many-to-Many relationship
 * defined in the {@link User} entity.
*/
@Entity
@Table(name = "roles")
public class Role {
   /** Unique identifier of the role */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Name of the role (e.g., ADMIN, USER) */
   private String name;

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
}
