package com.alejandrodev.familyfinanceapi.services.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.dto.families.FamilyCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.families.FamilyResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.family_members.FamilyMemberCreateDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyMemberService;
import com.alejandrodev.familyfinanceapi.services.family.IFamilyService;

@Service
public class UserRegistrationService {

   private final UserRepository userRepository;
   private final UserProvisioningService userProvisioningService;
   private final UserMapper userMapper;
   private final IFamilyService familyService;
   private final IFamilyMemberService familyMemberService;

   /**
    * Constructor for UserRegistrationService.
    *
    * @param userRepository Repository for User entities.
    * @param userProvisioningService Service for user provisioning.
    * @param userMapper Mapper for converting user entities to DTOs.
    * @param familyService Service for family operations.
    * @param familyMemberService Service for family member operations.
    */
   public UserRegistrationService(UserRepository userRepository, UserProvisioningService userProvisioningService,
         UserMapper userMapper, IFamilyService familyService, IFamilyMemberService familyMemberService) {
      this.userRepository = userRepository;
      this.userProvisioningService = userProvisioningService;
      this.userMapper = userMapper;
      this.familyService = familyService;
      this.familyMemberService = familyMemberService;
   }

   /**
    * Registers a new user in the system.
    *
    * @param userDto the user data to create.
    * @return the created {@link UserResponseDTO}.
    */
   @Transactional
   public UserResponseDTO register(UserCreateRequestDTO userDto) {
      User user = this.userProvisioningService.createUser(userDto, true);

      FamilyResponseDTO family = this.familyService.saveForRegistration(new FamilyCreateRequestDTO(userDto.familyName()));
      this.familyMemberService.saveForRegistration(
            new FamilyMemberCreateDTO(userDto.username(), userDto.birthDate(), family.id(), user.getId()));

      User reloadedUser = this.userRepository.findById(user.getId()).orElse(user);
      return this.userMapper.toResponseDTO(reloadedUser);
   }
}
