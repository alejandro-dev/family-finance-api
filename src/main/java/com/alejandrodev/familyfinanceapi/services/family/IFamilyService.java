package com.alejandrodev.familyfinanceapi.services.family;

import java.util.UUID;

import com.alejandrodev.familyfinanceapi.dto.families.FamilyCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.families.FamilyResponseDTO;

public interface IFamilyService {
   /** 
   * Retrieves all families 
   * @param page the page number for pagination (default is 0)
   * @param size the number of records per page (default is 10)
   */
   Iterable<FamilyResponseDTO> findAll(int page, int size);

   /**
    * Finds a family by ID.
    * @param id the family identifier
    * @return an Optional containing the family if found
    */
   FamilyResponseDTO findById(UUID id);

   /**
    * Saves a new family.
    *
    * @param family the family object to be saved
    * @return the saved family
   */
   FamilyResponseDTO save(FamilyCreateRequestDTO family);

   /**
    * Saves a new family during public registration flow.
    *
    * @param family the family object to be saved
    * @return the saved family
    */
   FamilyResponseDTO saveForRegistration(FamilyCreateRequestDTO family);

   /**
    * Updates an existing family.
    *
    * @param family new data to update
    * @param id identifier of the family to update
    * @return an Optional containing the updated family if found
    */
   FamilyResponseDTO update(FamilyCreateRequestDTO family, UUID id);

   /**
    * Deletes (disables) a family by ID.
    *
    * @param id the family identifier
    */
   void delete(UUID id);
}
