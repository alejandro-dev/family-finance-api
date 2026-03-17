package com.alejandrodev.familyfinanceapi.config;

import java.time.LocalDate;
import java.time.YearMonth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.entities.Expense;
import com.alejandrodev.familyfinanceapi.entities.Family;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.entities.Role;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.CategoryRepository;
import com.alejandrodev.familyfinanceapi.repositories.ExpenseRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.IncomeEntryRepository;
import com.alejandrodev.familyfinanceapi.repositories.RoleRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.services.incomes.income_entries.IncomeSourceType;
import com.alejandrodev.familyfinanceapi.services.user.UserRegistrationService;

@Configuration
@Profile("demo")
public class DemoDataSeeder {

   private static final Logger logger = LoggerFactory.getLogger(DemoDataSeeder.class);

   private static final String DEMO_EMAIL = "demo@familyfinance.com";
   private static final String DEMO_USERNAME = "demo-owner";
   private static final String DEMO_PASSWORD = "Demo123!";
   private static final String DEMO_FAMILY_NAME = "Familia Demo";

   private final RoleRepository roleRepository;
   private final UserRepository userRepository;
   private final FamilyMemberRepository familyMemberRepository;
   private final CategoryRepository categoryRepository;
   private final ExpenseRepository expenseRepository;
   private final IncomeEntryRepository incomeEntryRepository;
   private final UserRegistrationService userRegistrationService;

   public DemoDataSeeder(
         RoleRepository roleRepository,
         UserRepository userRepository,
         FamilyMemberRepository familyMemberRepository,
         CategoryRepository categoryRepository,
         ExpenseRepository expenseRepository,
         IncomeEntryRepository incomeEntryRepository,
         UserRegistrationService userRegistrationService) {
      this.roleRepository = roleRepository;
      this.userRepository = userRepository;
      this.familyMemberRepository = familyMemberRepository;
      this.categoryRepository = categoryRepository;
      this.expenseRepository = expenseRepository;
      this.incomeEntryRepository = incomeEntryRepository;
      this.userRegistrationService = userRegistrationService;
   }

   @Bean
   CommandLineRunner seedDemoData() {
      return args -> seed();
   }

   @Transactional
   public void seed() {
      ensureRoles();

      if (this.userRepository.findByEmail(DEMO_EMAIL).isPresent()) {
         logger.info("Perfil demo ya inicializado. No se crearán datos duplicados.");
         return;
      }

      User ownerUser = createOwnerUser();
      FamilyMember ownerMember = this.familyMemberRepository.findByUserId(ownerUser.getId())
            .orElseThrow(() -> new IllegalStateException("No se encontró el miembro principal de la familia demo"));
      Family family = ownerMember.getFamily();

      FamilyMember secondMember = createFamilyMember("Lucia Demo", LocalDate.of(2012, 5, 18), family);

      Category payroll = ensureCategory("Nomina");
      Category freelance = ensureCategory("Freelance");
      Category rent = ensureCategory("Alquiler");
      Category groceries = ensureCategory("Supermercado");
      Category transport = ensureCategory("Transporte");
      Category leisure = ensureCategory("Ocio");

      seedIncomeHistory(ownerMember, payroll, freelance);
      seedExpenseHistory(ownerMember, secondMember, rent, groceries, transport, leisure);

      logger.info("Datos demo creados correctamente. Usuario: {} / Password: {}", DEMO_EMAIL, DEMO_PASSWORD);
   }

   private void ensureRoles() {
      ensureRole("ROLE_USER");
      ensureRole("ROLE_OWNER_USER");
      ensureRole("ROLE_ADMIN");
   }

   private void ensureRole(String roleName) {
      if (this.roleRepository.findByName(roleName).isPresent()) {
         return;
      }

      Role role = new Role();
      role.setName(roleName);
      this.roleRepository.save(role);
   }

   private User createOwnerUser() {
      this.userRegistrationService.register(
            new UserCreateRequestDTO(
                  DEMO_USERNAME,
                  DEMO_PASSWORD,
                  DEMO_EMAIL,
                  DEMO_FAMILY_NAME,
                  LocalDate.of(1990, 4, 12)));

      User ownerUser = this.userRepository.findByEmail(DEMO_EMAIL)
            .orElseThrow(() -> new IllegalStateException("No se pudo crear el usuario demo"));
      ownerUser.setEmailVerified(true);
      ownerUser.setEnabled(true);
      return this.userRepository.save(ownerUser);
   }

   private FamilyMember createFamilyMember(String name, LocalDate birthDate, Family family) {
      FamilyMember familyMember = new FamilyMember();
      familyMember.setName(name);
      familyMember.setBirthDate(birthDate);
      familyMember.setFamily(family);
      return this.familyMemberRepository.save(familyMember);
   }

   private Category ensureCategory(String categoryName) {
      return this.categoryRepository.findByName(categoryName).orElseGet(() -> {
         Category category = new Category();
         category.setName(categoryName);
         return this.categoryRepository.save(category);
      });
   }

   private void seedIncomeHistory(FamilyMember ownerMember, Category payroll, Category freelance) {
      for (int monthsAgo = 8; monthsAgo >= 1; monthsAgo--) {
         YearMonth yearMonth = YearMonth.now().minusMonths(monthsAgo);

         this.incomeEntryRepository.save(buildIncome(
               ownerMember,
               payroll,
               "Nomina mensual",
               2450 + (8 - monthsAgo) * 40,
               yearMonth.atDay(1)));

         if (monthsAgo % 2 == 0) {
            this.incomeEntryRepository.save(buildIncome(
                  ownerMember,
                  freelance,
                  "Proyecto freelance",
                  280 + (8 - monthsAgo) * 25,
                  yearMonth.atDay(18)));
         }
      }
   }

   private void seedExpenseHistory(
         FamilyMember ownerMember,
         FamilyMember secondMember,
         Category rent,
         Category groceries,
         Category transport,
         Category leisure) {
      for (int monthsAgo = 8; monthsAgo >= 1; monthsAgo--) {
         YearMonth yearMonth = YearMonth.now().minusMonths(monthsAgo);

         this.expenseRepository.save(buildExpense(
               ownerMember,
               rent,
               "Alquiler vivienda",
               920,
               yearMonth.atDay(5)));

         this.expenseRepository.save(buildExpense(
               ownerMember,
               groceries,
               "Compra mensual supermercado",
               310 + (8 - monthsAgo) * 8,
               yearMonth.atDay(9)));

         this.expenseRepository.save(buildExpense(
               ownerMember,
               transport,
               "Abono transporte",
               54,
               yearMonth.atDay(12)));

         this.expenseRepository.save(buildExpense(
               secondMember,
               leisure,
               "Actividades y ocio",
               85 + (8 - monthsAgo) * 6,
               yearMonth.atDay(21)));
      }
   }

   private IncomeEntry buildIncome(FamilyMember familyMember, Category category, String description, double amount, LocalDate date) {
      IncomeEntry incomeEntry = new IncomeEntry();
      incomeEntry.setFamilyMember(familyMember);
      incomeEntry.setCategory(category);
      incomeEntry.setDescription(description);
      incomeEntry.setAmount(amount);
      incomeEntry.setSourceType(IncomeSourceType.MANUAL);
      incomeEntry.setDate(date);
      incomeEntry.setPeriodYearMonth(YearMonth.from(date).toString());
      return incomeEntry;
   }

   private Expense buildExpense(FamilyMember familyMember, Category category, String description, double amount, LocalDate date) {
      Expense expense = new Expense();
      expense.setFamilyMember(familyMember);
      expense.setCategory(category);
      expense.setDescription(description);
      expense.setAmount(amount);
      expense.setDate(date);
      expense.setRecurring(false);
      expense.setPeriodYearMonth(YearMonth.from(date).toString());
      return expense;
   }
}
