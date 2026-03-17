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

import com.alejandrodev.familyfinanceapi.dto.families.FamilyCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.families.FamilyResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Family;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyService;

import jakarta.validation.Valid;

/**
 * REST controller that exposes CRUD operations for {@link Family} entities.
 * Provides endpoints to create, read, update, and delete families.
 */
@RestController
@RequestMapping("/api/families")
public class FamilyController {

   private final IFamilyService service;

   /**
    * Constructor for FamilyController.
    *
    * @param service the service implementation for family operations
    */
   public FamilyController(IFamilyService service) {
      this.service = service;
   }

   /**
    * Retrieves all families from the system.
    * Accessible to users with roles ADMIN.
    * 
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    *
    * @return a {@link ResponseEntity} containing a list of all registered families
    */
   @GetMapping()
   public ResponseEntity<Iterable<FamilyResponseDTO>> getFamilies(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size
   ) {
      return ResponseEntity.ok(service.findAll(page, size));
   }

   /**
    * Retrieves a family by its ID.
    * Accessible to users with roles ADMIN.
    *
    * @param id the UUID of the family to retrieve
    * @return a {@link ResponseEntity} containing the family if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<FamilyResponseDTO> findFamily(@PathVariable UUID id) {
      return ResponseEntity.ok(service.findById(id));
   }

   /**
    * Creates a new family.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param family the family object to be created
    * @return a {@link ResponseEntity} with HTTP 200 OK containing the created family
    */
   @PostMapping()
   public ResponseEntity<FamilyResponseDTO> createFamily(@Valid @RequestBody FamilyCreateRequestDTO family) {
      return ResponseEntity.ok(this.service.save(family));
   }

   /**
    * Updates a family by its ID.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param id the UUID of the family to update
    * @param family the family object containing updated data
    * @return a {@link ResponseEntity} with HTTP 200 OK if the update was successful
    */
   @PutMapping("/{id}")
   public ResponseEntity<FamilyResponseDTO> updateFamily(@PathVariable UUID id, @Valid @RequestBody FamilyCreateRequestDTO family) {
      return ResponseEntity.ok(this.service.update(family, id));
   }

   /**
    * Deletes a family by its ID.
    * Accessible to users with roles ADMIN.
    * 
    * @param id the UUID of the family to delete
    * @return a {@link ResponseEntity} with HTTP 204 No Content if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteFamily(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }
}
