package com.alejandrodev.familyfinanceapi.dto.income_entries;

import java.math.BigDecimal;
import java.util.List;

import com.alejandrodev.familyfinanceapi.dto.expenses.CategoryTotalDTO;

public record TotalIncomesResponseDTO(
   BigDecimal totalGlobal,
   List<CategoryTotalDTO> categories
) { }
