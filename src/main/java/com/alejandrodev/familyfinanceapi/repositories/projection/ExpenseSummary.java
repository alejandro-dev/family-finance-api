package com.alejandrodev.familyfinanceapi.repositories.projection;

import java.math.BigDecimal;

public interface ExpenseSummary {
   BigDecimal getTotalAmount();

   String getCategoryName();
}
