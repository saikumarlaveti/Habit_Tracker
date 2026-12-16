
package com.habitflow;

import com.habitflow.Service.UserService;
import com.habitflow.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.habitflow.DTO.Request.UserRegistrationRequest;
import com.habitflow.DTO.Response.UserRegistrationResponse;
import com.habitflow.Entity.User;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import java.util.Set;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    // Runs before every test
    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        userService = new UserService(
                userRepository,
                passwordEncoder
        );
    }

    @Test
    void registerUser_ShouldRegisterSuccessfully() {

        // Arrange: Prepare request
        UserRegistrationRequest request =
                new UserRegistrationRequest();

        request.setName("Rahul");
        request.setEmail("RAHUL@GMAIL.COM");
        request.setPassword("Rahul@123");
        request.setTimeZone("Asia/Kolkata");

        // Mock duplicate email check
        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(false);

        // Mock password encoding
        when(passwordEncoder.encode("Rahul@123"))
                .thenReturn("encoded-password");

        // Mock database save
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        // Act: Execute registration
        UserRegistrationResponse response =
                userService.registerUser(request);

        // Assert: Verify response
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rahul", response.getName());
        assertEquals("rahul@gmail.com", response.getEmail());
        assertEquals("Asia/Kolkata", response.getTimezone());

        // Verify password was encoded
        verify(passwordEncoder).encode("Rahul@123");

        // Verify user was saved
        verify(userRepository).save(any(User.class));
    }


    @Test
    void registerUser_ShouldThrowException_WhenEmailAlreadyExists() {

        // Arrange
        UserRegistrationRequest request =
                new UserRegistrationRequest();

        request.setName("Rahul");
        request.setEmail("rahul@gmail.com");
        request.setPassword("Rahul@123");
        request.setTimeZone("Asia/Kolkata");

        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(true);

        // Act and Assert
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> userService.registerUser(request)
                );

        assertEquals(
                "Email is already registered",
                exception.getMessage()
        );

        // Verify that no user was saved
        verify(userRepository, never()).save(any(User.class));

        // Password encoding should not happen
        verify(passwordEncoder, never()).encode(anyString());
    }


    @Test
    void userRegistrationRequest_ShouldRejectInvalidInputs() {

        UserRegistrationRequest request =
                new UserRegistrationRequest();

        request.setName("");
        request.setEmail("invalid-email");
        request.setPassword("123");
        request.setTimeZone("Asia/Kolkata");

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            Set<ConstraintViolation<UserRegistrationRequest>> violations =
                    validator.validate(request);

            assertFalse(violations.isEmpty());

            assertTrue(
                    violations.stream()
                            .anyMatch(v -> v.getPropertyPath()
                                    .toString().equals("name"))
            );

            assertTrue(
                    violations.stream()
                            .anyMatch(v -> v.getPropertyPath()
                                    .toString().equals("email"))
            );

            assertTrue(
                    violations.stream()
                            .anyMatch(v -> v.getPropertyPath()
                                    .toString().equals("password"))
            );
        }
    }

    // Temporary test to verify service creation
    @Test
    void testUserServiceCreation() {

        assertNotNull(userService);

    }
}
