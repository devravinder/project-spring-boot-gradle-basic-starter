package com.learn.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import com.learn.entity.User;
import com.learn.exception.DuplicateResourceException;
import com.learn.exception.ResourceNotFoundException;
import com.learn.mapper.UserMapper;
import com.learn.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl Unit Tests")
class UserServiceImplTest {

  @Mock private UserRepository userRepository;
  @Mock private UserMapper userMapper;
  @InjectMocks private UserServiceImpl userService;

  private User user;
  private UserRequest userRequest;
  private UserResponse userResponse;

  @BeforeEach
  void setUp() {
    user =
        User.builder()
            .id(1L)
            .firstName("John")
            .lastName("Doe")
            .email("john@example.com")
            .phone("1234567890")
            .active(true)
            .build();

    userRequest =
        UserRequest.builder()
            .firstName("John")
            .lastName("Doe")
            .email("john@example.com")
            .phone("1234567890")
            .active(true)
            .build();

    userResponse =
        UserResponse.builder()
            .id(1L)
            .firstName("John")
            .lastName("Doe")
            .email("john@example.com")
            .phone("1234567890")
            .active(true)
            .build();
  }

  @Nested
  @DisplayName("getAllUsers")
  class GetAllUsers {

    @Test
    @DisplayName("should return list of users")
    void shouldReturnListOfUsers() {
      when(userRepository.findAll()).thenReturn(List.of(user));
      when(userMapper.toResponseList(List.of(user))).thenReturn(List.of(userResponse));

      List<UserResponse> result = userService.getAllUsers();

      assertEquals(1, result.size());
      assertEquals("John", result.get(0).getFirstName());
      verify(userRepository).findAll();
      verify(userMapper).toResponseList(List.of(user));
    }

    @Test
    @DisplayName("should return empty list when no users exist")
    void shouldReturnEmptyList() {
      when(userRepository.findAll()).thenReturn(List.of());
      when(userMapper.toResponseList(List.of())).thenReturn(List.of());

      List<UserResponse> result = userService.getAllUsers();

      assertTrue(result.isEmpty());
    }
  }

  @Nested
  @DisplayName("getUserById")
  class GetUserById {

    @Test
    @DisplayName("should return user when found")
    void shouldReturnUserWhenFound() {
      when(userRepository.findById(1L)).thenReturn(Optional.of(user));
      when(userMapper.toResponse(user)).thenReturn(userResponse);

      UserResponse result = userService.getUserById(1L);

      assertNotNull(result);
      assertEquals("John", result.getFirstName());
      assertEquals("john@example.com", result.getEmail());
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when user not found")
    void shouldThrowWhenNotFound() {
      when(userRepository.findById(99L)).thenReturn(Optional.empty());

      ResourceNotFoundException exception =
          assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));

      assertTrue(exception.getMessage().contains("User"));
      assertTrue(exception.getMessage().contains("99"));
    }
  }

  @Nested
  @DisplayName("createUser")
  class CreateUser {

    @Test
    @DisplayName("should create user successfully")
    void shouldCreateUser() {
      when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
      when(userMapper.toEntity(userRequest)).thenReturn(user);
      when(userRepository.save(user)).thenReturn(user);
      when(userMapper.toResponse(user)).thenReturn(userResponse);

      UserResponse result = userService.createUser(userRequest);

      assertNotNull(result);
      assertEquals("John", result.getFirstName());
      verify(userRepository).save(user);
    }

    @Test
    @DisplayName("should set active to true when null")
    void shouldSetActiveToTrueWhenNull() {
      User newUser =
          User.builder().firstName("John").lastName("Doe").email("john@example.com").build();
      newUser.setActive(null);

      when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
      when(userMapper.toEntity(userRequest)).thenReturn(newUser);
      when(userRepository.save(newUser)).thenReturn(newUser);
      when(userMapper.toResponse(newUser)).thenReturn(userResponse);

      userService.createUser(userRequest);

      assertTrue(newUser.getActive());
    }

    @Test
    @DisplayName("should throw DuplicateResourceException when email exists")
    void shouldThrowWhenEmailExists() {
      when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

      DuplicateResourceException exception =
          assertThrows(DuplicateResourceException.class, () -> userService.createUser(userRequest));

      assertTrue(exception.getMessage().contains("email"));
      assertTrue(exception.getMessage().contains("john@example.com"));
      verify(userRepository, never()).save(any());
    }
  }

  @Nested
  @DisplayName("updateUser")
  class UpdateUser {

    @Test
    @DisplayName("should update user successfully")
    void shouldUpdateUser() {
      when(userRepository.findById(1L)).thenReturn(Optional.of(user));
      when(userRepository.save(user)).thenReturn(user);
      when(userMapper.toResponse(user)).thenReturn(userResponse);

      UserResponse result = userService.updateUser(1L, userRequest);

      assertNotNull(result);
      verify(userMapper).updateEntity(userRequest, user);
      verify(userRepository).save(user);
    }

    @Test
    @DisplayName("should throw when user not found")
    void shouldThrowWhenNotFound() {
      when(userRepository.findById(99L)).thenReturn(Optional.empty());

      assertThrows(ResourceNotFoundException.class, () -> userService.updateUser(99L, userRequest));
    }

    @Test
    @DisplayName("should check email uniqueness when email changes")
    void shouldCheckEmailUniquenessWhenEmailChanges() {
      UserRequest updateRequest =
          UserRequest.builder().firstName("John").lastName("Doe").email("new@example.com").build();

      when(userRepository.findById(1L)).thenReturn(Optional.of(user));
      when(userRepository.existsByEmail("new@example.com")).thenReturn(true);

      assertThrows(
          DuplicateResourceException.class, () -> userService.updateUser(1L, updateRequest));
    }

    @Test
    @DisplayName("should not check email uniqueness when email unchanged")
    void shouldNotCheckEmailWhenUnchanged() {
      when(userRepository.findById(1L)).thenReturn(Optional.of(user));
      when(userRepository.save(user)).thenReturn(user);
      when(userMapper.toResponse(user)).thenReturn(userResponse);

      userService.updateUser(1L, userRequest);

      verify(userRepository, never()).existsByEmail(any());
    }
  }

  @Nested
  @DisplayName("deleteUser")
  class DeleteUser {

    @Test
    @DisplayName("should delete user successfully")
    void shouldDeleteUser() {
      when(userRepository.findById(1L)).thenReturn(Optional.of(user));

      userService.deleteUser(1L);

      verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("should throw when user not found")
    void shouldThrowWhenNotFound() {
      when(userRepository.findById(99L)).thenReturn(Optional.empty());

      assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
      verify(userRepository, never()).delete(any());
    }
  }
}
