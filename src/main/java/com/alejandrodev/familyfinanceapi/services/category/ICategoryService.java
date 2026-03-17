package com.alejandrodev.familyfinanceapi.services.category;

import java.util.UUID;

import com.alejandrodev.familyfinanceapi.entities.Category;

public interface ICategoryService {
   /** 
   * Retrieves all categories 
   * 
   * @param page the page number for pagination (default is 0)
   * @param size the number of records per page (default is 10)
   * @param search the search term for filtering categories by name
   * @return an iterable of {@link Category} representing all categories.
   * 
   */
   Iterable<Category> findAll(int page, int size, String search);

   /**
    * Finds a category by ID.
    *
    * @param id the category identifier
    * @return an Optional containing the category if found
    */
   Category findById(UUID id);

   /**
    * Saves a new category.
    *
    * @param category the category object to be saved
    * @return the saved category
    */
   Category save(Category category);

   /**
    * Updates an existing category.
    *
    * @param category new data to update
    * @param id identifier of the category to update
    * @return an Optional containing the updated category if found
    */
   Category update(Category category, UUID id);

   /**
    * Deletes (disables) a category by ID.
    *
    * @param id the category identifier
    */
   void delete(UUID id);
}
