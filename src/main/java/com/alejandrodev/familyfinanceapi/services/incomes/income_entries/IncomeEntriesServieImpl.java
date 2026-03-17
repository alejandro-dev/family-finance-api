package com.alejandrodev.familyfinanceapi.services.incomes.income_entries;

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
import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.IncomeEntryResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_entries.TotalIncomesResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.IncomeEntry;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.CategoryRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.IncomeEntryRepository;
import com.alejandrodev.familyfinanceapi.repositories.projection.IncomesSummary;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.specification.IncomeEntriesSpecifications;

@Service
public class IncomeEntriesServieImpl implements IIncomeEntriesService {

   private final IncomeEntryRepository incomeEntryRepository;
   private final CategoryRepository categoryRepository;
   private final FamilyMemberRepository familyMemberRepository;
   private final IncomeEntryMapper incomeEntryMapper;
   private final SecurityUtil securityUtil;
   private final IncomeEntryAccessPolicy incomeEntryAccessPolicy;

   /**
    * Constructor for IncomeEntriesServieImpl.
    *
    * @param incomeEntryRepository Repository for IncomeEntry entities.
    * @param incomeEntryMapper Mapper for converting incomeEntry entities to DTOs.
    * @param securityUtil Security utility for user roles and permissions.
    * @param incomeEntryAccessPolicy Access policy for incomeEntry operations.    
    */
   public IncomeEntriesServieImpl(IncomeEntryRepository incomeEntryRepository, CategoryRepository categoryRepository, FamilyMemberRepository familyMemberRepository, IncomeEntryMapper incomeEntryMapper,
         SecurityUtil securityUtil, IncomeEntryAccessPolicy incomeEntryAccessPolicy) {
      this.incomeEntryRepository = incomeEntryRepository;
      this.categoryRepository = categoryRepository;
      this.familyMemberRepository = familyMemberRepository;
      this.incomeEntryMapper = incomeEntryMapper;
      this.securityUtil = securityUtil;
      this.incomeEntryAccessPolicy = incomeEntryAccessPolicy;
   }

   /**
    * Retrieves paginated and filtered income entries based on optional criteria such as category,
    * user, and date range.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * This method supports dynamic query building using {@link Specification} to
    * allow flexible filtering and pagination.
    *
    * @param page      the page number to retrieve (0-based index)
    * @param size      the number of records per page
    * @param categoryId  optional category identifier to filter income entries by
    * @param familyMemberId  optional family member identifier to filter income entries by
    * @param familyId  optional family identifier to filter income entries by
    * @param isActive optional flag to filter income entries by enabled status
    * @param familyMemberIsEnabled optional flag to filter income entries by enabled status
    * @return a paginated {@link Page} of {@link IncomeEntryResponseDTO} matching the specified filters
    */
   @Override
   @Transactional(readOnly = true)
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public Page<IncomeEntryResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId,
         Boolean isActive, Boolean familyMemberIsEnabled) {
      // Creamos el objeto Pageable con orden descendente por fecha
      Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

      // Iniciamos la especificación vacía (sin filtros)
      Specification<IncomeEntry> spec = Specification.allOf();

      // Filtro por categoría
      if (categoryId != null) spec = spec.and(IncomeEntriesSpecifications.hasCategory(categoryId));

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
         spec = spec.and(IncomeEntriesSpecifications.hasFamilyId(familyId));

         // Filtramos si el usuario habilitado o deshabilitado
         if (familyMemberIsEnabled != null) spec = spec.and(IncomeEntriesSpecifications.hasEnabled(familyMemberId));
      }

      // Filtramos si el usuario pertenece a alguien de la familia
      if (familyMemberId != null) spec = spec.and(IncomeEntriesSpecifications.hasFamilyMemberId(familyMemberId));

      return this.incomeEntryRepository.findAll(spec, pageable).map(this.incomeEntryMapper::toResponseDTO);
   }

   /**
    * Finds a income entry by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the income entry to find.
    * @return the found {@link IncomeEntryResponseDTO}.
    */
   @Override
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   public IncomeEntryResponseDTO findById(UUID id) {
      // Buscamos el ingreso por Id
      IncomeEntry incomeEntry = this.incomeEntryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income entry not found"));

      // Comprobamos si el usuario es admin o el propietario del ingreso y si no lo es lanzamos una excepción
      this.incomeEntryAccessPolicy.validateIncomeEntryReadWriteAccess(incomeEntry);

      // Convertimos el ingreso en el DTO y lo devolvemos
      return this.incomeEntryMapper.toResponseDTO(incomeEntry);
   }

   /**
    * Method to save an income entry.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param incomeEntryDto the income entry data to save.
    * @return the saved income entry.
    * @throws ResourceNotFoundException if the category, family member or income rule does not exist.
    */
   @Override
   @Transactional
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public IncomeEntryResponseDTO save(IncomeEntryCreateRequestDTO incomeEntryDto) {
      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(incomeEntryDto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Buscamos el family member del usuario al que se le quiere asociar el ingreso y si no existe lanzamos una excepción
      FamilyMember familyMember = this.familyMemberRepository.findById(incomeEntryDto.familyMemberId())
            .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));

      // Creamos una nuevo ingresos
      IncomeEntry incomeEntry = new IncomeEntry();

      // Añadimos los demas datos
      incomeEntry.setDescription(incomeEntryDto.description());
      incomeEntry.setAmount(incomeEntryDto.amount());
      incomeEntry.setCategory(category);
      incomeEntry.setFamilyMember(familyMember);
      incomeEntry.setSourceType(IncomeSourceType.MANUAL);
      incomeEntry.setDate(incomeEntryDto.date());

      // Guardamos el ingreso en la base de datos
      IncomeEntry incomeEntrySaved = this.incomeEntryRepository.save(incomeEntry);

      // Delvolvemos el ingreso guardado como DTO
      return this.incomeEntryMapper.toResponseDTO(incomeEntrySaved);
   }

   /**
    * Method to update an income entry.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param incomeEntryDto the income entry data to update.
    * @param id the income entry identifier.
    * @return the updated income entry.
    * @throws ResourceNotFoundException if the income entry does not exist.
    */
   @Override
   @Transactional
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public IncomeEntryResponseDTO update(IncomeEntryCreateRequestDTO incomeEntryDto, UUID id) {
      // Buscamos el ingreso por Id
      IncomeEntry incomeEntryBd = this.incomeEntryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income entry not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del ingreso y si no lo es lanzamos una excepción
      this.incomeEntryAccessPolicy.validateIncomeEntryReadWriteAccess(incomeEntryBd);

      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(incomeEntryDto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Comprobamos si el family member del ingreso ha cambiado, si es así, buscamos el nuevo family member y lo actualizamos en el ingreso con las comprobaciones pertinentes
      FamilyMember familyMember = this.familyMemberRepository.findById(incomeEntryDto.familyMemberId()).orElseThrow(() -> new ResourceNotFoundException("Family not found"));
      
      // Si se ha indicado una regla de ingresos, buscamos la regla de ingresos
      if(incomeEntryBd.getIncomeRule() != null){
         incomeEntryBd.setSourceType(IncomeSourceType.RECURRING_OVERRIDE);
      }

      // Actualizamos los datos del ingreso
      incomeEntryBd.setDescription(incomeEntryDto.description());
      incomeEntryBd.setAmount(incomeEntryDto.amount());
      incomeEntryBd.setCategory(category);
      incomeEntryBd.setFamilyMember(familyMember);
      incomeEntryBd.setDate(incomeEntryDto.date());

      // Guardamos en la base de datos
      IncomeEntry updated = this.incomeEntryRepository.save(incomeEntryBd);

      // Convertimos el ingreso en el DTO y lo devolvemos
      return this.incomeEntryMapper.toResponseDTO(updated);
   }

   /**
    * Method to delete an income entry.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id the income entry identifier.
    * @throws ResourceNotFoundException if the income entry does not exist.
    */
   @Override
   @Transactional
   public void delete(UUID id) {
      // Buscamos el ingreso por Id, si no existe lanzamos una excepción
      IncomeEntry incomeEntry = this.incomeEntryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income rule not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del ingreso y si no lo es lanzamos una excepción
      this.incomeEntryAccessPolicy.validateIncomeEntryReadWriteAccess(incomeEntry);

      // Eliminamos el ingreso
      this.incomeEntryRepository.delete(incomeEntry);
   }

   
   @Override
   @Transactional
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   public TotalIncomesResponseDTO getTotalIncomes(UUID familyId, UUID familyMemberId, UUID categoryId, LocalDate startDate, LocalDate endDate) {
      // Comprobamos si el usuario no es admin
      if (!this.securityUtil.isAdmin()) familyId = this.securityUtil.getCurrentFamilyId();
      // Si el usuario es admin, comprobamos que la familia no sea nula
      else if (familyId == null) throw new BadRequestException("familyId cannot be null for admin users");

      // Obtenemos el total de gastos para el familyId
      List<IncomesSummary> totals = this.incomeEntryRepository.sumTotalAmount(familyId, familyMemberId, categoryId, startDate, endDate);

      // Calculamos el total global
      BigDecimal totalGlobal = totals.stream().map(IncomesSummary::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

      // Calculamos los totales por categoría
      List<CategoryTotalDTO> categories = totals.stream().map(s -> new CategoryTotalDTO(
            s.getTotalAmount().setScale(2, RoundingMode.HALF_UP),
            s.getCategoryName())).toList();

      // Retornamos el total global y los totales por categoría
      return new TotalIncomesResponseDTO(totalGlobal.setScale(2, RoundingMode.HALF_UP), categories);
   }

}
