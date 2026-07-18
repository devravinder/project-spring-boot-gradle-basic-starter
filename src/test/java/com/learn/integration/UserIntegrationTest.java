package com.learn.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.dto.request.UserRequest;
import com.learn.entity.User;
import com.learn.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:testdb",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.liquibase.enabled=false"
    })
@DisplayName("User Integration Tests")
class UserIntegrationTest {

  @Autowired private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();
  @Autowired private UserRepository userRepository;

  @BeforeEach
  void setUp() {
    userRepository.deleteAll();
  }

  private UserRequest createValidRequest(String firstName, String lastName, String email) {
    return UserRequest.builder()
        .firstName(firstName)
        .lastName(lastName)
        .email(email)
        .phone("1234567890")
        .active(true)
        .build();
  }

  @Nested
  @DisplayName("Full CRUD Flow")
  class CrudFlow {

    @Test
    @DisplayName("should create a user")
    void shouldCreateUser() throws Exception {
      UserRequest request = createValidRequest("John", "Doe", "john@example.com");

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.id").exists())
          .andExpect(jsonPath("$.firstName").value("John"))
          .andExpect(jsonPath("$.lastName").value("Doe"))
          .andExpect(jsonPath("$.email").value("john@example.com"))
          .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("should get user by id")
    void shouldGetUserById() throws Exception {
      // Create a user first
      User user =
          userRepository.save(
              User.builder()
                  .firstName("John")
                  .lastName("Doe")
                  .email("john@example.com")
                  .active(true)
                  .build());

      mockMvc
          .perform(get("/users/" + user.getId()))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(user.getId()))
          .andExpect(jsonPath("$.firstName").value("John"))
          .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("should get all users")
    void shouldGetAllUsers() throws Exception {
      userRepository.save(
          User.builder()
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .active(true)
              .build());
      userRepository.save(
          User.builder()
              .firstName("Jane")
              .lastName("Smith")
              .email("jane@example.com")
              .active(true)
              .build());

      mockMvc
          .perform(get("/users"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("should update user")
    void shouldUpdateUser() throws Exception {
      User user =
          userRepository.save(
              User.builder()
                  .firstName("John")
                  .lastName("Doe")
                  .email("john@example.com")
                  .active(true)
                  .build());

      UserRequest updateRequest = createValidRequest("Jane", "Smith", "jane@example.com");

      mockMvc
          .perform(
              put("/users/" + user.getId())
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(updateRequest)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.firstName").value("Jane"))
          .andExpect(jsonPath("$.lastName").value("Smith"))
          .andExpect(jsonPath("$.email").value("jane@example.com"));
    }

    @Test
    @DisplayName("should delete user")
    void shouldDeleteUser() throws Exception {
      User user =
          userRepository.save(
              User.builder()
                  .firstName("John")
                  .lastName("Doe")
                  .email("john@example.com")
                  .active(true)
                  .build());

      mockMvc.perform(delete("/users/" + user.getId())).andExpect(status().isNoContent());

      // Verify user is deleted
      mockMvc.perform(get("/users/" + user.getId())).andExpect(status().isNotFound());
    }
  }

  @Nested
  @DisplayName("Error Scenarios")
  class ErrorScenarios {

    @Test
    @DisplayName("should return 404 for non-existent user")
    void shouldReturn404ForNonExistentUser() throws Exception {
      mockMvc
          .perform(get("/users/999"))
          .andExpect(status().isNotFound())
          .andExpect(jsonPath("$.status").value(404))
          .andExpect(jsonPath("$.message").value("User not found with id: 999"));
    }

    @Test
    @DisplayName("should return 409 for duplicate email on create")
    void shouldReturn409ForDuplicateEmailOnCreate() throws Exception {
      userRepository.save(
          User.builder()
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .active(true)
              .build());

      UserRequest duplicateRequest = createValidRequest("Jane", "Smith", "john@example.com");

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(duplicateRequest)))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.status").value(409))
          .andExpect(
              jsonPath("$.message").value("User already exists with email: john@example.com"));
    }

    @Test
    @DisplayName("should return 409 for duplicate email on update")
    void shouldReturn409ForDuplicateEmailOnUpdate() throws Exception {
      User user1 =
          userRepository.save(
              User.builder()
                  .firstName("John")
                  .lastName("Doe")
                  .email("john@example.com")
                  .active(true)
                  .build());
      userRepository.save(
          User.builder()
              .firstName("Jane")
              .lastName("Smith")
              .email("jane@example.com")
              .active(true)
              .build());

      UserRequest updateRequest = createValidRequest("John", "Doe", "jane@example.com");

      mockMvc
          .perform(
              put("/users/" + user1.getId())
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(updateRequest)))
          .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("should return 400 for invalid request")
    void shouldReturn400ForInvalidRequest() throws Exception {
      mockMvc
          .perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.message").value("Validation failed"))
          .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    @DisplayName("should return 404 when updating non-existent user")
    void shouldReturn404WhenUpdatingNonExistent() throws Exception {
      UserRequest request = createValidRequest("John", "Doe", "john@example.com");

      mockMvc
          .perform(
              put("/users/999")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 404 when deleting non-existent user")
    void shouldReturn404WhenDeletingNonExistent() throws Exception {
      mockMvc.perform(delete("/users/999")).andExpect(status().isNotFound());
    }
  }

  @Nested
  @DisplayName("Validation")
  class Validation {

    @Test
    @DisplayName("should reject email exceeding max length")
    void shouldRejectLongEmail() throws Exception {
      String longEmail = "a".repeat(250) + "@test.com";
      UserRequest request = createValidRequest("John", "Doe", longEmail);

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("should reject firstName exceeding max length")
    void shouldRejectLongFirstName() throws Exception {
      String longName = "a".repeat(101);
      UserRequest request = createValidRequest(longName, "Doe", "john@example.com");

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.firstName").exists());
    }

    @Test
    @DisplayName("should reject phone exceeding max length")
    void shouldRejectLongPhone() throws Exception {
      UserRequest request =
          UserRequest.builder()
              .firstName("John")
              .lastName("Doe")
              .email("john@example.com")
              .phone("1".repeat(21))
              .build();

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.phone").exists());
    }

    @Test
    @DisplayName("should accept valid request with optional fields null")
    void shouldAcceptValidRequestWithOptionalFieldsNull() throws Exception {
      UserRequest request =
          UserRequest.builder().firstName("John").lastName("Doe").email("john@example.com").build();

      mockMvc
          .perform(
              post("/users")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.active").value(true)); // default active = true
    }
  }
}
