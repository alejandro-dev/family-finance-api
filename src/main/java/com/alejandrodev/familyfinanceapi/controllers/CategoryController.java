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

import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.services.category.ICategoryService;

import jakarta.validation.Valid;

/**
 * REST controller for managing {@link Category} entities.
 * Provides CRUD endpoints for categories.
 */
@RequestMapping("/api/categories")
@RestController
public class CategoryController {

   private final ICategoryService service;

   /**
    * Constructor for CategoryController.
    *
    * @param service the category service implementation
    */
   public CategoryController(ICategoryService service) {
      this.service = service;
   }

   /**
    * Retrieves all categories from the system.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param search the search term for filtering categories by name
    *
    * @return a {@link ResponseEntity} containing a list of all categories
    */
   @GetMapping()
   public ResponseEntity<?> getCategories(
      @RequestParam(defaultValue = "0") int page, 
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String search
   ) {
      return ResponseEntity.ok(service.findAll(page, size, search));
   }

   /**
    * Retrieves a category by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the UUID of the category to retrieve
    * @return a {@link ResponseEntity} containing the category if found, or HTTP 404 if not found
    */
   @GetMapping("/{id}")
   public ResponseEntity<Category> findCategory(@PathVariable UUID id) {
      // Buscamos la categoría por su Id y devolvemos el objeto
      Category category = this.service.findById(id);
      return ResponseEntity.ok(category);
   }

   /**
    * Creates a new category.
    * Accessible only to users with the ADMIN role.
    *
    * @param category the {@link Category} object to create
    * @return a {@link ResponseEntity} containing the created category with HTTP 201 status
    */
   @PostMapping()
   public ResponseEntity<Category> createCategory(@Valid @RequestBody Category category){
      return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(category));
   }

   /**
    * Updates an existing category.
    * Accessible only to users with the ADMIN role.
    *
    * @param id the UUID of the category to update
    * @param category the updated {@link Category} data
    * @return a {@link ResponseEntity} containing the updated category or HTTP 404 if not found
    */
   @PutMapping("/{id}")
   public ResponseEntity<Category> updateCategory(@PathVariable UUID id, @Valid @RequestBody Category category) {
      // Actualizamos la categoría y devolvemos el objeto actualizado
      Category categoryUpdated = this.service.update(category, id);
      return ResponseEntity.ok(categoryUpdated);
   }

   /**
    * Deletes a category by its ID.
    * Accessible only to users with the ADMIN role.
    *
    * @param id the UUID of the category to delete
    * @return a {@link ResponseEntity} with HTTP 204 if deletion was successful
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
      this.service.delete(id);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
   }
}
