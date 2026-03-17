package com.alejandrodev.familyfinanceapi.entities;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * JPA entity that represents a system user.
 * A user can have multiple roles, and roles can be shared between users.
 * The roles are mapped via a many-to-many relationship with a join table {@code users_roles}.
 */
@Entity
@Table(name = "users")
public class User {

   /** Unique identifier of the user */
   @Id
   @GeneratedValue
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;

   /** User's username, must be unique */
   @NotBlank
   @Column(unique = true)
   private String username;

   /** User's encoded password */
   @NotBlank
   private String password;

   /** User's email address, must be unique and valid */
   @NotBlank
   @Email
   @Column(unique = true)
   private String email;

   /** Indicates whether the user is active or disabled */
   private boolean enabled;

   /** Indicates whether the user's email has been verified */
   @Column(name = "email_verified")
   private boolean emailVerified;

   /** Timestamp when the user was created */
   @Column(name = "created_at")
   private LocalDateTime createdAt;

   /** Timestamp of the last update */
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   /**
    * Roles associated with the user.
    * 
    * Many-to-Many relationship with {@link Role}. Uses a join table {@code users_roles} with:
    * Join column: user_id → references users.id
    * Inverse join column: role_id → references roles.id
    * Unique constraint to prevent duplicate role assignments
   */
   @ManyToMany
   @JoinTable(
      name = "users_roles",
      joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id"),
      uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "role_id"})
   )
   private List<Role> roles;

   /**
    * Family member associated with the user.
    * 
    * One-to-One relationship with {@link FamilyMember}.
    * Mapped by the 'user' field in FamilyMember entity.
    */
   @OneToOne(mappedBy = "user")
   private FamilyMember familyMember;

   /**
    * Indicates whether the user is an administrator.
    * We put '@Transient' in the entity to avoid having to query the database
    * for every user to check if they are an administrator.
    */
   @Transient
   private boolean isAdmin;

   /**
     * Sets default values before persisting a new record.
     * - enabled = true
     * - emailVerified = false (user must verify email before login)
     * - createdAt = current timestamp
     * - updatedAt = current timestamp
   */
   @PrePersist
   protected void onCreate() {
      this.enabled = true;
      this.emailVerified = false;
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

   public String getEmail() {
      return email;
   }

   public void setEmail(String email) {
      this.email = email;
   }

   public String getPassword() {
      return password;
   }

   public void setPassword(String password) {
      this.password = password;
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

   public List<Role> getRoles() {
      return roles;
   }

   public void setRoles(List<Role> roles) {
      this.roles = roles;
   }

   public boolean isAdmin() {
      return isAdmin;
   }

   public void setAdmin(boolean isAdmin) {
      this.isAdmin = isAdmin;
   }

   public String getUsername() {
      return username;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public FamilyMember getFamilyMember() {
      return familyMember;
   }

    public void setFamilyMember(FamilyMember familyMember) {
       this.familyMember = familyMember;
    }

    public boolean isEmailVerified() {
       return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
       this.emailVerified = emailVerified;
    }
 }
