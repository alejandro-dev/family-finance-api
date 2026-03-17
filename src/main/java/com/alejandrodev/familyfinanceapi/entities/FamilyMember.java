package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JPA entity that represents a family member in the system.
 * A family member can optionally be linked to a user account.
 */
@Entity
@Table(name = "family_members")
public class FamilyMember {
   /** Unique identifier of the family member */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Name of the user */
   @NotBlank
   private String name;

   /** Date of birth of the user */
   @NotNull
   @Column(name = "birth_date")
   private LocalDate birthDate;

   /** Indicates whether the family member is active or disabled */
   private boolean enabled;

   /** Timestamp when the family member was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /** Timestamp of the last update */
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   /** Associated user account, can be null if the family member does not have a user account */
   @OneToOne
   @JoinColumn(name = "user_id")
   private User user;

   /** Associated family */
   @ManyToOne
   @JoinColumn(name = "family_id", nullable = false)
   @OnDelete(action = OnDeleteAction.CASCADE)
   @JsonIgnore
   private Family family;

   /** 
    * Expenses associated with the user 
    * One-to-Many relationship with {@link Expense}.
    */
   @OneToMany(mappedBy = "familyMember")
   @JsonIgnore
   private List<Expense> expenses;

   
   /**
    * Sets default values before persisting a new record.
    * - createdAt = current timestamp
    * - updatedAt = current timestamp
    */
   @PrePersist
   protected void onCreate() {
      this.enabled = true;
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

   public LocalDate getBirthDate() {
      return birthDate;
   }

   public void setBirthDate(LocalDate birthDate) {
      this.birthDate = birthDate;
   }

   public boolean isEnabled() {
      return enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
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

   public User getUser() {
      return user;
   }

   public void setUser(User user) {
      this.user = user;
   }

   public Family getFamily() {
      return family;
   }

   public void setFamily(Family family) {
      this.family = family;
   }

   public List<Expense> getExpenses() {
      return expenses;
   }

   public void setExpenses(List<Expense> expenses) {
      this.expenses = expenses;
   }
}
