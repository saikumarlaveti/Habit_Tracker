# HabitFlow – Month 1, Week 4, Day 1
## Learn Jakarta Bean Validation and `@Valid`

**Tracker area:** Validation  
**Exact tracker task:** Learn Jakarta Bean Validation and `@Valid`

> Scope boundary: Today is about understanding Jakarta Bean Validation and `@Valid`. Adding `@NotBlank`, `@Size` and other constraints to HabitFlow request DTOs is the separate Week 4 Day 2 task.

## 1. Learning objectives

By the end of this lesson, you should be able to:
- Explain why API request validation is important.
- Explain Jakarta Bean Validation.
- Recognize common constraint annotations.
- Explain what `@Valid` does.
- Understand how Spring Boot validates a request DTO.
- Distinguish `@Valid` from constraint annotations.

## 2. What is validation?

Imagine a user sends this request to create a habit:

```json
{
  "name": "",
  "description": "Read books daily"
}
```

The habit name is empty. Should the application accept it? A meaningful habit name is normally required, so the application should reject the request rather than persist invalid data.

**Validation** means checking whether incoming data satisfies rules required by the application. It helps protect data quality and gives API clients useful feedback.

Examples of possible rules:

| Field | Possible rule |
|---|---|
| Habit name | Must not be blank |
| Description | Must not exceed a specified length |
| Email | Must have a valid email format |
| Age | Must be within an allowed range |

## 3. What is Jakarta Bean Validation?

Jakarta Bean Validation is a Java standard for defining and executing validation rules on Java objects. It provides standard constraint annotations and a consistent validation API. A validation provider performs the actual validation, and Spring Boot integrates with this ecosystem.

### Common constraint annotations

| Annotation | Purpose |
|---|---|
| `@NotNull` | The value must not be `null`. |
| `@NotBlank` | A character sequence must not be `null` and must contain at least one non-whitespace character. |
| `@NotEmpty` | A string, collection, map or array must not be `null` or empty. |
| `@Size` | Checks size or length against configured minimum and maximum values. |
| `@Email` | Checks whether a character sequence is a valid email address according to the provider's constraint rules. |
| `@Min` | Checks that a numeric value is greater than or equal to a specified minimum. |
| `@Max` | Checks that a numeric value is less than or equal to a specified maximum. |

Important distinctions:
- `@NotNull` permits an empty string but rejects `null`.
- `@NotEmpty` rejects `null` and empty strings, but a string containing only spaces is not empty.
- `@NotBlank` rejects `null`, empty strings and whitespace-only strings.

We will add suitable constraints to HabitFlow in Day 2.

## 4. What is `@Valid`?

`@Valid` tells the validation system to validate an object according to the constraints declared on that object.

Example controller method:

```java
@PostMapping
public ResponseEntity<HabitResponse> createHabit(
        @Valid @RequestBody HabitRequest request) {

    HabitResponse response = habitService.createHabit(request);

    return ResponseEntity.ok(response);
}
```

- `@PostMapping` maps an HTTP POST request.
- `@RequestBody` converts incoming JSON into a Java object.
- `@Valid` requests validation of that Java object.
- `HabitRequest` holds the incoming habit data.

**Important:** `@Valid` does not define validation rules itself. It activates validation of constraints declared on the object. If the DTO has no constraints, there are no field rules for it to enforce.

## 5. How validation works in Spring Boot

```text
Postman sends JSON
       |
       v
Spring receives HTTP request
       |
       v
@RequestBody converts JSON
into HabitRequest object
       |
       v
@Valid requests object validation
       |
       v
Constraint annotations are evaluated
       |
       +-----------------------------+
       |                             |
       v                             v
Validation succeeds           Validation fails
       |                             |
       v                             v
Controller continues           Spring raises a
to Service layer                validation exception
```

When validation succeeds, the controller method can continue to the Service layer. When request-body validation fails, Spring MVC normally raises a method-argument validation exception and returns a client-error response. Later in Week 4, we will study how to customize consistent error responses.

## 6. What dependency enables validation?

In a Spring Boot Maven project, validation support is commonly added using the Spring Boot validation starter. Check whether this dependency is already present in `pom.xml`. If it is absent, add it inside `<dependencies>`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Use the version managed by your Spring Boot parent or dependency management. Avoid adding an unrelated version unless your project deliberately manages dependency versions itself.

The standard annotation package uses the `jakarta.validation` namespace:

```java
import jakarta.validation.Valid;
```

Constraint annotations use the same namespace:

```java
import jakarta.validation.constraints.NotBlank;
```

Today, focus on the dependency and concepts. Do not add field constraints to `HabitRequest` until Day 2.

## 7. Request DTO and validation responsibilities

Your HabitFlow request DTO receives client input, for example `name` and `description`.

| Component | Responsibility |
|---|---|
| Request DTO | Holds incoming client data. |
| Constraint annotations | Declare which values are acceptable. |
| `@Valid` | Requests validation of the DTO at the controller boundary. |
| Controller | Receives the request and delegates when valid. |
| Service | Performs application/business logic. |
| Repository | Performs persistence operations. |

Request validation is not a replacement for business rules. Some rules depend on existing data or application state and belong in the Service layer.

## 8. `@Valid` and `@Validated` – introductory difference

- `jakarta.validation.Valid` is the standard Jakarta annotation used to request cascading validation of an object, commonly a request DTO.
- `org.springframework.validation.annotation.Validated` is a Spring annotation that also supports validation groups and can be used at class or method level in supported Spring validation scenarios.

For basic HabitFlow request-body validation, focus on `@Valid`. We do not need validation groups or advanced method validation today.

## 9. Practical assignment

Today's work is focused on understanding and preparing validation support—not adding the field constraints planned for Day 2.

- [ ] Find your existing `HabitRequest` class.
- [ ] Identify the fields that receive client input.
- [ ] Find your existing POST controller method.
- [ ] Understand where `@RequestBody` is used.
- [ ] Check whether `spring-boot-starter-validation` is present in `pom.xml`.
- [ ] If absent, add the starter dependency and reload Maven.
- [ ] Understand the import `jakarta.validation.Valid`.
- [ ] Explain in your own words what `@Valid` does and why it needs constraints on the DTO to enforce field rules.

Do not add `@NotBlank`, `@Size` or other constraints to the actual `HabitRequest` yet. That is the next tracker task.

## 10. Knowledge check

Try to answer before looking at the answer key.

1. What is validation?
   - A. Saving a record to the database
   - B. Checking whether input satisfies defined rules
   - C. Starting the web server
   - D. Creating a repository

2. What is Jakarta Bean Validation?
   - A. A database
   - B. A Java standard for defining and executing object validation
   - C. A web browser
   - D. A Maven lifecycle phase

3. Which annotation rejects a string that is null, empty or only whitespace?
   - A. `@NotNull`
   - B. `@Size`
   - C. `@NotBlank`
   - D. `@Max`

4. What does `@Valid` do?
   - A. Creates a database table
   - B. Automatically defines every validation rule
   - C. Requests validation of an object according to its declared constraints
   - D. Deletes invalid records

5. Which dependency provides Spring Boot validation integration?
   - A. `spring-boot-starter-web`
   - B. `spring-boot-starter-validation`
   - C. `spring-boot-starter-test`
   - D. `spring-boot-starter-data-jpa`

6. What happens if a DTO has `@Valid` at the controller parameter but no constraints on its fields?
   - A. Every field is automatically required
   - B. The database rejects every request
   - C. There are no field constraints for `@Valid` to enforce
   - D. Spring deletes the DTO

### Answer key

1. B — Validation checks whether input satisfies defined rules.
2. B — Jakarta Bean Validation is a Java standard for object validation.
3. C — `@NotBlank` rejects null, empty and whitespace-only character sequences.
4. C — `@Valid` requests validation according to the constraints declared on the object.
5. B — `spring-boot-starter-validation` supplies Spring Boot validation support.
6. C — `@Valid` does not invent field constraints; it triggers evaluation of declared constraints.

## 11. Interview questions and answers

### 1. What is validation in Spring Boot?
Validation checks incoming data against defined rules before the application processes or persists it.

### 2. What is Jakarta Bean Validation?
It is a Java standard for declaring and executing validation constraints on objects.

### 3. What is the purpose of `@Valid`?
It requests validation of an object according to the constraints declared on that object.

### 4. Does `@Valid` define validation rules?
No. Constraint annotations such as `@NotBlank` and `@Size` define rules. `@Valid` triggers their evaluation for the validated object.

### 5. What is the purpose of `spring-boot-starter-validation`?
It adds the validation dependencies and Spring Boot integration needed to validate application objects.

### 6. What is the difference between `@NotNull` and `@NotBlank`?
`@NotNull` only rejects null. `@NotBlank` rejects null, empty strings and strings containing only whitespace.

### 7. What is the difference between `@NotEmpty` and `@NotBlank`?
`@NotEmpty` rejects null and empty values. `@NotBlank` additionally rejects strings containing only whitespace.

### 8. Where is `@Valid` commonly used in a REST API?
It is commonly placed on a controller method parameter alongside `@RequestBody` to validate the incoming DTO.

### 9. What happens when request-body validation fails?
Spring MVC normally raises a method-argument validation exception and returns a client-error response. An application can customize the error response.

### 10. Is validation the same as business logic?
No. Validation checks defined input constraints. Business logic enforces application rules that may depend on domain behaviour or existing application state.

## 12. Git and documentation

After completing today's dependency check and study:
- Application code and `pom.xml`: `Main_Code_Branch`.
- This Markdown lesson: `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-1.md
```

Both branches belong to the same Git repository.

## 13. Completion checklist

Do not mark the tracker row complete until you have done the practical work.

- [ ] I understand why API validation is needed.
- [ ] I understand Jakarta Bean Validation.
- [ ] I can explain `@NotNull`, `@NotBlank`, `@NotEmpty` and `@Size`.
- [ ] I understand what `@Valid` does.
- [ ] I understand that `@Valid` does not define constraints itself.
- [ ] I checked the validation starter dependency in `pom.xml`.
- [ ] I can explain where validation occurs in the request flow.
- [ ] I reviewed the quiz and interview questions.

## 14. Next scheduled tracker topic

**Month 1 – Week 4 – Day 2**

Exact tracker task: **Add `@NotBlank`, `@Size` and other suitable constraints to habit requests.**

In Day 2, we will apply suitable constraints to your actual HabitFlow request DTO and test valid and invalid input.
