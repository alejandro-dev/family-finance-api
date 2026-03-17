package com.alejandrodev.familyfinanceapi.services.incomes.income_rules;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.income_rules.IncomeRuleUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.Category;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.IncomeRule;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.CategoryRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.IncomeRulesRespository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.specification.IncomeRulesSpecifications;

@Service
public class IncomeRulesServiceImpl implements IIncomeRulesService {

   private final IncomeRulesRespository incomeRulesRespository;
   private final CategoryRepository categoryRepository;
   private final FamilyMemberRepository familyMemberRepository;
   private final IncomeRuleMapper incomeRuleMapper;
   private final SecurityUtil securityUtil;
   private final IncomeRuleAccessPolicy incomeRuleAccessPolicy;

   /**
    * Constructor for IncomeRulesServiceImpl.
    *
    * @param incomeRulesRespository Repository for IncomeRule entities.
    * @param categoryRepository Repository for Category entities.
    * @param familyMemberRepository Repository for FamilyMember entities.
    * @param securityUtil Security utility for user roles and permissions.
    * @param incomeRuleAccessPolicy Access policy for income rule operations.
    */
   public IncomeRulesServiceImpl(IncomeRulesRespository incomeRulesRespository, CategoryRepository categoryRepository,
         FamilyMemberRepository familyMemberRepository, IncomeRuleMapper incomeRuleMapper, SecurityUtil securityUtil, IncomeRuleAccessPolicy incomeRuleAccessPolicy) {
      this.incomeRulesRespository = incomeRulesRespository;
      this.categoryRepository = categoryRepository;
      this.familyMemberRepository = familyMemberRepository;
      this.incomeRuleMapper = incomeRuleMapper;
      this.securityUtil = securityUtil;
      this.incomeRuleAccessPolicy = incomeRuleAccessPolicy;
   }

   /**
    * Retrieves paginated and filtered income rules based on optional criteria such as category,
    * user, and date range.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * This method supports dynamic query building using {@link Specification} to
    * allow flexible filtering and pagination.
    *
    * @param page      the page number to retrieve (0-based index)
    * @param size      the number of records per page
    * @param categoryId  optional category identifier to filter income rules by
    * @param familyMemberId  optional family member identifier to filter income rules by
    * @param familyId  optional family identifier to filter income rules by
    * @param isActive optional flag to filter income rules by enabled status
    * @param familyMemberIsEnabled optional flag to filter income rules by enabled status
    * @return a paginated {@link Page} of {@link IncomeRuleResponseDTO} matching the specified filters
    */
   @Override
   @Transactional(readOnly = true)
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public Page<IncomeRuleResponseDTO> findAll(int page, int size, UUID categoryId, UUID familyMemberId, UUID familyId,
         Boolean isActive, Boolean familyMemberIsEnabled) {
      // Creamos el objeto Pageable con orden descendente por fecha
      Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

      // Iniciamos la especificación vacía (sin filtros)
      Specification<IncomeRule> spec = Specification.allOf();

      // Filtro por categoría
      if (categoryId != null) spec = spec.and(IncomeRulesSpecifications.hasCategory(categoryId));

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
         spec = spec.and(IncomeRulesSpecifications.hasFamilyId(familyId));

         // Filtramos si el usuario habilitado o deshabilitado
         if (familyMemberIsEnabled != null) spec = spec.and(IncomeRulesSpecifications.hasEnabled(familyMemberId));
      }

      // Filtramos si el usuario pertenece a alguien de la familia
      if (familyMemberId != null) spec = spec.and(IncomeRulesSpecifications.hasFamilyMemberId(familyMemberId));

      return this.incomeRulesRespository.findAll(spec, pageable).map(this.incomeRuleMapper::toResponseDTO);
   }

   /**
    * Finds a income rule by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the income rule to find.
    * @return the found {@link IncomeRuleResponseDTO}.
    */
   @Override
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   public IncomeRuleResponseDTO findById(UUID id) {
      // Buscamos el ingreso recurrente por Id
      IncomeRule incomeRule = this.incomeRulesRespository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income rule not found"));

      // Comprobamos si el usuario es admin o el propietario del ingreso recurrente y si no lo es lanzamos una excepción
      this.incomeRuleAccessPolicy.validateIncomeRuleReadWriteAccess(incomeRule);

      // Convertimos el ingreso recurrente en el DTO y lo devolvemos
      return this.incomeRuleMapper.toResponseDTO(incomeRule);
   }

   /**
    * Creates a new income rule.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param dto {@link IncomeRuleCreateRequestDTO} containing the details for the new income rule.
    * @return the saved {@link IncomeRuleResponseDTO}.
    * @throws ResourceNotFoundException if the category or user does not exist.
    */   
   @Override
   @Transactional
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public IncomeRuleResponseDTO save(IncomeRuleCreateRequestDTO incomeRuleDto) {
      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(incomeRuleDto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Buscamos el family member del usuario al que se le quiere asociar el ingreso recurrente y si no existe lanzamos una excepción
      FamilyMember familyMember = this.familyMemberRepository.findById(incomeRuleDto.familyMemberId())
            .orElseThrow(() -> new ResourceNotFoundException("Family member not found"));

      // Creamos una nueva regla de ingresos
      IncomeRule incomeRule = new IncomeRule();
      incomeRule.setDescription(incomeRuleDto.description());
      incomeRule.setAmount(incomeRuleDto.amount());
      incomeRule.setCategory(category);
      incomeRule.setFamilyMember(familyMember);
      incomeRule.setDate(incomeRuleDto.date());

      // Guardamos el ingreso recurrente en la base de datos
      IncomeRule incomeRuleSaved = this.incomeRulesRespository.save(incomeRule);

      // Delvolvemos el ingreso recurrente guardado como DTO
      return this.incomeRuleMapper.toResponseDTO(incomeRuleSaved);
   }

   /**
    * Updates an existing income rule by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the income rule to update.
    * @param incomeRuleDto the updated {@link IncomeRuleCreateRequestDTO} data.
    * @return an {@link Optional} containing the updated {@link IncomeRuleResponseDTO}.
    * @throws ResourceNotFoundException if the income rule does not exist.
    */
   @Override
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public IncomeRuleResponseDTO update(IncomeRuleUpdateRequestDTO incomeRuleDto, UUID id) {
      // Buscamos el ingreso recurrente por Id
      IncomeRule incomeRuleBd = this.incomeRulesRespository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income rule not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del ingreso recurrente y si no lo es lanzamos una excepción
      this.incomeRuleAccessPolicy.validateIncomeRuleReadWriteAccess(incomeRuleBd);

      // Buscamos la categoría y si no existe lanzamos una excepción
      Category category = this.categoryRepository.findById(incomeRuleDto.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

      // Comprobamos si el family member del ingreso recurrente ha cambiado, si es así, buscamos el nuevo family member y lo actualizamos en el ingreso recurrente con las comprobaciones pertinentes
      FamilyMember familyMember = this.familyMemberRepository.findById(incomeRuleDto.familyMemberId()).orElseThrow(() -> new ResourceNotFoundException("Family not found"));
      

      // Actualizamos los datos del ingreso recurrente
      incomeRuleBd.setDescription(incomeRuleDto.description());
      incomeRuleBd.setAmount(incomeRuleDto.amount());
      incomeRuleBd.setCategory(category);
      incomeRuleBd.setFamilyMember(familyMember);
      incomeRuleBd.setDate(incomeRuleDto.date());
      incomeRuleBd.setActive(incomeRuleDto.isActive());

      // Guardamos en la base de datos
      IncomeRule updated = this.incomeRulesRespository.save(incomeRuleBd);

      // Convertimos el ingreso recurrente en el DTO y lo devolvemos
      return this.incomeRuleMapper.toResponseDTO(updated);
   }

   /**
    * Deletes an income rule by its ID.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the income rule to delete.
    * @throws ResourceNotFoundException if the income rule does not exist.
    */
   @Override
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   public void delete(UUID id) {
      // Buscamos el ingreso recurrente por Id, si no existe lanzamos una excepción
      IncomeRule incomeRule = this.incomeRulesRespository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Income rule not found"));

      // Comprobamos si el usuario es admin, propietario de la familia o el propietario del ingreso recurrente y si no lo es lanzamos una excepción
      this.incomeRuleAccessPolicy.validateIncomeRuleReadWriteAccess(incomeRule);

      // Eliminamos el ingreso recurrente
      this.incomeRulesRespository.delete(incomeRule);
   }

}
