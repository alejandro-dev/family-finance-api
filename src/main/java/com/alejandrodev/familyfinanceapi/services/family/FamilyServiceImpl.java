package com.alejandrodev.familyfinanceapi.services.family;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.families.FamilyCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.families.FamilyResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Family;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.FamilyRepository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Service
public class FamilyServiceImpl implements IFamilyService {

   private final FamilyRepository repository;
   private final SecurityUtil securityUtil;
   
   /**
    * Constructor for FamilyServiceImpl.
    *
    * @param repository Repository for Family entities.
    */
   public FamilyServiceImpl(FamilyRepository repository, SecurityUtil securityUtil) {
      this.repository = repository;
      this.securityUtil = securityUtil;
   }

   /**
    * Retrieves all families from the database and converts them to DTOs.
    * Accessible to users with roles ADMIN.
    * 
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * 
    * @return an iterable of {@link FamilyResponseDTO} representing all families.
    */
   @PreAuthorize("hasAnyRole('ADMIN')")
   @Transactional(readOnly = true)
   @Override
   public Iterable<FamilyResponseDTO> findAll(int page, int size) {
      // Creamos el objeto Pageable con orden descendente por fecha de creación
      Pageable pageable = PageRequest.of(page, size, Sort.by("name").descending());

      Iterable<Family> families = this.repository.findAll(pageable);
      return StreamSupport.stream(families.spliterator(), false)
               .map(this::convertFamilytoFamilyResponseDTO)
               .toList();
   }

   /**
    * Finds a family by its ID and converts it to a DTO.
    * Accessible to users with roles ADMIN.
    *
    * @param id UUID of the family to find.
    * @return the found {@link FamilyResponseDTO}.
    */
   @PreAuthorize("hasAnyRole('ADMIN')")
   @Transactional(readOnly = true)
   @Override
   public FamilyResponseDTO findById(UUID id) {
      // Buscamos la familia por su Id y lo convertimos a un DTO
      Family family = this.repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Family not found"));
      return this.convertFamilytoFamilyResponseDTO(family);
   }

   /**
    * Saves a new family to the database.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param family the family entity to save.
    * @return the created {@link FamilyResponseDTO}.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Transactional
   @Override
   public FamilyResponseDTO save(FamilyCreateRequestDTO family) {
      return this.saveFamilyInternal(family);
   }

   /**
    * Saves a new family to the database during public registration.
    *
    * @param family the family entity to save.
    * @return the created {@link FamilyResponseDTO}.
    */
   @Transactional
   @Override
   public FamilyResponseDTO saveForRegistration(FamilyCreateRequestDTO family) {
      return this.saveFamilyInternal(family);
   }

   /**
    * Saves a new family to the database during public registration.
    *
    * @param family the family entity to save.
    * @return the created {@link FamilyResponseDTO}. 
    */
   private FamilyResponseDTO saveFamilyInternal(FamilyCreateRequestDTO family) {
      // Creamos el objeto Family a partir del DTO y añadimos los campos necesarios
      Family familyEntity = new Family();
      familyEntity.setName(family.name());
      // familyEntity.setMonthlyIncome(family.monthlyIncome());

      // Guardamos en la base de datos
      Family familyBD = this.repository.save(familyEntity);

      // Convertimos el objeto Family a un DTO y lo devolvemos
      return this.convertFamilytoFamilyResponseDTO(familyBD);
   }

   /**
    * Updates an existing family by its ID.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param family the family entity containing updated data.
    * @param id UUID of the family to update.
    * @return the updated {@link FamilyResponseDTO}.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Transactional
   @Override
   public FamilyResponseDTO update(FamilyCreateRequestDTO family, UUID id) {
      // Buscamos la familia por su Id
      Family familyBd = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Family not found"));

      // Si el usuario no es admin y no pertenece a la familia del usuario autenticado, lanzamos una excepción
      if(!this.securityUtil.isAdmin() && !this.securityUtil.getCurrentFamilyId().equals(familyBd.getId())) {
         throw new ResourceNotFoundException("Family not found");
      }

      // Actualizamos los campos necesarios
      familyBd.setName(family.name());
      // familyBd.setMonthlyIncome(family.monthlyIncome());

      // Guardamos en la base de datos
      return this.convertFamilytoFamilyResponseDTO(this.repository.save(familyBd));
   }

   /**
    * Deletes a family by its ID if it exists.
    * Accessible to users with roles ADMIN.
    *
    * @param id UUID of the family to delete.
    */
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   @Override
   public void delete(UUID id) {
      // Buscamos la familia por su Id
      Optional<Family> optionalFamily = repository.findById(id);

      // Si la familia existe, la eliminamos
      optionalFamily.ifPresent(c -> repository.deleteById(c.getId()));
   }

   /**
    * Converts a {@link Family} entity to {@link FamilyResponseDTO}.
    *
    * @param family the user entity to convert.
    * @return the converted {@link FamilyResponseDTO}.
    */
   private FamilyResponseDTO convertFamilytoFamilyResponseDTO(Family family) {
      return new FamilyResponseDTO(
            family.getId(),
            family.getName()
            // family.getMonthlyIncome()
      );
   }
}
