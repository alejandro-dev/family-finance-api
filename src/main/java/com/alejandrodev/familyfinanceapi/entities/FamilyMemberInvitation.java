package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;

/**
 * JPA entity that represents an email verification token.
 * Used to verify user email addresses during registration.
 * Tokens expire after 15 minutes.
 */
@Entity
@Table(name = "family_member_invitations")
public class FamilyMemberInvitation {

   /** Token expiration time in minutes */
   private static final int EXPIRATION_MINUTES = 15;

   /** Unique identifier of the token */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** The token string value (UUID) */
   @Column(unique = true, nullable = false)
   private String token;

   /** The email string value (UUID) */
   @Column(unique = true, nullable = false)
   @Email
   private String email;

   /** Family associated with this invitation */
   @OneToOne
   @JoinColumn(name = "family_id", referencedColumnName = "id")
   private Family family;

   /** Timestamp when the token expires */
   @Column(name = "expiry_date", nullable = false)
   private LocalDateTime expiryDate;

   /** Indicates whether the token has been used */
   @Column(nullable = false)
   private boolean used;

   /** Timestamp when the token was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /**
    * Sets default values before persisting a new record.
    * - token = random UUID string
    * - expiryDate = current time + 15 minutes
    * - used = false
    * - createdAt = current timestamp
    */
   @PrePersist
   protected void onCreate() {
      this.token = UUID.randomUUID().toString();
      this.expiryDate = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);
      this.used = false;
      this.createdAt = LocalDateTime.now();
   }

   /**
    * Checks if the token has expired.
    * @return true if the current time is after the expiry date
    */
   public boolean isExpired() {
      return LocalDateTime.now().isAfter(this.expiryDate);
   }

   // Getters and Setters
   public UUID getId() {
      return id;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public String getToken() {
      return token;
   }

   public void setToken(String token) {
      this.token = token;
   }

   public Family getFamily() {
      return family;
   }

   public void setFamily(Family family) {
      this.family = family;
   }

   public LocalDateTime getExpiryDate() {
      return expiryDate;
   }

   public void setExpiryDate(LocalDateTime expiryDate) {
      this.expiryDate = expiryDate;
   }

   public boolean isUsed() {
      return used;
   }

   public void setUsed(boolean used) {
      this.used = used;
   }

   public LocalDateTime getCreatedAt() {
      return createdAt;
   }

   public void setCreatedAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
   }

   public String getEmail() {
      return email;
   }

   public void setEmail(String email) {
      this.email = email;
   }
}
