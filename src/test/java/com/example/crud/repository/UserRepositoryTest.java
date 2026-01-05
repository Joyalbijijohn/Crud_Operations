package com.example.crud.repository;

import com.example.crud.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
public class UserRepositoryTest {

    @Container
    public static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void setDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll(); // Clear the database before each test

        user1 = new User();
        user1.setName("John Doe");
        user1.setEmail("john.doe@example.com");

        user2 = new User();
        user2.setName("Jane Doe");
        user2.setEmail("jane.doe@example.com");
    }

    @Test
    void testCreateUser() {
        User savedUser = userRepository.save(user1);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("John Doe");
    }

    @Test
    void testFindById() {
        userRepository.save(user1);
        Optional<User> foundUser = userRepository.findById(user1.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void testFindAll() {
        userRepository.save(user1);
        userRepository.save(user2);
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(2);
    }

    @Test
    void testUpdateUser() {
        userRepository.save(user1);
        User userToUpdate = userRepository.findById(user1.getId()).get();
        userToUpdate.setName("Jonathan Doe");
        User updatedUser = userRepository.save(userToUpdate);
        assertThat(updatedUser.getName()).isEqualTo("Jonathan Doe");
    }

    @Test
    void testDeleteUser() {
        userRepository.save(user1);
        userRepository.deleteById(user1.getId());
        Optional<User> deletedUser = userRepository.findById(user1.getId());
        assertThat(deletedUser).isNotPresent();
    }
}
