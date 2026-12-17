# HabitFlow – Month 2, Week 1, Day 5
## Password Security

**Tracker objective:** Understand password hashing and configure `BCryptPasswordEncoder`.

**Status:** Completed. BCrypt configuration and both correct-password and wrong-password verification experiments succeeded.

## 1. Why password security matters

Never store a user's raw password directly in the database. Store a password hash in the `password_hash` column instead.

## 2. Hashing versus encryption

- Password hashing is designed to be one-way and is not intended to recover the original password.
- Encryption is designed to be reversible with the appropriate key.
- Use a dedicated password-hashing algorithm for password storage.

## 3. BCrypt

BCrypt is a password-hashing algorithm designed for password storage.

- It generates a salt automatically.
- The same raw password can produce different hashes.
- It uses a configurable computational cost.
- It verifies a raw password against a stored hash using `matches()`.

The observed hash began with `$2a$10$...`. `$2a$` identifies a BCrypt version and `$10$` is the cost factor shown in that hash. The remaining characters contain salt and hash data. The hash is expected to vary between runs.

## 4. HabitFlow PasswordConfig

```java
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- `@Configuration` marks a Spring configuration class.
- `@Bean` registers the returned object in Spring's application context.
- `PasswordEncoder` is Spring's password-encoding abstraction.
- `BCryptPasswordEncoder` is the BCrypt implementation.

`UserService` receives this bean through constructor injection and calls `encode()` before saving a new user's password.

## 5. Practical BCrypt experiment

A separate experiment class was used so demonstration code did not need to be added to production `UserService`.

```java
PasswordEncoder passwordEncoder =
        new BCryptPasswordEncoder();

String rawPassword = "Rahul@123";

String encodedPassword =
        passwordEncoder.encode(rawPassword);

System.out.println("Encoded Password: " + encodedPassword);

System.out.println(
        "Correct Password Matches: " +
        passwordEncoder.matches(rawPassword, encodedPassword)
);

System.out.println(
        "Wrong Password Matches: " +
        passwordEncoder.matches("WrongPassword", encodedPassword)
);
```

### Actual observed result

```text
Encoded Password: $2a$10$GPFDM1BK1X1tBOn2OlmHduXx/5dIOUuIG9yL2cA85fCL8wZKPTFuS
Correct Password Matches: true
Wrong Password Matches: false
```

The hash varies between runs because BCrypt generates a salt.

## 6. How password verification works during login

1. The user submits a raw password.
2. The application retrieves the stored password hash.
3. The application calls:

```java
passwordEncoder.matches(rawPassword, storedPasswordHash);
```

4. `true` means the supplied password matches the stored hash.
5. `false` means it does not match.

The application does not decrypt the stored hash.

## 7. Completion checklist

- [x] Understand why raw passwords must not be stored.
- [x] Understand password hashing.
- [x] Understand BCrypt and salt.
- [x] Configure `BCryptPasswordEncoder` in Spring.
- [x] Generate a BCrypt hash in a separate experiment.
- [x] Verify a correct password (`true`).
- [x] Verify a wrong password (`false`).
- [x] Complete the knowledge check (3/3).

## 8. Interview questions and answers

**Q1. Why should we never store raw passwords?**  
If the database is exposed, plaintext passwords can be read directly. Store password hashes instead.

**Q2. What is password hashing?**  
It is a one-way transformation used to store a representation of a password without storing the original password.

**Q3. What is BCrypt?**  
BCrypt is a password-hashing algorithm designed for securely storing passwords. It uses a salt and a configurable computational cost.

**Q4. What is a salt?**  
A salt is random data incorporated into password hashing so that the same password does not always produce the same hash.

**Q5. Why can two BCrypt hashes of the same password differ?**  
BCrypt generates a different salt, so the resulting hashes can differ even when the raw password is identical.

**Q6. How do we verify a password?**  
Use `passwordEncoder.matches(rawPassword, storedPasswordHash)`. It returns `true` when the password matches and `false` otherwise.

**Q7. Can we decrypt a BCrypt hash?**  
No. BCrypt is a one-way password-hashing algorithm and is not designed to be decrypted.

**Q8. What does `@Bean` do in `PasswordConfig`?**  
It registers the returned `PasswordEncoder` instance in the Spring application context so it can be injected into other Spring-managed classes.

---

**Next tracker task:** Month 2, Week 1, Day 6 – Registration tests: test valid registration, duplicate email and invalid inputs.
