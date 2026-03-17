package com.alejandrodev.familyfinanceapi.services.incomes.income_rules;

import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.IncomeRule;

@Component
public class IncomeRuleMapper {
    /**
    * Converts a {@link IncomeRule} entity to {@link IncomeRuleResponseDTO}.
    *
    * @param incomeRule the incomeRule entity to convert.
    * @return the converted {@link IncomeRuleResponseDTO}.
    */
   public IncomeRuleResponseDTO toResponseDTO(IncomeRule incomeRule) {
      return new IncomeRuleResponseDTO(
            incomeRule.getId(),
            incomeRule.getDescription(),
            incomeRule.getAmount(),
            incomeRule.getCategory().getId(),
            incomeRule.getCategory().getName(),
            incomeRule.getFamilyMember().getId(),
            incomeRule.getFamilyMember().getName(), 
            incomeRule.getDate(),
            incomeRule.isActive());
   }
}
