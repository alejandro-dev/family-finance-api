package com.alejandrodev.familyfinanceapi.dto.expenses;

import java.math.BigDecimal;
import java.util.List;

public record TotalExpensesResponseDTO(
   BigDecimal totalGlobal,
   List<CategoryTotalDTO> categories
) {}
