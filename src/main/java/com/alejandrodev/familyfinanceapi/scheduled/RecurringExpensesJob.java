package com.alejandrodev.familyfinanceapi.scheduled;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.entities.Expense;
import com.alejandrodev.familyfinanceapi.repositories.ExpenseRepository;

@Component
public class RecurringExpensesJob {

   private final ExpenseRepository expenseRepository;

   public RecurringExpensesJob(ExpenseRepository expenseRepository) {
      this.expenseRepository = expenseRepository;
   }

   @Scheduled(cron = "0 5 0 * * *") // cada día a las 12 y 5 de la mañana
   public void generateRecurringExpenses() {
      // Obtenemos la fecha actual
      LocalDate today = LocalDate.now();

      // Obtenemos el periodo de la fecha actual
      String period = YearMonth.from(today).toString(); // "yyyy-mm"

      // Obtenemos las instancias de gastos recurrentes que no han sido generadas
      List<Expense> templates = this.expenseRepository.findByIsRecurringTrueAndRecurringSourceIdIsNullAndDateLessThanEqual(today);

      for (Expense source : templates) {
         // Comprobamos si la instancia generada ya ha sido generada
         boolean alreadyGenerated = this.expenseRepository.existsByRecurringSourceIdAndPeriodYearMonth(source.getId(), period);

         // Si ya ha sido generada, no la generamos nuevamente
         if (alreadyGenerated) continue;

         // Creamos la instancia generada
         Expense generated = new Expense();
         generated.setDescription(source.getDescription());
         generated.setAmount(source.getAmount());
         generated.setCategory(source.getCategory());
         generated.setFamilyMember(source.getFamilyMember());
         generated.setDate(today.withDayOfMonth(Math.min(source.getDate().getDayOfMonth(), today.lengthOfMonth())));
         generated.setRecurring(false); // la instancia generada no es plantilla
         generated.setRecurringSourceId(source.getId());
         generated.setPeriodYearMonth(period);

         // Guardamos la instancia generada
         this.expenseRepository.save(generated);
      }
   }
}