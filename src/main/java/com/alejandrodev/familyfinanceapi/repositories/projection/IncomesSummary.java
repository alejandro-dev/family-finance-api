package com.alejandrodev.familyfinanceapi.repositories.projection;

import java.math.BigDecimal;

public interface IncomesSummary {
   BigDecimal getTotalAmount();

   String getCategoryName();
}
