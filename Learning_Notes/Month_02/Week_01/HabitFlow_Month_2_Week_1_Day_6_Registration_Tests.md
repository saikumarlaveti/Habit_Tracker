# HabitFlow – Month 2, Week 1, Day 6
## Registration Tests

**Tracker objective:** Test valid registration, duplicate email and invalid inputs.

**Status:** Completed – all four tests reported passing.

## 1. Testing setup

The test class is `UserServiceTest` in the `com.habitflow` package.

It uses:
- JUnit 5 for test execution.
- Mockito to create mock dependencies.
- `UserRepository` mock to avoid connecting to the real database.
- `PasswordEncoder` mock to verify password encoding behavior.

The test setup creates fresh mocks and a `UserService` before each test:

```java
@BeforeEach
void setUp() {
    userRepository = mock(UserRepository.class);
    passwordEncoder = mock(PasswordEncoder.class);

    userService = new UserService(
            userRepository,
            passwordEncoder
    );
}
```

## 2. Test scenarios and results

### Test 1 – UserService creation

```java
@Test
void testUserServiceCreation() {
    assertNotNull(userService);
}
```

Purpose: Confirm that the service is constructed successfully with its mocked dependencies.

Result: Passed.

### Test 2 – Successful registration

Test method: `registerUser_ShouldRegisterSuccessfully`

The test:
- Creates a `UserRegistrationRequest`.
- Supplies a name, uppercase email, password and timezone.
- Stubs `existsByEmail` to return `false`.
- Stubs the password encoder to return a sample encoded value.
- Stubs repository `save` to return the user with an ID.
- Calls `registerUser`.
- Checks the response ID, name, normalized email and timezone.
- Verifies that password encoding and repository save were called.

Key Mockito examples:

```java
when(userRepository.existsByEmail("rahul@gmail.com"))
        .thenReturn(false);

when(passwordEncoder.encode("Rahul@123"))
        .thenReturn("encoded-password");

when(userRepository.save(any(User.class)))
        .thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
```

Result: Passed.

### Test 3 – Duplicate email

Test method: `registerUser_ShouldThrowException_WhenEmailAlreadyExists`

The test:
- Prepares a registration request.
- Stubs `existsByEmail` to return `true`.
- Checks that `registerUser` throws `IllegalArgumentException`.
- Checks the message `Email is already registered`.
- Verifies that no user is saved.
- Verifies that password encoding is not called.

Important assertions:

```java
assertThrows(
        IllegalArgumentException.class,
        () -> userService.registerUser(request)
);

verify(userRepository, never()).save(any(User.class));
verify(passwordEncoder, never()).encode(anyString());
```

Result: Passed.

### Test 4 – Invalid registration inputs

Test method: `userRegistrationRequest_ShouldRejectInvalidInputs`

This test validates the request DTO directly using Jakarta Bean Validation. It supplies:
- Blank name.
- Invalid email.
- Password shorter than the configured minimum.
- A timezone value.

It builds a `Validator` and checks that violations exist for the `name`, `email` and `password` fields.

Core validation code:

```java
try (ValidatorFactory factory =
             Validation.buildDefaultValidatorFactory()) {

    Validator validator = factory.getValidator();

    Set<ConstraintViolation<UserRegistrationRequest>> violations =
            validator.validate(request);

    assertFalse(violations.isEmpty());

    assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath()
                    .toString().equals("name")));

    assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath()
                    .toString().equals("email")));

    assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath()
                    .toString().equals("password")));
}
```

Result: Passed.

**Important distinction:** This test directly validates the DTO's Jakarta validation annotations. Calling `UserService.registerUser()` directly does not automatically run those annotations; in an HTTP controller, `@Valid` on the request body normally triggers validation.

## 3. Concepts learned

| Concept | Purpose |
|---|---|
| `@Test` | Marks a JUnit test method. |
| `@BeforeEach` | Runs setup before every test. |
| `mock()` | Creates a Mockito mock. |
| `when(...).thenReturn(...)` | Defines a mock's response. |
| `thenAnswer(...)` | Defines a custom response based on the invocation. |
| `verify(...)` | Checks whether a mock method was called. |
| `never()` | Verifies that a method was not called. |
| `assertEquals()` | Compares expected and actual values. |
| `assertThrows()` | Checks that an operation throws the expected exception. |
| `Validator` | Executes Jakarta Bean Validation constraints. |

## 4. Completion checklist

- [x] Create `UserServiceTest`.
- [x] Verify UserService construction.
- [x] Test successful registration.
- [x] Test duplicate email rejection.
- [x] Test invalid registration inputs.
- [x] All four tests passed.

## 5. Interview questions and answers

**Q1. What is unit testing?**  
Unit testing checks a small unit of application logic independently, such as a service method.

**Q2. Why use Mockito?**  
Mockito creates mock dependencies so service logic can be tested without calling real external dependencies such as a database.

**Q3. What does `@BeforeEach` do?**  
It runs a setup method before every test method.

**Q4. What is the Arrange–Act–Assert pattern?**  
Arrange prepares test data and dependencies, Act executes the method, and Assert checks the result.

**Q5. What does `when(...).thenReturn(...)` do?**  
It configures a mock method to return a specified value when called with matching arguments.

**Q6. What does `verify()` do?**  
It checks whether a method on a mock was invoked.

**Q7. What does `never()` mean in Mockito?**  
It verifies that a mock method was not called.

**Q8. What does `assertThrows()` verify?**  
It verifies that executing a piece of code throws the expected exception type.

**Q9. Does calling a service method directly automatically validate `@NotBlank` and `@Email`?**  
No. Jakarta Bean Validation must be invoked, for example through a `Validator` or Spring's `@Valid` request handling.

---

## Week 1 completion

The six tracker topics for Month 2, Week 1 are complete:
1. User model.
2. User-to-habit relationships and foreign keys.
3. User registration request and response DTOs.
4. Registration service with unique email validation.
5. Password hashing and BCrypt.
6. Registration tests.

**Next tracker section:** Month 2, Week 2. Check the tracker before starting its next topic; do not assume or invent the next day's task.
