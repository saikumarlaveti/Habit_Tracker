package com.habitflow.Service;


import com.habitflow.DTO.Request.UserRegistrationRequest;
import com.habitflow.DTO.Response.UserRegistrationResponse;
import com.habitflow.Entity.User;
import com.habitflow.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserRegistrationResponse registerUser(
            UserRegistrationRequest request) {

        // 1. Normalize email
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // 3. Create User entity
        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        // 4. Hash password before saving
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setTimezone(request.getTimeZone());



        // 6. Save user
        User savedUser = userRepository.save(user);

        // 7. Return response DTO
        UserRegistrationResponse response =
                new UserRegistrationResponse();

        response.setId(savedUser.getId());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());
        response.setTimezone(savedUser.getTimezone());
        response.setCreatedAt(savedUser.getCreatedAt());

        return response;
    }
}