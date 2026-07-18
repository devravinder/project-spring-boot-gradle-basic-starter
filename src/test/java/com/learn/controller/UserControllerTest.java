package com.learn.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import com.learn.exception.DuplicateResourceException;
import com.learn.exception.ResourceNotFoundException;
import com.learn.service.UserService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@DisplayName("UserController Slice Tests")
class UserControllerTest {

  @Autowired private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();
  @MockitoBean private UserService userService;

  private UserRequest validRequest;
  private UserResponse userResponse;

  @BeforeEach
  void setUp() {
    validRequest =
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
  @DisplayName("GET /users")
  class GetAllUsers {

    @Test
    @DisplayName("should return 200 with list of users")
    void shouldReturnUsers() throws Exception {
      when(userService.getAllUsers()).thenReturn(List.of(userResponse));

      mockMvc
          .perform(get("/users"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$[0].id").value(1))
          .andExpect(jsonPath("$[0].firstName").value("John"))
          .andExpect(jsonPath("$[0].email").value("john@example.com"));
    }

    @Test
    @DisplayName("should return 200 with empty list")
    void shouldReturnEmptyList() throws Exception {
      when(userService.getAllUsers()).thenReturn(List.of());

      mockMvc
          .perform(get("/users"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$").isEmpty());
    }
  }

  @Nested
  @DisplayName("GET /users/{id}")
  class GetUserById {

    @Test
    @DisplayName("should return 200 with user")
    void shouldReturnUser() throws Exception {
      when(userService.getUserById(1L)).thenReturn(userResponse);

      mockMvc
          .perform(get("/users/1"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(1))
          .andExpect(jsonPath("$.firstName").value("John"))
          .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("should return 404 when user not found")
    void shouldReturn404WhenNotFound() throws Exception {
      when(userService.getUserById(99L)).thenThrow(new ResourceNotFoundException("User", 99L));

      mockMvc
          .perform(get("/users/99"))
          .andExpect(status().isNotFound())
          .andExpect(jsonPath("$.status").value(404))
          .andExpect(jsonPath("$.message").value("User not found with id: 99"));
    }
  }

  @Nested
  @DisplayName("POST /users")
  class CreateUser {

    @Test
    @DisplayName("should return 201 when user created")
    void shouldReturn201() throws Exception {
      when(userService.createUser(any(UserRequest.class))).thenReturn(userResponse);

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(validRequest)))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.id").value(1))
          .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @DisplayName("should return 409 when email already exists")
    void shouldReturn409WhenDuplicate() throws Exception {
      when(userService.createUser(any(UserRequest.class)))
          .thenThrow(new DuplicateResourceException("User", "email", "john@example.com"));

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(validRequest)))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.status").value(409))
          .andExpect(
              jsonPath("$.message").value("User already exists with email: john@example.com"));
    }

    @Test
    @DisplayName("should return 400 when firstName is blank")
    void shouldReturn400WhenFirstNameBlank() throws Exception {
      UserRequest invalid =
          UserRequest.builder().firstName("").lastName("Doe").email("test@example.com").build();

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(invalid)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.message").value("Validation failed"))
          .andExpect(jsonPath("$.errors.firstName").exists());
    }

    @Test
    @DisplayName("should return 400 when email is invalid")
    void shouldReturn400WhenEmailInvalid() throws Exception {
      UserRequest invalid =
          UserRequest.builder().firstName("John").lastName("Doe").email("not-an-email").build();

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(invalid)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("should return 400 when required fields are missing")
    void shouldReturn400WhenFieldsMissing() throws Exception {
      mockMvc
          .perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.firstName").exists())
          .andExpect(jsonPath("$.errors.lastName").exists())
          .andExpect(jsonPath("$.errors.email").exists());
    }
  }

  @Nested
  @DisplayName("PUT /users/{id}")
  class UpdateUser {

    @Test
    @DisplayName("should return 200 when user updated")
    void shouldReturn200() throws Exception {
      when(userService.updateUser(eq(1L), any(UserRequest.class))).thenReturn(userResponse);

      mockMvc
          .perform(
              put("/users/1")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(validRequest)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(1))
          .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @DisplayName("should return 404 when user not found")
    void shouldReturn404() throws Exception {
      when(userService.updateUser(eq(99L), any(UserRequest.class)))
          .thenThrow(new ResourceNotFoundException("User", 99L));

      mockMvc
          .perform(
              put("/users/99")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(validRequest)))
          .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 400 when validation fails")
    void shouldReturn400WhenInvalid() throws Exception {
      UserRequest invalid = UserRequest.builder().firstName("").lastName("").email("bad").build();

      mockMvc
          .perform(
              put("/users/1")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(invalid)))
          .andExpect(status().isBadRequest());
    }
  }

  @Nested
  @DisplayName("DELETE /users/{id}")
  class DeleteUser {

    @Test
    @DisplayName("should return 204 when user deleted")
    void shouldReturn204() throws Exception {
      doNothing().when(userService).deleteUser(1L);

      mockMvc.perform(delete("/users/1")).andExpect(status().isNoContent());

      verify(userService).deleteUser(1L);
    }

    @Test
    @DisplayName("should return 404 when user not found")
    void shouldReturn404() throws Exception {
      doThrow(new ResourceNotFoundException("User", 99L)).when(userService).deleteUser(99L);

      mockMvc.perform(delete("/users/99")).andExpect(status().isNotFound());
    }
  }
}
