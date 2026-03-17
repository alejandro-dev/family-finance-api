package com.alejandrodev.familyfinanceapi.services.family;

import java.util.UUID;

import org.springframework.data.domain.Page;

import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberUpdateDTO;

public interface IFamilyMemberService {
   /** 
   * Retrieves all family members. 
   * @param page the page number for pagination (default is 0)
   * @param size the number of records per page (default is 10)
   */
   Page<FamilyMemberResponseDTO> findAll(int page, int size, UUID familyMember, Boolean enabled);

   /**
    * Finds a family member by ID.
    *
    * @param id the family member identifier
    * @return an Optional containing the family if found
    */
   FamilyMemberResponseDTO findById(UUID id);

   /**
    * Saves a new family member.
    *
    * @param familyMember member the family member object to be saved
    * @return the saved family member
   */
   FamilyMemberResponseDTO save(FamilyMemberCreateDTO familyMember);

   /**
    * Saves a new family member during public registration flow.
    *
    * @param familyMember the family member object to be saved
    * @return the saved family member
    */
   FamilyMemberResponseDTO saveForRegistration(FamilyMemberCreateDTO familyMember);

   /**
    * Updates an existing family member.
    *
    * @param familyMember member new data to update
    * @param id identifier of the family member to update
    * @return an Optional containing the updated family member if found
    */
   FamilyMemberResponseDTO update(FamilyMemberUpdateDTO familyMember, UUID id);

   /**
    * Deletes (disables) a family member by ID.
    *
    * @param id the family member identifier
    */
   void delete(UUID id);
}
