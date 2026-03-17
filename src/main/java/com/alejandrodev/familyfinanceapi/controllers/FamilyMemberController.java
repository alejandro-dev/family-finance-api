package com.alejandrodev.familyfinanceapi.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberUpdateDTO;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyMemberService;

import jakarta.validation.Valid;

/**
 * REST controller that exposes CRUD operations for {@link FamilyMember} entities.
 * Provides endpoints to create, read, update, and delete families members.
 */
@RestController
@RequestMapping("/api/family-members")
public class FamilyMemberController {

   private final IFamilyMemberService service;

   /**
    * Constructor for FamilyMemberController.
    *
    * @param service the service implementation for family members operations
    */
   public FamilyMemberController(IFamilyMemberService service) {
      this.service = service;
   }

   /**
    * Retrieves all families members from the system.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    * 
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param familyId optional filter to retrieve family members belonging to a specific family
    * @param enabled optional filter to retrieve only enabled or disabled family members
    *
    * @return a {@link ResponseEntity} containing a list of all registered families
    */
   @GetMapping()
   public ResponseEntity<Iterable<FamilyMemberResponseDTO>> getFamiliesMembers(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) UUID familyId,
      @RequestParam(required = false) Boolean enabled
   ) {
      return ResponseEntity.ok(service.findAll(page, size, familyId, enabled));
   }

   /**
    * Retrieves a family member by its ID.
    * Accessible to users with roles ADMIN or OWNER_USER .
    *
    * @param id the UUID of the family to retrieve
    * @return a {@link ResponseEntity} containing the family if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<FamilyMemberResponseDTO> findFamilyMember(@PathVariable UUID id) {
      return ResponseEntity.ok(service.findById(id));
   }

   /**
    * Creates a new family member in the system.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param familyMember the family member object to be created
    * @return a {@link ResponseEntity} with HTTP 200 OK containing the created family member
    * 
    */
   @PostMapping()
   public ResponseEntity<FamilyMemberResponseDTO> createFamilyMember(@Valid @RequestBody FamilyMemberCreateDTO familyMember) {
      return ResponseEntity.ok(this.service.save(familyMember));
   }

   /**
    * Updates an existing family member in the system.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param familyMember
    * @param id
    * @return a {@link ResponseEntity} with HTTP 200 OK if the update was successfuls
    */
   @PutMapping("/{id}")
   public ResponseEntity<FamilyMemberResponseDTO> updateFamilyMember(@Valid @RequestBody FamilyMemberUpdateDTO familyMember, @PathVariable UUID id) {
      return ResponseEntity.ok(this.service.update(familyMember, id));
   }

   /**
    * Deletes a family member from the system.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param id the UUID of the family member to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteFamilyMember(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }
}
