package com.alejandrodev.familyfinanceapi.dto.expenses;

import java.math.BigDecimal;

public record CategoryTotalDTO(
   BigDecimal total, 
   String categoryName
) {}
