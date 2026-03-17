package com.alejandrodev.familyfinanceapi.services.incomes.income_entries;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;

@Component
public class IncomeEntryMapper {
    /**
    * Converts a {@link incomeEntry} entity to {@link IncomeEntryResponseDTO}.
    *
    * @param incomeEntry the incomeEntry entity to convert.
    * @return the converted {@link incomeEntryResponseDTO}.
    */
   public IncomeEntryResponseDTO toResponseDTO(IncomeEntry incomeEntry) {
      UUID incomeRuleId = incomeEntry.getIncomeRule() != null ? incomeEntry.getIncomeRule().getId() : null;

      return new IncomeEntryResponseDTO(
            incomeEntry.getId(),
            incomeEntry.getDescription(),
            incomeEntry.getAmount(),
            incomeEntry.getCategory().getId(),
            incomeEntry.getCategory().getName(),
            incomeEntry.getFamilyMember().getId(),
            incomeEntry.getFamilyMember().getName(), 
            incomeRuleId,
            incomeEntry.getDate(),
            incomeEntry.getSourceType(),
            incomeEntry.isActive());
   }
}
