# HabitFlow — Month 2, Week 1, Day 3
## User APIs: Registration Request and Response DTOs

### Tracker objective
Implement user registration request/response DTOs.

### Registration request DTO
Package: `com.habitflow.DTO.Request`

```java
package com.habitflow.DTO.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationRequest {
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100,
          message = "Password must be between 8 and 100 characters")
    private String password;

    @Size(max = 100, message = "Timezone must not exceed 100 characters")
    private String timezone;
}
```

This DTO receives registration data from the client. Validation annotations define basic input rules. The password is input only; never return it or store it as plain text.

### Registration response DTO
Package: `com.habitflow.DTO.Response`

```java
package com.habitflow.DTO.Response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserRegistrationResponse {
    private Long id;
    private String name;
    private String email;
    private String timezone;
    private LocalDateTime createdAt;
}
```

The response DTO deliberately excludes `password` and `passwordHash`.

### Key concepts
- DTO means Data Transfer Object.
- A request DTO carries client input into the application.
- A response DTO controls which data is returned to the client.
- `@NotBlank` rejects null, empty, or whitespace-only text.
- `@Email` checks for an email-like format.
- `@Size` enforces length limits.
- Lombok `@Getter` and `@Setter` generate accessor methods.

### Completion evidence
The user confirmed both DTO classes were created and `.\mvnw.cmd clean compile` completed successfully.

The user also answered a four-question knowledge check correctly:
1. DTO stands for Data Transfer Object.
2. A request DTO receives data from the frontend/client.
3. `@NotBlank` rejects blank input.
4. `passwordHash` must not be included in the registration response.

### Interview questions and answers
**Q1. What is a DTO?**  
A DTO (Data Transfer Object) carries data between application layers or across an API boundary.

**Q2. Why use separate request and response DTOs?**  
They separate incoming data from outgoing data and help prevent exposing internal or sensitive fields.

**Q3. What is the difference between `@NotBlank` and `@NotNull`?**  
`@NotNull` rejects only null. `@NotBlank` also rejects empty and whitespace-only character sequences.

**Q4. Should a response DTO contain a password hash?**  
No. Password hashes are sensitive authentication data and should not be returned to clients.

**Q5. Does a DTO replace an entity?**  
No. A DTO models API data; an entity models persisted data and its database mapping.
