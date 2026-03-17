package com.alejandrodev.familyfinanceapi.services.expense;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.expenses.CategoryTotalDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.ExpenseResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.expenses.TotalExpensesResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.entities.Expense;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.CategoryRepository;
import com.alejandrodev.familyfinanceapi.repositories.ExpenseRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.projection.ExpenseSummary;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.specification.ExpenseSpecifications;

@Service
public class ExpenseServiceImpl implements IExpenseService {

   private final ExpenseRepository expenseRepository;
   private final CategoryRepository categoryRepository;
   private final FamilyMemberRepository familyMemberRepository;
   private final SecurityUtil securityUtil;
   private final ExpenseMapper expenseMapper;
   private final ExpenseAccessPolicy expenseAccessPolicy;

   /**
    * Constructor for ExpenseServiceImpl.
    *
    * @param expenseRepository Repository for Expense entities.
    * @param categoryRepository Repository for Category entities.
    * @param familyMemberRepository Repository for FamilyMember entities.
    * @param securityUtil Security utility for user roles and permissions.
    * @param expenseMapper Mapper for converting expense entities to DTOs.
    * @param expenseAccessPolicy Access policy for expense operations.
    */
   public ExpenseServiceImpl(ExpenseRepository expenseRepository, CategoryRepository categoryRepository, FamilyMemberRepository familyMemberRepository, SecurityUtil securityUtil, ExpenseMapper expenseMapper, ExpenseAccessPolicy expenseAccessPolicy) {
      this.expenseRepository = expenseRepository;
      this.categoryRepository = categoryRepository;
      this.familyMemberRepository = familyMemberRepository;
      this.securityUtil = securityUtil;
      this.expenseMapper = expenseMapper;
      this.expenseAccessPolicy = expenseAccessPolicy;
   }

   /**
    * Retrieves paginated and filtered expenses based on optional criteria such as category,
    * user, and date range.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * This method supports dynamic query building using {@link Specification} to
    * allow flexible filtering and pagination.
    *
    * @param page      the page number to retrieve (0-based index)
    * @param size      the number of records per page
    * @param categoryId  optional category identifier to filter expenses by
    * @param familyMemberId  optional family member identifier to filter expenses by
    * @param familyId  optional family identifier to filter expenses by
    * @param startDate optional start date for filtering (inclusive)
    * @param endDate   optional end date for filtering (inclusive)
    * @param isEnabled optional flag to filter expenses by enabled status
    * @return a paginated {@link Page} of {@link ExpenseResponseDTO} matching the specified filters
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   @Override
   public Page<ExpenseResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId, LocalDate startDate, LocalDate endDate, Boolean isEnabled) {
      // Creamos el objeto Pageable con orden descendente por fecha
      Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

      // Iniciamos la especificación vacía (sin filtros)
      Specification<Expense> spec = Specification.allOf();

      // Filtro por categoría
      if (categoryId != null) spec = spec.and(ExpenseSpecifications.hasCategory(categoryId));

      // Filtro por rango de fechas
      if (startDate != null && endDate != null) spec = spec.and(ExpenseSpecifications.isBetweenDates(startDate, endDate));
      // Filtro solo de una fecha de inicio específica
      else if (startDate != null) spec = spec.and(ExpenseSpecifications.isAfterDate(startDate));
      // Filtro solo de una fecha de fin específica
      else if (endDate != null) spec = spec.and(ExpenseSpecifications.isBeforeDate(endDate));

      // Si el usuario no es admin
      if (!this.securityUtil.isAdmin()) {
         // Consulmaos el id del familiar del usuario autenticado
         UUID authFamilyMemberId = this.securityUtil.getCurrentFamilyMemberId();

         // Si el usuario no es propietario de la familia, filtramos por el familiar del usuario autenticado
         if (!this.securityUtil.isOwnerUser()) familyMemberId = authFamilyMemberId; 
         // Si el usuario es propietario de la familia, filtramos por la familia del usuario autenticado
         else familyId = this.securityUtil.getCurrentFamilyId();
      }

      if (familyId != null) {
         // Filtramos por la familia
         spec = spec.and(ExpenseSpecifications.hasFamilyId(familyId));

         // Filtramos si el usuario habilitado o deshabilitado
         if (isEnabled != null) spec = spec.and(ExpenseSpecifications.hasEnabled(familyMemberId));
      }

      // Filtramos si el usuario pertenece a alguien de la familia
      if (familyMemberId != null) spec = spec.and(ExpenseSpecifications.hasFamilyMemberId(familyMemberId));

      return this.expenseRepository.findAll(spec, pageable).map(this.expenseMapper::toResponseDTO);
   }


   /**
    * Finds a expense by its ID and converts it to a DTO.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the expense to find.
    * @return the found {@link ExpenseResponseDTO}.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   @Override
   public ExpenseResponseDTO findById(UUID id) {
      // Buscamos el gasto por Id
      Expense expense = this.expenseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

      // Comprobamos si el usuario es admin o el propietario del gasto y si no lo es lanzamos una excepción
      this.expenseAccessPolicy.validateExpenseReadWriteAccess(expense);

      // Convertimos el gasto en el DTO y lo devolvemos
      return this.expenseMapper.toResponseDTO(expense);
   }

   /**
    * Creates a new expense based on the provided DTO and saves it in the database.
    * Accessible to users with roles ADMIN or USER.
    *
    * @param dto {@link ExpenseCreateDTO} containing the details for the new expense.
    * @return the saved {@link ExpenseResponseDTO}.
    * @throws ResourceNotFoundException if the category or user does not exist.
    */   
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional
   @Override
   public ExpenseResponseDTO save(ExpenseCreateRequestDTO dto) {
      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(dto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Buscamos el family member del usuario al que se le quiere asociar el gasto y si no existe lanzamos una excepción
      FamilyMember familyMember = this.findFamilyMember(dto.familyMemberId());

      // Creamos un nuevo gasto
      Expense expense = new Expense();
      expense.setDescription(dto.description());
      expense.setAmount(dto.amount());
      expense.setCategory(category);
      expense.setFamilyMember(familyMember);
      expense.setDate(dto.date());
      expense.setRecurring(dto.isRecurring());

      // Guardamos el gasto en la base de datos
      Expense expenseSaved = this.expenseRepository.save(expense);

      // Delvolvemos el gasto guardado como DTO
      return this.expenseMapper.toResponseDTO(expenseSaved);
   }

   /**
    * Updates an existing expense by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param expense Expense object containing updated data.
    * @param id UUID of the expense to update.
    * @return an {@link Optional} containing the updated {@link ExpenseResponseDTO}.
    * @throws ResourceNotFoundException if the expense does not exist.    
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional
   @Override
   public ExpenseResponseDTO update(ExpenseCreateRequestDTO dto, UUID id) {
      // Buscamos el gasto por Id
      Expense expenseBd = this.expenseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del gasto y si no lo es lanzamos una excepción
      this.expenseAccessPolicy.validateExpenseReadWriteAccess(expenseBd);

      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(dto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Actualizamos los datos del gasto
      expenseBd.setDescription(dto.description());
      expenseBd.setAmount(dto.amount());
      expenseBd.setCategory(category);
      expenseBd.setDate(dto.date());
      expenseBd.setRecurring(dto.isRecurring());

      // Comprobamos si el family member del gasto ha cambiado, si es así, buscamos el nuevo family member y lo actualizamos en el gasto con las comprobaciones pertinentes
      FamilyMember familyMember = this.findFamilyMember(dto.familyMemberId());
      expenseBd.setFamilyMember(familyMember);

      // Guardamos en la base de datos
      Expense updated = this.expenseRepository.save(expenseBd);

      // Convertimos el gasto en el DTO y lo devolvemos
      return this.expenseMapper.toResponseDTO(updated);
   }

   /**
    * Deletes an expense by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the expense to delete.
    * @throws ResourceNotFoundException if the expense does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional
   @Override
   public void delete(UUID id) {
      // Buscamos el gasto por Id, si no existe lanzamos una excepción
      Expense expense = this.expenseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del gasto y si no lo es lanzamos una excepción
      this.expenseAccessPolicy.validateExpenseReadWriteAccess(expense);

      // Eliminamos el gasto
      this.expenseRepository.delete(expense);
   }

   /**
    * Retrieves the total expenses for a family.
    *
    * @param familyId the family identifier
    * @param familyMemberId the family member identifier
    * @param categoryId the category identifier
    * @param startDate the start date for filtering (inclusive)
    * @param endDate the end date for filtering (inclusive)
    * @return an Optional containing the total expenses for the family
    * @throws BadRequestException if familyId is null for admin users
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Override
   public TotalExpensesResponseDTO getTotalExpenses(UUID familyId, UUID familyMemberId, UUID categoryId, LocalDate startDate, LocalDate endDate) {
      // Comprobamos si el usuario no es admin
      if (!this.securityUtil.isAdmin()) familyId = this.securityUtil.getCurrentFamilyId();
      // Si el usuario es admin, comprobamos que la familia no sea nula
      else if (familyId == null) throw new BadRequestException("familyId cannot be null for admin users");

      // Obtenemos el total de gastos para el familyId
      List<ExpenseSummary> totals = this.expenseRepository.sumTotalAmount(familyId, familyMemberId, categoryId,
            startDate, endDate);

      // Calculamos el total global
      BigDecimal totalGlobal = totals.stream().map(ExpenseSummary::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

      // Calculamos los totales por categoría
      List<CategoryTotalDTO> categories = totals.stream().map(s -> new CategoryTotalDTO(
            s.getTotalAmount().setScale(2, RoundingMode.HALF_UP),
            s.getCategoryName())).toList();

      // Retornamos el total global y los totales por categoría
      return new TotalExpensesResponseDTO(totalGlobal.setScale(2, RoundingMode.HALF_UP), categories);
   }

   /**
    * Searches for a family member by its ID and converts it to a DTO.
    *
    * @param familyMemberId the family member identifier
    * @return the found {@link FamilyMemberResponseDTO}.
    * @throws ResourceNotFoundException if the family member does not exist.
    */
   private FamilyMember findFamilyMember(UUID familyMemberId) {
      // Buscamos el family member por su Id y lo convertimos a un DTO
      FamilyMember familyMember = this.familyMemberRepository.findById(familyMemberId)
            .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));
      this.expenseAccessPolicy.validateFamilyMemberAssignment(familyMember);
      return familyMember;
   }
}
