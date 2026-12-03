# HabitFlow – Month 1, Week 4, Day 7
## Test CRUD and Invalid-Input Scenarios, Document Learnings, and Push to GitHub

---

## 1. Day 7 objectives

The purpose of Day 7 is to review the HabitService tests created on Day 6, add validation tests for the HabitRequest DTO, verify the API behaviour using Postman, document the work, and prepare the code and notes for GitHub.

By the end of this day, you should understand:

1. How to test service-layer CRUD behaviour with JUnit 5 and Mockito.
2. How to test Jakarta Bean Validation annotations directly.
3. The difference between DTO validation tests and API testing through Postman.
4. How to review and organize application code and learning notes in the correct Git branches.

## 2. Review of HabitRequest validation rules

The current `HabitRequest` class contains these validation rules:

```java
package com.habitflow.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitRequest {

    @NotBlank(message = "Habit name is required")
    @Size(max = 100, message = "Habit name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    public HabitRequest() {
    }

    public HabitRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
```

### 2.1 Habit name

`@NotBlank` means the name must not be `null`, empty, or made only of whitespace.

`@Size(max = 100)` means the name must not contain more than 100 characters.

| Input | Expected validation |
|---|---|
| `null` | Invalid because of `@NotBlank` |
| `""` | Invalid because of `@NotBlank` |
| `"   "` | Invalid because of `@NotBlank` |
| `"Reading"` | Valid for these constraints |
| More than 100 characters | Invalid because of `@Size` |

### 2.2 Habit description

`@Size(max = 500)` limits the description to 500 characters.

There is no `@NotBlank` annotation on `description`, so this field is not required by the current DTO validation rules. A null or empty description is allowed by `@Size`; a value longer than 500 characters is invalid.

## 3. Direct DTO validation tests with JUnit 5

These tests validate the annotations on `HabitRequest` directly. They do not call the controller or connect to MySQL.

Create `HabitRequestTest.java` under the test source folder, using the matching package:

`src/test/java/com/habitflow/DTO/Request/HabitRequestTest.java`

```java
package com.habitflow.DTO.Request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HabitRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldRejectBlankHabitName() {
        HabitRequest request = new HabitRequest("", "Read Java");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldRejectHabitNameExceeding100Characters() {
        HabitRequest request = new HabitRequest("A".repeat(101), "Read Java");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldAcceptValidHabitRequest() {
        HabitRequest request = new HabitRequest(
                "Reading",
                "Read Java for 30 minutes"
        );

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectDescriptionExceeding500Characters() {
        HabitRequest request = new HabitRequest(
                "Reading",
                "A".repeat(501)
        );

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }
}
```

### 3.1 Understand the validation test setup

- `Validation.buildDefaultValidatorFactory()` creates a validation factory.
- `factory.getValidator()` obtains a `Validator`.
- `validator.validate(request)` checks the constraints on the object and returns a set of constraint violations.
- `violations.isEmpty()` is `true` when no validation errors are found.
- `@BeforeAll` runs the setup once before the test methods.
- `@AfterAll` closes the factory once after all test methods finish.

The test requires a Jakarta Bean Validation provider at runtime. In a Spring Boot application this is commonly supplied by the validation starter. If the runtime reports that no provider is available, inspect the project's Maven dependencies.

### 3.2 What each test verifies

| Test method | Purpose |
|---|---|
| `shouldRejectBlankHabitName` | An empty habit name is rejected |
| `shouldRejectHabitNameExceeding100Characters` | A name of 101 characters is rejected |
| `shouldAcceptValidHabitRequest` | A valid name and description are accepted |
| `shouldRejectDescriptionExceeding500Characters` | A description of 501 characters is rejected |

The tests above check whether violations exist. An optional improvement is to assert the exact message and property path, rather than checking only that the violation set is non-empty.

For example, for the blank-name test:

```java
assertTrue(violations.stream()
        .anyMatch(violation ->
                violation.getMessage().equals("Habit name is required")
        ));
```

For the maximum-length name test, the expected message is:

```text
Habit name must not exceed 100 characters
```

For the description test, the expected message is:

```text
Description must not exceed 500 characters
```

## 4. Run the tests

### 4.1 Run only HabitRequestTest with Maven

Open the IntelliJ terminal at the project root and run:

```powershell
.\mvnw.cmd -Dtest=HabitRequestTest test
```

This command asks Maven to run only the `HabitRequestTest` class.

### 4.2 Run all tests

```powershell
.\mvnw.cmd test
```

This runs the project's test suite, including `HabitServiceTest` and `HabitRequestTest`, provided they are located and configured as test classes.

A successful Maven run ends with `BUILD SUCCESS`. Review the test summary for the number of tests, failures, errors, and skipped tests.

## 5. Service unit tests versus DTO validation tests

These test types have different responsibilities.

| Test type | What it checks | Uses actual MySQL? |
|---|---|---|
| `HabitServiceTest` with Mockito | Service logic and repository interactions | No; repository is mocked |
| `HabitRequestTest` | Validation annotations on the request DTO | No |
| API testing with Postman | The HTTP endpoint and the application behaviour visible through the API | Depends on the running application's configuration; in the user's API test, the application was exercised through Postman |

A passing DTO validation test alone does not prove that the controller applies validation to incoming HTTP requests. The controller must be configured to trigger validation, typically by using `@Valid` on the request body parameter. The API response should then be checked through Postman.

## 6. Postman API testing

The user also tested the validation behaviour through Postman.

When testing a request endpoint, useful cases to check include:

| Scenario | Example input | Expected behaviour |
|---|---|---|
| Valid request | A non-blank name within 100 characters | Request is accepted |
| Missing or blank name | Empty or whitespace-only `name` | Validation error |
| Name too long | More than 100 characters | Validation error |
| Description too long | More than 500 characters | Validation error |

For each Postman test, inspect:

1. The HTTP status code.
2. The response body.
3. Whether the validation message is understandable.
4. Whether invalid input is rejected rather than saved.

The exact status code and response-body structure depend on the project's controller and exception-handler implementation. Confirm them against the actual API response; do not assume a particular JSON shape without checking the project.

## 7. Day 6 service test coverage reviewed on Day 7

The `HabitServiceTest` class had eight passing tests:

| Service operation | Scenarios |
|---|---|
| Create | Successful creation |
| Read by ID | Existing ID; missing ID |
| Read all | Returns all habits |
| Update | Successful update; missing ID |
| Delete | Successful deletion; missing ID |

These are isolated service unit tests using Mockito. They verify service behaviour and interactions with a mocked repository; they do not prove that MySQL persistence works.

## 8. Git workflow for HabitFlow

The repository uses two branches for different types of work:

- `Main_Code_Branch` – application source code and tests.
- `Main_Notes_Branch` – Markdown learning notes and documentation.

They are two branches in the same Git repository.

### 8.1 Application code branch

Switch to `Main_Code_Branch` and review the changed files. The test class `HabitRequestTest.java` belongs with the application's test code.

Example commands:

```bash
git status
git switch Main_Code_Branch
git add src/test/java/com/habitflow/DTO/Request/HabitRequestTest.java
git commit -m "Add HabitRequest validation tests"
git push origin Main_Code_Branch
```

Check the actual file path in your project before using the `git add` command. If you have other intended application changes, review them and stage them deliberately.

### 8.2 Learning notes branch

Switch to `Main_Notes_Branch`, add the Day 7 Markdown lesson, then commit and push it.

Example commands:

```bash
git switch Main_Notes_Branch
git status
git add HabitFlow_Month_1_Week_4_Day_7.md
git commit -m "Add HabitFlow Week 4 Day 7 testing notes"
git push origin Main_Notes_Branch
```

The Markdown filename and location should match the structure you use in your notes branch. Do not stage unrelated files accidentally.

## 9. Day 7 completion checklist

- [x] Review the eight `HabitServiceTest` cases.
- [x] Create four direct `HabitRequest` validation tests.
- [x] Run the four `HabitRequestTest` tests successfully.
- [x] Test validation through Postman.
- [ ] Review exact validation messages and API responses.
- [ ] Commit and push application code to `Main_Code_Branch`.
- [ ] Save this lesson in `Main_Notes_Branch`.
- [ ] Commit and push notes to `Main_Notes_Branch`.

The test results reported during the lesson were eight passing service tests and four passing DTO validation tests. Postman validation testing was also reported as completed. Git commits and pushes have not yet been confirmed.

---

## 10. Interview questions and answers

### 1. What is Jakarta Bean Validation?

Jakarta Bean Validation is a standard for declaring and checking constraints on Java objects. Annotations such as `@NotBlank` and `@Size` express validation rules.

### 2. What is the difference between `@NotNull`, `@NotEmpty`, and `@NotBlank`?

- `@NotNull` rejects only `null`.
- `@NotEmpty` rejects `null` and empty values; for strings, whitespace-only text is not considered empty.
- `@NotBlank` rejects `null`, empty strings, and strings containing only whitespace.

### 3. What does `@Size(max = 100)` do?

It rejects a supported value whose size or length exceeds 100. For a string, this checks its character length.

### 4. Does `@Size(max = 500)` make a description mandatory?

No. `@Size` allows `null`. Add `@NotBlank` or another required-field constraint if the field must be supplied and contain non-whitespace text.

### 5. What does `Validator.validate()` return?

It returns a set of `ConstraintViolation` objects. Each violation describes a constraint that the object failed.

### 6. What is the difference between a DTO validation test and a controller test?

A DTO validation test directly checks the constraints on a Java object. A controller/API test checks that incoming HTTP requests trigger validation and that the application returns the expected HTTP response.

### 7. Why use Mockito in `HabitServiceTest`?

Mockito replaces the repository dependency with a mock so the service can be tested independently of the real database.

### 8. Do unit tests using a mocked repository verify MySQL persistence?

No. They verify service logic and interactions with the mock. Database integration tests are needed to check actual persistence behaviour.

### 9. What does `@Valid` do on a controller request body?

It asks Spring to validate the bound request object using its declared constraints. The controller's exception-handling configuration determines how validation failures are converted into HTTP responses.

### 10. Why should invalid input be tested?

Invalid-input tests help verify that the application rejects data that violates business or data-quality rules instead of accepting it silently.

### 11. What is the purpose of Postman in API testing?

Postman can send HTTP requests to a running application and inspect the status code, headers, and response body. It helps verify behaviour at the API boundary.

### 12. Why are application code and notes maintained on separate Git branches in this project?

The project uses `Main_Code_Branch` for application code and tests, and `Main_Notes_Branch` for learning notes and documentation. This keeps the two kinds of work organized separately within the same repository.

---

## 11. Day 7 key takeaway

Testing HabitFlow at different layers gives different kinds of confidence:

- Service unit tests check service logic using mocked dependencies.
- DTO validation tests check the declared validation constraints.
- Postman API tests check the behaviour exposed through HTTP requests.

Keep these test responsibilities distinct, review the actual response behaviour, and push application code and learning notes to their intended branches only after checking the changes.
