package com.alejandrodev.familyfinanceapi.scheduled;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.entities.IncomeRule;
import com.alejandrodev.familyfinanceapi.repositories.IncomeEntryRepository;
import com.alejandrodev.familyfinanceapi.repositories.IncomeRulesRespository;
import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IncomeSourceType;

@Component
public class AddIncomeRulesEntries {

   private final IncomeRulesRespository incomeRulesRespository;
   private final IncomeEntryRepository incomeEntryRepository;

   public AddIncomeRulesEntries(IncomeRulesRespository incomeRulesRespository, IncomeEntryRepository incomeEntryRepository) {
      this.incomeRulesRespository = incomeRulesRespository;
      this.incomeEntryRepository = incomeEntryRepository;
   }

   @Scheduled(cron = "0 10 0 * * *") // cada día a las 00:10
   public void addIncomeRulesEntries() {
      // Obtenemos la fecha actual
      LocalDate today = LocalDate.now();

      // Obtenemos el periodo de la fecha actual
      String period = YearMonth.from(today).toString(); // "yyyy-mm"

      // Obtenemos las instancias de ingresos recurrentes que pertenecen al periodo actual
      List<IncomeRule> templates = this.incomeRulesRespository.findByIsActiveTrueAndDateLessThanEqual(today);

      for (IncomeRule source : templates) {
         // Comprobamos si la instancia generada ya ha sido generada
         boolean alreadyGenerated = this.incomeEntryRepository.existsByIncomeRuleIdAndSourceTypeAndPeriodYearMonth(
               source.getId(),
               IncomeSourceType.RECURRING_GENERATED,
               period);

         // Si ya ha sido generada, no la generamos nuevamente
         if (alreadyGenerated) continue;

         // Creamos la instancia generada
         IncomeEntry generated = new IncomeEntry();
         generated.setDescription(source.getDescription());
         generated.setAmount(source.getAmount());
         generated.setCategory(source.getCategory());
         generated.setFamilyMember(source.getFamilyMember());
         generated.setIncomeRule(source);
         generated.setSourceType(IncomeSourceType.RECURRING_GENERATED);
         generated.setDate(today.withDayOfMonth(Math.min(source.getDate().getDayOfMonth(), today.lengthOfMonth())));
         generated.setPeriodYearMonth(period);

         // Guardamos la instancia generada
         this.incomeEntryRepository.save(generated);
      }
   }
}
