package com.alejandrodev.familyfinanceapi.services.incomes.income_entries;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Component
public class IncomeEntryAccessPolicy {
   private final SecurityUtil securityUtil;

   /**
    * Constructor for IncomeEntryAccessPolicy.
    *
    * @param securityUtil Security utility for user roles and permissions. 
    * 
    */
   public IncomeEntryAccessPolicy(SecurityUtil securityUtil) {
      this.securityUtil = securityUtil;
   }

   /**
    * Validates if the user has access to the income entry.
    * If the user is not an admin, it checks if the income entry belongs to the current user.
    * @param incomeEntry
    * @return void
    * @throws ResourceNotFoundException if the user does not have access.
    */
   public void validateIncomeEntryReadWriteAccess(IncomeEntry incomeEntry) {
      // Si es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Consultamos el id de la familia del usuario
      UUID currentFamilyId = this.securityUtil.getCurrentFamilyId();

      // Verificamos si el gasto pertenece a alguien de la misma familia y si no lo es lanzamos una excepción
      if (!incomeEntry.getFamilyMember().getFamily().getId().equals(currentFamilyId)) throw new ResourceNotFoundException("Income entry not found");
   }

   /**
    * Validates if the user has access to change the family member of another user.
    * If the user is not an admin, it checks if the user is the target user.
    * @param familyMember
    * @return void
    * @throws ResourceNotFoundException if the user does not have access.
    */
   public void validateFamilyMemberAssignment(FamilyMember familyMember) {
      // Si es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Si el usuario no es propietario de la familia ni el propietario lanzamos una excepción
      if (!familyMember.getId().equals(this.securityUtil.getCurrentFamilyMemberId()) && !familyMember.getFamily().getId().equals(this.securityUtil.getCurrentFamilyId())) throw new ResourceNotFoundException("Family member not found");
   }
}
