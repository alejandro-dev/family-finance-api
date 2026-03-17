package com.alejandrodev.familyfinanceapi.services.family;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.alejandrodev.familyfinanceapi.dto.family_member_invitations.FamilyMemberInvitationCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.entities.Family;
import com.alejandrodev.familyfinanceapi.entities.FamilyMemberInvitation;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.exception.AuthenticationException;
import com.alejandrodev.familyfinanceapi.exception.BadRequestException;
import com.alejandrodev.familyfinanceapi.exception.ResourceNotFoundException;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberInvitationRepository;
import com.alejandrodev.familyfinanceapi.repositories.FamilyRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.SecurityUtil;
import com.alejandrodev.familyfinanceapi.services.email.EmailType;
import com.alejandrodev.familyfinanceapi.services.email.IEmailService;
import com.alejandrodev.familyfinanceapi.services.user.UserProvisioningService;
import com.alejandrodev.familyfinanceapi.services.user.UserVerificationService;

import jakarta.transaction.Transactional;

@Service
public class FamilyMemberInvitationsService implements IFamilyMemberInvitationsService {

   private final FamilyMemberInvitationRepository familyMemberInvitationRepository;
   private final FamilyRepository familyRepository;
   private final IEmailService emailService;
   private final UserRepository userRepository;
   private final UserProvisioningService userProvisioningService;
   private final IFamilyMemberService familyMemberService;
   private final UserVerificationService userVerificationService;
   private SecurityUtil securityUtil;

   @Value("${app.frontend.url:http://localhost:3000}")
   private String frontendUrl;

   public FamilyMemberInvitationsService(FamilyMemberInvitationRepository familyMemberInvitationRepository, FamilyRepository familyRepository, IEmailService emailService, UserRepository userRepository, UserProvisioningService userProvisioningService, SecurityUtil securityUtil, IFamilyMemberService familyMemberService, UserVerificationService userVerificationService) {
      this.familyMemberInvitationRepository = familyMemberInvitationRepository;
      this.familyRepository = familyRepository;
      this.emailService = emailService;
      this.userRepository = userRepository;
      this.userProvisioningService = userProvisioningService;
      this.securityUtil = securityUtil;
      this.familyMemberService = familyMemberService;
      this.userVerificationService = userVerificationService;
   }

   /**
    * Creates a new family member invitation in the system.
    * Accessible to users with roles ADMIN or OWNER_USER.
    * 
    * @param dto the data transfer object containing the email to invite
    * @return a {@link ResponseEntity} with HTTP 200 OK if the invitation was created successfully
    */
   @Override
   @PreAuthorize("hasRole('OWNER_USER')")
   @Transactional
   public void sendFamilyMemberInvitation(FamilyMemberInvitationCreateDTO dto) {
      // Comprobamos si el usuario ya está registrado
      User user = this.userRepository.findByEmail(dto.email()).orElse(null);
      if(user != null) throw new DataIntegrityViolationException("This user is already registered");

      // Consultamos si ya existe una invitación para el email y ha sido utilizada
      FamilyMemberInvitation checkInvitation = this.familyMemberInvitationRepository.findByEmail(dto.email()).orElse(null);
      if(checkInvitation != null && checkInvitation.isUsed()) throw new DataIntegrityViolationException("This invitation has already been accepted");

      // Eliminamos tokens anteriores para el usuario
      this.deleteExistingInvitations(dto.email());

      // // Consultamos la familia
      UUID familyId = securityUtil.getCurrentFamilyId();
      Family family = this.familyRepository.findById(familyId).orElseThrow(() -> new ResourceNotFoundException("Family not found"));

      // // Creamos una invitación para el email proporcionado
      FamilyMemberInvitation invitation = new FamilyMemberInvitation();
      invitation.setEmail(dto.email());
      invitation.setFamily(family);
      
      // // Guardamos el token en la base de datos
      this.familyMemberInvitationRepository.save(invitation);

      // Enviamos el correo electrónico de verificación
      String verificationLink = frontendUrl + "/register-family-member?token=" + invitation.getToken();
      String subject = "Invitation to join the " + family.getName() + " family - Family Finance";
      this.emailService.sendEmail(dto.email(), verificationLink, dto.email(), subject, EmailType.FAMILY_MEMBER_INVITATION);
   }

   @Override
   @Transactional
   public User registerUserFromInvitation(String token, UserCreateRequestDTO dto) {
      // Buscamos el token por su token y si no existe lanzamos una excepción
      FamilyMemberInvitation invitation = this.familyMemberInvitationRepository.findByToken(token).orElseThrow(() -> new BadRequestException("Token from invitation not valid"));

      // Comprobamos si el token ya ha sido utilizado
      if (invitation.isUsed()) throw new DataIntegrityViolationException("Token from invitation already used");

      // Comprobamos si el token ha expirado
      if (invitation.isExpired()) throw new AuthenticationException("Token expired. Please request a new invitation");

      // Consultamos si existe la familia asignada
      Family family = this.familyRepository.findById(invitation.getFamily().getId()).orElseThrow(() -> new ResourceNotFoundException("Family not found"));

      // Creamos y guardamos un usuario de tipo user por defecto en DB
      User userInvitated = this.userProvisioningService.createUser(new UserCreateRequestDTO(dto.username(), dto.password(), dto.email(), dto.familyName(), dto.birthDate()), false);

      // Creamos el miembro de la familia
      this.familyMemberService.saveForRegistration(new FamilyMemberCreateDTO(userInvitated.getUsername(), dto.birthDate(), family.getId(), userInvitated.getId()));

      // Marcamos el token como utilizado     
      invitation.setUsed(true);
      this.familyMemberInvitationRepository.save(invitation);

      // Enviamos el correo electrónico de verificación
      this.userVerificationService.sendVerificationEmail(userInvitated.getId());

      return userInvitated;
   }
   
   /**
    * Deletes all existing tokens for a user.
    * 
    * @param user the user whose tokens should be deleted
   */
   @Override
   @Transactional
   public void deleteExistingInvitations(String email) {
      // Eliminamos todos los tokens existentes para el usuario
      this.familyMemberInvitationRepository.deleteByEmail(email);
   }
}
