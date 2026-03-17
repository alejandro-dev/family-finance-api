package com.alejandrodev.familyfinanceapi.services.prediction;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;

@Component
public class PredictionAccessPolicy {

   private final SecurityUtil securityUtil;

   public PredictionAccessPolicy(SecurityUtil securityUtil) {
      this.securityUtil = securityUtil;
   }

   public void validateFamilyAccess(UUID familyId) {
      // Si el usuario es admin, no hace nada
      if (this.securityUtil.isAdmin()) return;

      // Si el usuario no es admin, comprobamos que la familia sea la misma que la del usuario autenticado
      UUID currentFamilyId = this.securityUtil.getCurrentFamilyId();

      if (currentFamilyId == null || !currentFamilyId.equals(familyId)) {
         throw new ResourceNotFoundException("Family not found");
      }
   }
}
