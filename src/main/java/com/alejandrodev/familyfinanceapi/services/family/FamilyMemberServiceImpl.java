package com.alejandrodev.familyfinanceapi.services.family;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberUpdateDTO;
import com.alejandrodev.familyfinanceapi.entities.Family;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.Role;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.specification.FamilyMemberSpecifications;

@Service
public class FamilyMemberServiceImpl implements IFamilyMemberService {

   private final FamilyMemberRepository familyMemberRepository;
   private final FamilyRepository familyRepository;
   private final UserRepository userRepository;
   private SecurityUtil securityUtil;

   public FamilyMemberServiceImpl(FamilyMemberRepository familyMemberRepository, FamilyRepository familyRepository, UserRepository userRepository, SecurityUtil securityUtil) {
      this.familyMemberRepository = familyMemberRepository;
      this.familyRepository = familyRepository;
      this.userRepository = userRepository;
      this.securityUtil = securityUtil;
   }

   /**
    * Retrieves all family members from the database and converts them to DTOs.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    * @param page the page number for pagination (default is 0)
    * @param size the number of records per page (default is 10)
    * @return an iterable of {@link FamilyMemberResponseDTO} representing all family members.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Transactional(readOnly = true)
   @Override
   public Page<FamilyMemberResponseDTO> findAll(int page, int size, UUID familyId, Boolean enabled) {
      // Creamos el objeto Pageable con orden descendente por fecha de creación
      Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

      // Iniciamos la especificación vacía (sin filtros)
      Specification<FamilyMember> spec = Specification.allOf();

      // Si el usuario no es admin, filtramos por la familia del usuario autenticado
      if(!this.securityUtil.isAdmin()){
         spec = spec.and(FamilyMemberSpecifications.hasFamilyId(this.securityUtil.getCurrentFamilyId()));

      } else if(familyId != null){
         spec = spec.and(FamilyMemberSpecifications.hasFamilyId(familyId));
      }

      // Filtramos si el usuario habilitado o deshabilitado
      if (enabled != null) {
         if (enabled) spec = spec.and(FamilyMemberSpecifications.isEnabled());
         else spec = spec.and(FamilyMemberSpecifications.isDisabled());
      }

      // Devolvemos la página de miembros de la familia convertidos a DTOs
      return this.familyMemberRepository.findAll(spec, pageable).map(this::convertFamilyMembertoFamilyMemberResponseDTO);
   }

   /**
    * Finds a family member by its ID and converts it to a DTO.
    * Accessible to users with roles ADMIN, OWNER_USER or USER.
    *
    * @param id UUID of the family member to find.
    * @return the found {@link FamilyMemberResponseDTO}.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER', 'USER')")
   @Override
   public FamilyMemberResponseDTO findById(UUID id) {
      // Buscamos el miembro de la familia por su Id y si no existe lanzamos una excepción
      FamilyMember familyMember = this.familyMemberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Family member not found"));

      // Comprobamos si el usuario autenticado es admin y el familiar a buscar no pertence al usuario autenticado
      if(!this.securityUtil.getCurrentFamilyMemberId().equals(id)) {
         // Comprobamos si el usuario autenticado pertence a la familia del familiar
         this.validateUserAccess(familyMember);
      }

      // Convertimos el miembro de la familia en el DTO y lo devolvemos
      return this.convertFamilyMembertoFamilyMemberResponseDTO(familyMember);
   }

   /**
    * Saves a new family member to the database.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param familyMember the family member entity to save.
    * @return the created {@link FamilyMemberResponseDTO}.
    * @throws ResourceNotFoundException if the family does not exist.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Override
   public FamilyMemberResponseDTO save(FamilyMemberCreateDTO familyMemberDto) {
      // Consultamos si el usuario autenticado no es admin o no perternece a la familia del usuario que se quiere crear
      this.validateUserAccess(new FamilyMember(){{
         setFamily(new Family(){{
            setId(familyMemberDto.familyId());
         }});
      }});

      return this.saveFamilyMemberInternal(familyMemberDto);
   }

   /**
    * Saves a new family member during public registration.
    *
    * @param familyMemberDto the family member data to save.
    * @return the created {@link FamilyMemberResponseDTO}.
    */
   @Transactional
   @Override
   public FamilyMemberResponseDTO saveForRegistration(FamilyMemberCreateDTO familyMemberDto) {
      return this.saveFamilyMemberInternal(familyMemberDto);
   }

   /**
    * Saves a new family member during public registration.
    *
    * @param familyMemberDto the family member data to save.
    * @return the created {@link FamilyMemberResponseDTO}.
    * @throws ResourceNotFoundException if the family does not exist.
    * @throws ResourceNotFoundException if the user does not exist.
    */
   private FamilyMemberResponseDTO saveFamilyMemberInternal(FamilyMemberCreateDTO familyMemberDto) {
      // Consultamos si existe la familia asignada
      Family family = this.familyRepository.findById(familyMemberDto.familyId()).orElseThrow(() -> new ResourceNotFoundException("Family not found"));

      // Si hay un usuario asignado, comprobamos si existe
      User user = null;
      if(familyMemberDto.userId() != null) {
         user = this.userRepository.findById(familyMemberDto.userId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
      }

      // Creamos el nuevo miembro de la familia
      FamilyMember familyMember = new FamilyMember();
      familyMember.setName(familyMemberDto.name());
      familyMember.setBirthDate(familyMemberDto.birthDate());
      familyMember.setFamily(family);
      familyMember.setUser(user);

      // Guardamos en la base de datos
      FamilyMember familyMemberSaved = this.familyMemberRepository.save(familyMember);

      // Convertimos el miembro de la familia en el DTO y lo devolvemos
      return this.convertFamilyMembertoFamilyMemberResponseDTO(familyMemberSaved);
   }

   /**
    * Saves a new family member to the database.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param familyMemberDto the family member entity to save.
    * @param id the family member identifier.
    * @return the updated {@link FamilyMemberResponseDTO}.
    * @throws ResourceNotFoundException if the family member does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Override
   public FamilyMemberResponseDTO update(FamilyMemberUpdateDTO familyMemberDto, UUID id) {
      // Buscamos el miembro de la familia por su Id y si no existe lanzamos una excepción
      FamilyMember familyMemberBd = this.familyMemberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Family member not found"));

      // Consultamos si el usuario autenticado no es admin o no perternece a la familia del usuario que se quiere crear
      this.validateUserAccess(new FamilyMember(){{
         setFamily(new Family(){{
            setId(familyMemberBd.getFamily().getId());
         }});
      }});

      // Actualizamos los campos del miembro de la familia existente
      familyMemberBd.setName(familyMemberDto.name());
      familyMemberBd.setBirthDate(familyMemberDto.birthDate());
      familyMemberBd.setEnabled(familyMemberDto.isEnabled());

      // Guardamos los cambios en la base de datos
      FamilyMember familyMemberUpdated =this.familyMemberRepository.save(familyMemberBd);

      // Convertimos el miembro de la familia en el DTO y lo devolvemos
      return this.convertFamilyMembertoFamilyMemberResponseDTO(familyMemberUpdated);
   }

   /**
    * Deletes a family member by its ID.
    * Accessible to users with roles ADMIN or OWNER_USER.
    *
    * @param id UUID of the family member to delete.
    * @throws ResourceNotFoundException if the family member does not exist.
    */
   @PreAuthorize("hasAnyRole('ADMIN', 'OWNER_USER')")
   @Override
   public void delete(UUID id) {
      // Consultamos si el usuario no es admin
      /*if(!this.securityUtil.isAdmin()) {
         throw new ResourceNotFoundException("Family member not found");
      }*/

      // Buscamos el miembro de la familia por su Id y si no existe lanzamos una excepción
      FamilyMember familyMember = this.familyMemberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Family member not found"));

      // Comprobamos si el usuario es admin o el propietario de la familia y si no lo es lanzamos una excepción
      this.validateUserAccess(familyMember);

      // Eliminamos el miembro de la familia (deshabilitándolo)
      familyMember.setEnabled(false);
      this.familyMemberRepository.save(familyMember);
   }
   
   /**
    * Converts a {@link FamilyMember} entity to {@link FamilyMemberResponseDTO}.
    *
    * @param familyMember the user entity to convert.
    * @return the converted {@link FamilyMemberResponseDTO}.
    */
   private FamilyMemberResponseDTO convertFamilyMembertoFamilyMemberResponseDTO(FamilyMember familyMember) {
      boolean isOwnerUser = false;
      if(familyMember.getUser() != null){
         // Comprobamos si el usuario es admin o propietario de la familia
         Set<String> roleNames = familyMember.getUser().getRoles().stream()
                                    .map(Role::getName)
                                    .collect(Collectors.toSet());
                     
         isOwnerUser = roleNames.contains("ROLE_OWNER_USER");
      }
      

      return new FamilyMemberResponseDTO(
            familyMember.getId(),
            familyMember.getName(),
            familyMember.getBirthDate(),
            familyMember.getUser() != null ? familyMember.getUser().getEmail() : null,
            familyMember.getFamily().getId(),
            familyMember.getUser() != null ? familyMember.getUser().getId() : null,
            familyMember.isEnabled(),
            isOwnerUser
      );
   }

   /**
    * Validates if the user has access to the family member.
    * If the user is not an admin, it checks if the family member is the same family as the current user.
    * @throws ResourceNotFoundException if the user does not have access.
    * @param expense
    * @return void
    */
   private void validateUserAccess(FamilyMember familyMember) {
      // Si es admin, no hace nada
      if(this.securityUtil.isAdmin()) return;

      UUID currentFamily = securityUtil.getCurrentFamilyId();

      // Verificamos si el familiar pertenece a la familia del usuario autenticado
      if (!familyMember.getFamily().getId().equals(currentFamily)) throw new ResourceNotFoundException("Family member not found");
   }
}
