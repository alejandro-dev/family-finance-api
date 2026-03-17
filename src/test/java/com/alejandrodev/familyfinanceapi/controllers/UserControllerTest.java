package com.alejandrodev.familyfinanceapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.alejandrodev.familyfinanceapi.dto.users.ChangePasswordRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserCreateRequestDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserResponseDTO;
import com.alejandrodev.familyfinanceapi.dto.users.UserUpdateRequestDTO;
import com.alejandrodev.familyfinanceapi.services.user.IUserService;

class UserControllerTest {

   @Test
   void changePasswordShouldReturnNoContentAndDelegateToService() {
      RecordingUserService userService = new RecordingUserService();
      UserController controller = new UserController(userService);

      ResponseEntity<Void> response = controller.ChangePassword(new ChangePasswordRequestDTO("123456"));

      assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
      assertEquals("123456", userService.changedPassword);
   }

   static class RecordingUserService implements IUserService {
      private String changedPassword;

      @Override
      public UserResponseDTO changePassword(String newPassword) {
         this.changedPassword = newPassword;
         return null;
      }

      @Override
      public Page<UserResponseDTO> findAll(int page, int size, String search) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO findById(UUID id) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO findByUsername(String username) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO register(UserCreateRequestDTO user) {
         throw new UnsupportedOperationException();
      }

      @Override
      public UserResponseDTO update(UserUpdateRequestDTO user, UUID id) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void delete(UUID id) {
         throw new UnsupportedOperationException();
      }
   }
}
