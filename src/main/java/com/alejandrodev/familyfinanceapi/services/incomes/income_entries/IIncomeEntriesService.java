package com.alejandrodev.familyfinanceapi.services.incomes.income_entries;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.TotalIncomesResponseDTO;

public interface IIncomeEntriesService {
   Page<IncomeEntryResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId, Boolean isActive, Boolean familyMemberIsEnabled);
  
   IncomeEntryResponseDTO findById(UUID id);

   IncomeEntryResponseDTO save(IncomeEntryCreateRequestDTO incomeEntryDto);
   
   IncomeEntryResponseDTO update(IncomeEntryCreateRequestDTO incomeEntryDto, UUID id);
   
   void delete(UUID id);

   TotalIncomesResponseDTO getTotalIncomes(UUID familyId, UUID familyMemberId, UUID categoryId, LocalDate startDate, LocalDate endDate);
}
