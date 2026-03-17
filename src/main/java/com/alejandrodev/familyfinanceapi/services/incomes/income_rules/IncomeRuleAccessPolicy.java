package com.alejandrodev.familyfinanceapi.services.incomes.income_rules;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.IncomeRule;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Component
public class IncomeRuleAccessPolicy {
   private final SecurityUtil securityUtil;

   /**
    * Constructor for IncomeRuleAccessPolicy.
    *
    * @param securityUtil Security utility for user roles and permissions. 
    * 
    */
   public IncomeRuleAccessPolicy(SecurityUtil securityUtil) {
      this.securityUtil = securityUtil;
   }

   /**
    * Validates if the user has access to the income rule.
    * If the user is not an admin, it checks if the income rule belongs to the current user.
    * @param incomeRule
    * @return void
    * @throws ResourceNotFoundException if the user does not have access.
    */
   public void validateIncomeRuleReadWriteAccess(IncomeRule incomeRule) {
      // Si es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Consultamos el id de la familia del usuario
      UUID currentFamilyId = this.securityUtil.getCurrentFamilyId();

      // Verificamos si el gasto pertenece a alguien de la misma familia y si no lo es lanzamos una excepción
      if (!incomeRule.getFamilyMember().getFamily().getId().equals(currentFamilyId)) throw new ResourceNotFoundException("Income rule not found");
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
