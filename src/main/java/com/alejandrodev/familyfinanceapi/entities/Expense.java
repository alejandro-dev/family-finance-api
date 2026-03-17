package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JPA entity that represents a system expense.
 * A expense can have only one category, and categories can be shared between expenses.
 * A expense can have only one user, and users can be shared between expenses.
*/
@Entity
@Table(name="expenses")
public class Expense {
   /** Unique identifier of the expense */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Description of the expense */
   @NotBlank
   private String description;

   /** Amount of the expense */
   private double amount;

   /** Category of the expense */
   @ManyToOne
   @JoinColumn(name="category_id")
   private Category category;

   /** Family member that is the owner of the expense */
   @ManyToOne
   @JoinColumn(name = "family_member_id", nullable = false)
   @OnDelete(action = OnDeleteAction.CASCADE)
   private FamilyMember familyMember;

   /** Date of the expense */
   @NotNull
   private LocalDate date;

   /** Indicates whether the expense is recurring or not */
   @Column(name = "is_recurring")
   private boolean isRecurring;

   /** Reference to the recurring source expense */
   @Column(name = "recurring_source_id", columnDefinition = "BINARY(16)")
   private UUID recurringSourceId;

   /** Period marker (YYYY-MM) for generated recurring expenses */
   @Column(name = "period_year_month", length = 7)
   private String periodYearMonth;

   /** Timestamp when the expense was created */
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
      // Si no hay fecha, asignamos la actual
      if (this.date == null) this.date = LocalDate.now();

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

   // Getters and Setters
   public UUID getId() {
      return id;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public String getDescription() {
      return description;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public double getAmount() {
      return amount;
   }

   public void setAmount(double amount) {
      this.amount = amount;
   }

   public Category getCategory() {
      return category;
   }

   public void setCategory(Category category) {
      this.category = category;
   }

   public FamilyMember getFamilyMember() {
      return familyMember;
   }

   public void setFamilyMember(FamilyMember familyMember) {
      this.familyMember = familyMember;
   }

   public LocalDate getDate() {
      return date;
   }

   public void setDate(LocalDate date) {
      this.date = date;
   }

   public boolean getIsRecurring() {
      return isRecurring;
   }

   public void setRecurring(boolean isRecurring) {
      this.isRecurring = isRecurring;
   }

   public UUID getRecurringSourceId() {
      return recurringSourceId;
   }

   public void setRecurringSourceId(UUID recurringSourceId) {
      this.recurringSourceId = recurringSourceId;
   }

   public String getPeriodYearMonth() {
      return periodYearMonth;
   }

   public void setPeriodYearMonth(String periodYearMonth) {
      this.periodYearMonth = periodYearMonth;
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
