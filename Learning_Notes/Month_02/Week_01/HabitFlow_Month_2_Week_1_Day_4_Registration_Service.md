# HabitFlow – Month 2, Week 1, Day 4
## Registration Service

**Tracker objective:** Implement registration service with unique email validation.

**Status:** Completed – implementation compiles and the Spring Boot application starts successfully. Actual registration behavior still needs dedicated tests on Day 6.

---

## 1. What was implemented

- `UserRepository` with `existsByEmail(String email)`.
- BCrypt password encoder configuration.
- `UserService` with registration logic.
- Duplicate-email check before saving.
- Email normalization using `trim()` and `toLowerCase(Locale.ROOT)`.
- Password hashing before persistence.
- Mapping the saved user to `UserRegistrationResponse`.
- Automatic timestamp handling in the `User` entity using `@PrePersist` and `@PreUpdate`.

## 2. UserRepository

Package: `com.habitflow.repository`

```java
package com.habitflow.repository;

import com.habitflow.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
```

`existsByEmail` is a Spring Data JPA derived query method. Spring Data creates the query from the method name.

## 3. PasswordConfig

Package: `com.habitflow.Config` (use the exact package casing in the project).

```java
package com.habitflow.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

The `PasswordEncoder` bean is injected into `UserService`. BCrypt hashes the raw password before it is stored.

## 4. UserService

Package: `com.habitflow.Service`

```java
package com.habitflow.Service;

import com.habitflow.DTO.Request.UserRegistrationRequest;
import com.habitflow.DTO.Response.UserRegistrationResponse;
import com.habitflow.Entity.User;
import com.habitflow.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        // 5. Save user
        User savedUser = userRepository.save(user);

        // 6. Return response DTO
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
```

The manual timestamp assignments were removed because the `User` entity has lifecycle callbacks:

```java
@PrePersist
protected void onCreate() {
    LocalDateTime now = LocalDateTime.now();
    createdAt = now;
    updatedAt = now;
}

@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

## 5. Registration request DTO

Package: `com.habitflow.DTO.Request`

The request DTO contains `name`, `email`, `password`, and `timeZone`. The field is spelled `timeZone`, so Lombok generates `getTimeZone()`.

Relevant service call:

```java
user.setTimezone(request.getTimeZone());
```

The entity field is `timezone`, so its setter is `setTimezone()`.

## 6. Registration flow

1. Receive `UserRegistrationRequest`.
2. Trim and lowercase the email.
3. Check `userRepository.existsByEmail(email)`.
4. If the email exists, throw an exception.
5. Create a `User` entity.
6. Set the user's name and normalized email.
7. Hash the password with BCrypt.
8. Set the timezone.
9. Save the user.
10. Return `UserRegistrationResponse`.

The response DTO does not expose the raw password or `passwordHash`.

## 7. Important database protection

The service-level `existsByEmail` check gives a useful duplicate-email validation message. Keep the database unique constraint on `users.email` as well. The database constraint protects against concurrent requests that might both pass the service check before either inserts.

## 8. Completion evidence

- [x] UserRepository includes `existsByEmail`.
- [x] Password encoder dependency and configuration added.
- [x] UserService registration implementation created.
- [x] Duplicate email check implemented.
- [x] Password is encoded before saving.
- [x] Response DTO excludes password information.
- [x] Project compilation successful.
- [x] Spring Boot application starts successfully.
- [ ] Actual valid-registration and duplicate-email behavior tests – scheduled for Day 6.

## 9. Interview questions and answers

**Q1. What is the purpose of `existsByEmail()`?**  
It checks whether a user with the supplied email already exists in the database.

**Q2. Why normalize an email before checking it?**  
Trimming removes accidental surrounding spaces, and lowercasing provides consistent email storage and comparison.

**Q3. Why use `PasswordEncoder`?**  
To hash passwords before storing them. Raw passwords should not be stored in the database.

**Q4. What is BCrypt?**  
BCrypt is a password-hashing algorithm designed for securely storing password hashes. It uses a salt and is intentionally computationally expensive.

**Q5. What does `@Transactional` do?**  
It defines a transaction boundary. If the operation fails with a qualifying exception, the transaction can be rolled back.

**Q6. Why keep a unique constraint in the database if the service already checks email?**  
Two concurrent requests can both pass the service check. The database constraint provides the final guarantee against duplicate values.

**Q7. Why return a response DTO instead of the User entity?**  
It controls which user information is exposed to the caller and prevents sensitive fields such as `passwordHash` from being returned.

**Q8. What do `@PrePersist` and `@PreUpdate` do?**  
They are JPA lifecycle callbacks. They run before an entity is inserted and updated, respectively, allowing timestamps to be assigned automatically.

---

**Next tracker task:** Month 2, Week 1, Day 5 – Password security: understand password hashing and configure `BCryptPasswordEncoder`.
