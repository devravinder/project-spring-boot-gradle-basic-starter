package com.learn.mapper;

import static org.junit.jupiter.api.Assertions.*;

import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import com.learn.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("UserMapper Tests")
class UserMapperTest {

  private UserMapper userMapper;

  @BeforeEach
  void setUp() {
    userMapper = new UserMapperImpl();
  }

  @Nested
  @DisplayName("toResponse")
  class ToResponse {

    @Test
    @DisplayName("should map User entity to UserResponse")
    void shouldMapUserToResponse() {
      User user =
          User.builder()
              .id(1L)
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .phone("1234567890")
              .active(true)
              .createdAt(LocalDateTime.of(2025, 1, 1, 10, 0))
              .updatedAt(LocalDateTime.of(2025, 1, 2, 10, 0))
              .build();

      UserResponse response = userMapper.toResponse(user);

      assertNotNull(response);
      assertEquals(1L, response.getId());
      assertEquals("John", response.getFirstName());
      assertEquals("Doe", response.getLastName());
      assertEquals("john@example.com", response.getEmail());
      assertEquals("1234567890", response.getPhone());
      assertTrue(response.getActive());
      assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), response.getCreatedAt());
      assertEquals(LocalDateTime.of(2025, 1, 2, 10, 0), response.getUpdatedAt());
    }

    @Test
    @DisplayName("should return null when input is null")
    void shouldReturnNullWhenInputNull() {
      assertNull(userMapper.toResponse(null));
    }
  }

  @Nested
  @DisplayName("toResponseList")
  class ToResponseList {

    @Test
    @DisplayName("should map list of User entities to list of UserResponses")
    void shouldMapList() {
      User user1 =
          User.builder().id(1L).firstName("John").lastName("Doe").email("john@example.com").build();
      User user2 =
          User.builder().id(2L).firstName("Jane").lastName("Doe").email("jane@example.com").build();

      List<UserResponse> responses = userMapper.toResponseList(List.of(user1, user2));

      assertEquals(2, responses.size());
      assertEquals("John", responses.get(0).getFirstName());
      assertEquals("Jane", responses.get(1).getFirstName());
    }

    @Test
    @DisplayName("should return null when input is null")
    void shouldReturnNullWhenInputNull() {
      assertNull(userMapper.toResponseList(null));
    }
  }

  @Nested
  @DisplayName("toEntity")
  class ToEntity {

    @Test
    @DisplayName("should map UserRequest to User entity")
    void shouldMapRequestToEntity() {
      UserRequest request =
          UserRequest.builder()
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .phone("1234567890")
              .active(true)
              .build();

      User entity = userMapper.toEntity(request);

      assertNotNull(entity);
      assertNull(entity.getId());
      assertEquals("John", entity.getFirstName());
      assertEquals("Doe", entity.getLastName());
      assertEquals("john@example.com", entity.getEmail());
      assertEquals("1234567890", entity.getPhone());
      assertTrue(entity.getActive());
      assertNull(entity.getCreatedAt());
      assertNull(entity.getUpdatedAt());
    }

    @Test
    @DisplayName("should return null when input is null")
    void shouldReturnNullWhenInputNull() {
      assertNull(userMapper.toEntity(null));
    }
  }

  @Nested
  @DisplayName("updateEntity")
  class UpdateEntity {

    @Test
    @DisplayName("should update entity fields from request")
    void shouldUpdateEntity() {
      User existingUser =
          User.builder()
              .id(1L)
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .phone("1234567890")
              .active(true)
              .createdAt(LocalDateTime.of(2025, 1, 1, 10, 0))
              .updatedAt(LocalDateTime.of(2025, 1, 1, 10, 0))
              .build();

      UserRequest updateRequest =
          UserRequest.builder()
              .firstName("Jane")
              .lastName("Smith")
              .email("jane@example.com")
              .phone("0987654321")
              .active(false)
              .build();

      userMapper.updateEntity(updateRequest, existingUser);

      assertEquals(1L, existingUser.getId()); // id should not change
      assertEquals("Jane", existingUser.getFirstName());
      assertEquals("Smith", existingUser.getLastName());
      assertEquals("jane@example.com", existingUser.getEmail());
      assertEquals("0987654321", existingUser.getPhone());
      assertFalse(existingUser.getActive());
      assertEquals(
          LocalDateTime.of(2025, 1, 1, 10, 0), existingUser.getCreatedAt()); // should not change
    }

    @Test
    @DisplayName("should ignore null fields in request (partial update)")
    void shouldIgnoreNullFields() {
      User existingUser =
          User.builder()
              .id(1L)
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .phone("1234567890")
              .active(true)
              .build();

      UserRequest partialRequest = UserRequest.builder().firstName("Jane").build();

      userMapper.updateEntity(partialRequest, existingUser);

      assertEquals("Jane", existingUser.getFirstName());
      assertEquals("Doe", existingUser.getLastName()); // unchanged
      assertEquals("john@example.com", existingUser.getEmail()); // unchanged
      assertEquals("1234567890", existingUser.getPhone()); // unchanged
      assertTrue(existingUser.getActive()); // unchanged
    }
  }
}
