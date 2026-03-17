package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "families")
public class Family {
   /** Unique identifier of the family */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Name of the family */
   @NotBlank
   private String name;

   /** List of family members */
   @OneToMany(mappedBy = "family")
   private List<FamilyMember> members;

   /** Timestamp when the family was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /** Timestamp of the last update */
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   /**
    * Sets default values before persisting a new record.
    * - createdAt = current timestamp
    * - updatedAt = current timestamp
    */
   @PrePersist
   protected void onCreate() {
      this.createdAt = LocalDateTime.now();
      this.updatedAt = LocalDateTime.now();
   }

   /**
    * Updates timestamp before modifying an existing record.
    */
   @PreUpdate
   protected void onUpdate() {
      this.updatedAt = LocalDateTime.now();
   }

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

   public List<FamilyMember> getMembers() {
      return members;
   }

   public void setMembers(List<FamilyMember> members) {
      this.members = members;
   }

   public LocalDateTime getCreatedAt() {
      return createdAt;
   }

   public void setCreatedAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
   }

   public LocalDateTime getUpdatedAt() {
      return updatedAt;
   }

   public void setUpdatedAt(LocalDateTime updatedAt) {
      this.updatedAt = updatedAt;
   }

   
}
