package com.alejandrodev.familyfinanceapi.services.incomes.income_rules;

import java.util.UUID;

import org.springframework.data.domain.Page;

import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleUpdateRequestDTO;

public interface IIncomeRulesService {

   Page<IncomeRuleResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId, Boolean isActive, Boolean familyMemberIsEnabled);

  
   IncomeRuleResponseDTO findById(UUID id);

   
   IncomeRuleResponseDTO save(IncomeRuleCreateRequestDTO incomeRuleDto);

   
   IncomeRuleResponseDTO update(IncomeRuleUpdateRequestDTO incomeRuleDto, UUID id);

   
   void delete(UUID id);
}
