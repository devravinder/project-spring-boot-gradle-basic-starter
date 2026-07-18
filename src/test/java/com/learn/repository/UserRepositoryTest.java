package com.learn.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.learn.entity.User;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@TestPropertySource(
    properties = {"spring.liquibase.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop"})
@DisplayName("UserRepository Tests")
class UserRepositoryTest {

  @Autowired private UserRepository userRepository;
  @Autowired private TestEntityManager entityManager;

  private User user;

  @BeforeEach
  void setUp() {
    user =
        User.builder()
            .firstName("John")
            .lastName("Doe")
            .email("john@example.com")
            .phone("1234567890")
            .active(true)
            .build();
  }

  @Nested
  @DisplayName("findByEmail")
  class FindByEmail {

    @Test
    @DisplayName("should return user when email exists")
    void shouldReturnUserWhenEmailExists() {
      entityManager.persistAndFlush(user);

      Optional<User> found = userRepository.findByEmail("john@example.com");

      assertTrue(found.isPresent());
      assertEquals("John", found.get().getFirstName());
      assertEquals("Doe", found.get().getLastName());
      assertEquals("john@example.com", found.get().getEmail());
    }

    @Test
    @DisplayName("should return empty when email does not exist")
    void shouldReturnEmptyWhenEmailNotExists() {
      Optional<User> found = userRepository.findByEmail("notfound@example.com");

      assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("should be case-sensitive")
    void shouldBeCaseSensitive() {
      entityManager.persistAndFlush(user);

      Optional<User> found = userRepository.findByEmail("JOHN@EXAMPLE.COM");

      assertFalse(found.isPresent());
    }
  }

  @Nested
  @DisplayName("existsByEmail")
  class ExistsByEmail {

    @Test
    @DisplayName("should return true when email exists")
    void shouldReturnTrueWhenEmailExists() {
      entityManager.persistAndFlush(user);

      assertTrue(userRepository.existsByEmail("john@example.com"));
    }

    @Test
    @DisplayName("should return false when email does not exist")
    void shouldReturnFalseWhenEmailNotExists() {
      assertFalse(userRepository.existsByEmail("notfound@example.com"));
    }
  }

  @Nested
  @DisplayName("CRUD Operations")
  class CrudOperations {

    @Test
    @DisplayName("should save and retrieve user")
    void shouldSaveAndRetrieve() {
      User saved = userRepository.save(user);

      assertNotNull(saved.getId());

      Optional<User> found = userRepository.findById(saved.getId());
      assertTrue(found.isPresent());
      assertEquals("John", found.get().getFirstName());
    }

    @Test
    @DisplayName("should update user")
    void shouldUpdateUser() {
      User saved = entityManager.persistAndFlush(user);

      saved.setFirstName("Jane");
      userRepository.saveAndFlush(saved);

      User updated = entityManager.find(User.class, saved.getId());
      assertEquals("Jane", updated.getFirstName());
    }

    @Test
    @DisplayName("should delete user")
    void shouldDeleteUser() {
      User saved = entityManager.persistAndFlush(user);
      Long id = saved.getId();

      userRepository.deleteById(id);
      entityManager.flush();

      assertNull(entityManager.find(User.class, id));
    }

    @Test
    @DisplayName("should find all users")
    void shouldFindAllUsers() {
      entityManager.persistAndFlush(user);
      User user2 =
          User.builder()
              .firstName("Jane")
              .lastName("Smith")
              .email("jane@example.com")
              .active(true)
              .build();
      entityManager.persistAndFlush(user2);

      assertEquals(2, userRepository.findAll().size());
    }
  }
}
