package com.alejandrodev.familyfinanceapi.services.category;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.CategoryRepository;
import com.alejandrodev.familyfinanceapi.specification.CategoriesSpecifications;

/**
 * Service implementation for managing {@link Category} entities.
 * Provides CRUD operations for categories.
 */
@Service
public class CategoryServiceImpl implements ICategoryService {

   private final CategoryRepository repository;

   /**
    * Constructor for CategoryServiceImpl.
    *
    * @param repository Repository for Category entities.
    */
   public CategoryServiceImpl(CategoryRepository repository) {
      this.repository = repository;
   }

   /**
    * Retrieves all categories from the database.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @param search the search term for filtering categories by name
    *
    * @return an {@link Iterable} of all {@link Category} entities.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   @Override
   public Page<Category> findAll(int page, int size, String search) {
      // Creamos el objeto Pageable con orden descendente por fecha de creación
      Pageable pageable = PageRequest.of(page, size, Sort.by("name").descending());

      // Iniciamos la especificación vacía (sin filtros)
      Specification<Category> spec = Specification.allOf();

      // Si se proporciona un término de búsqueda, añadimos el filtro de búsqueda por texto
      if (search != null && !search.isBlank()) {
         spec = spec.and(CategoriesSpecifications.textSearch(search));
      }

      // Obtenemos todos los miembros de la familia según la especificación
      return repository.findAll(spec, pageable);
   }

   /**
    * Finds a category by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the category to find.
    * @return an {@link Optional} containing the {@link Category} if found.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   @Override
   public Category findById(UUID id) {
      return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
   }

   /**
    * Saves a new category in the database.
    * Accessible to users with roles ADMIN.
    *
    * @param category the category entity to save.
    * @return the saved {@link Category}.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public Category save(Category category) {
      return repository.save(category);
   }

   /**
    * Updates an existing category by its ID.
    * Accessible to users with roles ADMIN.
    *
    * @param category the category entity containing updated data.
    * @param id UUID of the category to update.
    * @return an {@link Optional} containing the updated {@link Category} if it exists.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public Category update(Category category, UUID id) {
      // Buscamos la categoría por su Id
      Category categoryBd = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Actualizamos los campos necesarios
      categoryBd.setName(category.getName());

      // Guardamos en la base de datos
      return repository.save(categoryBd);
   }

   /**
    * Deletes a category by its ID if it exists.
    * Accessible to users with roles ADMIN.
    *
    * @param id UUID of the category to delete.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public void delete(UUID id) {
      // Buscamos la categoría por su Id
      Optional<Category> optionalCategory = repository.findById(id);

      // Si la categoría existe, la eliminamos
      optionalCategory.ifPresent(c -> repository.deleteById(c.getId()));
   }
}