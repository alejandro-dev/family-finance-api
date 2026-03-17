package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IncomeSourceType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "income_entries")
public class IncomeEntry {
   /** Unique identifier of the income entry */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** Category of the income rule */
   @ManyToOne
   @JoinColumn(name="category_id", nullable = false)
   private Category category;

   /** Income rule that is the owner of the income entry */
   @ManyToOne
   @JoinColumn(name = "family_member_id", nullable = false)
   @OnDelete(action = OnDeleteAction.CASCADE)
   private FamilyMember familyMember;

   /** Income rule that is the owner of the income entry */
   @ManyToOne
   @JoinColumn(name = "income_rule_id")
   @OnDelete(action = OnDeleteAction.CASCADE)
   private IncomeRule incomeRule;

   /** Description of the income entry */
   @NotBlank
   private String description;

   /** Amount of the income entry */
   private double amount;

   @Enumerated(EnumType.STRING)
   @Column(name = "source_type")
   private IncomeSourceType sourceType;

   /** Indicates whether the income entry is active or disabled */
   @Column(name = "is_active")
   private boolean isActive;

   /** Date of the income entry */
   @NotNull
   private LocalDate date;

   /** Period marker (YYYY-MM) for generated recurring expenses */
   @Column(name = "period_year_month", length = 7)
   private String periodYearMonth;

   /** Timestamp when the income entry was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /** Timestamp of the last update */
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   /**
     * Sets default values before persisting a new record.
     * - isActive = true
     * - createdAt = current timestamp
     * - updatedAt = current timestamp
   */
   @PrePersist
   protected void onCreate() {
      this.isActive = true;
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

   public IncomeRule getIncomeRule() {
      return incomeRule;
   }

   public void setIncomeRule(IncomeRule incomeRule) {
      this.incomeRule = incomeRule;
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

   public IncomeSourceType getSourceType() {
      return sourceType;
   }

   public void setSourceType(IncomeSourceType sourceType) {
      this.sourceType = sourceType;
   }

   public boolean isActive() {
      return isActive;
   }

   public void setActive(boolean isActive) {
      this.isActive = isActive;
   }

   public LocalDate getDate() {
      return date;
   }

   public void setDate(LocalDate date) {
      this.date = date;
   }

   public String getPeriodYearMonth() {
      return periodYearMonth;
   }

   public void setPeriodYearMonth(String periodYearMonth) {
      this.periodYearMonth = periodYearMonth;
   }   
}
