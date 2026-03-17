package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name="reset_password_tokens")
public class ResetPassword {

   /** Token expiration time in minutes */
   private static final int EXPIRATION_MINUTES = 5;

   /** Unique identifier of the token */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** The token string value (UUID) */
   @Column(unique = true, nullable = false)
   private String token;

   /** User associated with this verification token */
   @ManyToOne
   @JoinColumn(name = "user_id", referencedColumnName = "id")
   private User user;

   /** Timestamp when the token expires */
   @Column(name = "expiry_date", nullable = false)
   private LocalDateTime expiresAt;

   /** Indicates whether the token has been used */
   @Column(nullable = false)
   private boolean used;

   /** Timestamp when the token was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /**
     * Sets default values before persisting a new record.
     * - token = random UUID string
     * - expiresAt = current time + 15 minutes
     * - used = false
     * - createdAt = current timestamp
     */
   @PrePersist
   protected void onCreate() {
      this.token = UUID.randomUUID().toString();
      this.expiresAt = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);
      this.used = false;
      this.createdAt = LocalDateTime.now();
   }

   /**
     * Checks if the token has expired.
     * @return true if the current time is after the expiry date
   */
   public boolean isExpired() {
      return LocalDateTime.now().isAfter(this.expiresAt);
   }

   public void setToken(String token) {
      this.token = token;
   }

   public void setUser(User user) {
      this.user = user;
   }

   public User getUser() {
      return user;
   }

   public String getToken() {
      return token;
   }

   public void setUsed(boolean used) {
      this.used = used;
   }

   public boolean isUsed() {
      return used;
   }  
}
