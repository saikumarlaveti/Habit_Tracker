# HabitFlow – Month 1, Week 4, Day 2
## Add `@NotBlank`, `@Size` and other suitable constraints to habit requests

**Tracker area:** Validation  
**Exact tracker task:** Add `@NotBlank`, `@Size` and other suitable constraints to habit requests

> Scope boundary: Today we add constraints to the HabitFlow request DTO and verify valid and invalid input. Custom exception classes and global exception handling are separate later tasks in Week 4.

## 1. Learning objectives

By the end of this lesson, you should be able to:
- Add validation constraint annotations to `HabitRequest`.
- Explain `@NotBlank` and `@Size`.
- Understand why `@Valid` is required at the controller boundary.
- Validate both POST and PUT request bodies.
- Test valid and invalid input using Postman.
- Understand the difference between a validation failure and a not-found response.

## 2. Why do we need constraints?

Imagine a client sends this POST request:

```json
{
  "name": "",
  "description": "Read books daily"
}
```

The habit name is empty. A meaningful habit name is required, so we should reject this request rather than save it.

Validation constraints let us define rules on DTO fields. Spring can evaluate these rules when the controller receives a request annotated with `@Valid`.

## 3. Understand the important annotations

| Annotation | Purpose | Example |
|---|---|---|
| `@NotBlank` | Rejects null, empty and whitespace-only character sequences | Required habit name |
| `@NotNull` | Rejects null values | Required object value |
| `@NotEmpty` | Rejects null and empty strings or collections | Required collection |
| `@Size` | Checks the size or length against a minimum and/or maximum | Habit description |
| `@Email` | Checks email format | User email |

Important distinctions:
- `@NotNull` does not reject an empty string.
- `@NotEmpty` rejects null and empty values but does not reject a whitespace-only string.
- `@NotBlank` rejects null, empty and whitespace-only character sequences.
- `@Size` checks length/size; it does not make a field required. For example, `@Size(max = 500)` allows `null`.

## 4. Choose initial rules for HabitFlow

For the current HabitFlow request DTO, we will use these starting rules:

| Field | Rule | Reason |
|---|---|---|
| `name` | Required and not blank | A habit needs a meaningful name |
| `name` | Maximum 100 characters | Keep habit names within a reasonable length |
| `description` | Optional | A habit can exist without a description |
| `description` | Maximum 500 characters when supplied | Prevent excessively long descriptions |

These are initial project rules for learning and implementation. They can be adjusted later if the product requirements change.

## 5. Add constraints to `HabitRequest`

Open your existing `HabitRequest` class.

For example, if it contains `name` and `description`, it could look like this:

```java
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class HabitRequest {

    @NotBlank(message = "Habit name is required")
    @Size(max = 100, message = "Habit name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    // Keep your existing constructors, getters and setters
}
```

**Important:** This is an example based on the two fields used in the HabitFlow API lessons. Preserve your actual package declaration, constructors, getters and setters. Do not replace the entire class blindly.

### Understand each annotation

**`@NotBlank`**

```java
@NotBlank(message = "Habit name is required")
private String name;
```

The name must:
- Not be `null`.
- Not be an empty string.
- Not contain only whitespace.

The `message` attribute defines the validation message associated with this constraint.

**`@Size`**

```java
@Size(max = 100, message = "Habit name must not exceed 100 characters")
private String name;
```

The name can contain at most 100 characters.

For the description:

```java
@Size(max = 500, message = "Description must not exceed 500 characters")
private String description;
```

The description can contain up to 500 characters. Because there is no `@NotBlank` or `@NotNull` on this field, it can be omitted or set to `null`.

## 6. Confirm `@Valid` in the Controller

Constraints are declared in the DTO. The controller must request validation of the incoming DTO.

In your POST endpoint, the parameter should include `@Valid`:

```java
@PostMapping
public ResponseEntity<HabitResponse> createHabit(
        @Valid @RequestBody HabitRequest request) {

    HabitResponse response = habitService.createHabit(request);

    return ResponseEntity.ok(response);
}
```

Also check the PUT endpoint:

```java
@PutMapping("/{id}")
public ResponseEntity<HabitResponse> updateHabit(
        @PathVariable Long id,
        @Valid @RequestBody HabitRequest request) {

    // Keep your existing update logic here
}
```

The snippets illustrate where `@Valid` belongs; keep your existing method bodies and return types.

### Why validate both POST and PUT?

- POST creates a new habit, so invalid input should not be saved.
- PUT updates an existing habit, so invalid replacement data should not be applied.

If your controller uses `@RequestBody` without `@Valid`, the DTO constraints will not be automatically triggered by this standard request-body validation mechanism.

## 7. Confirm the validation dependency

Check `pom.xml` for the validation starter added or reviewed in Day 1:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

If it is already present, do not add a duplicate. If you just added it, reload Maven in IntelliJ and rebuild the project.

Use Jakarta imports:

```java
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
```

## 8. How validation works at runtime

```text
Postman sends JSON
       |
       v
@RequestBody converts JSON to HabitRequest
       |
       v
@Valid triggers constraint validation
       |
       v
@NotBlank and @Size are evaluated
       |
       +----------------------------+
       |                            |
       v                            v
All constraints pass          A constraint fails
       |                            |
       v                            v
Controller continues           Spring MVC returns a
to Service layer                client-error response
```

For a request-body validation failure in Spring MVC, the common exception is `MethodArgumentNotValidException`, and the default response is generally HTTP `400 Bad Request`.

We will learn how to create our own consistent error response and handle exceptions in the later Week 4 lessons. Do not create `HabitNotFoundException` or `@RestControllerAdvice` as part of today's task.

## 9. Test using Postman

Use your actual base URL and port. The following examples assume:

```text
http://localhost:8080/api/v1/habits
```

### Test A: Valid POST request

Method: `POST`

Body → raw → JSON:

```json
{
  "name": "Reading",
  "description": "Read 10 pages every day"
}
```

Expected: validation passes and the controller continues to the Service layer. The exact success status depends on your existing POST controller.

### Test B: Blank name

Method: `POST`

```json
{
  "name": "",
  "description": "Read 10 pages every day"
}
```

Expected: `400 Bad Request` because `@NotBlank` fails.

### Test C: Whitespace-only name

```json
{
  "name": "     ",
  "description": "Read 10 pages every day"
}
```

Expected: `400 Bad Request` because a whitespace-only name is blank.

### Test D: Name exceeds 100 characters

Send a name containing more than 100 characters.

Expected: `400 Bad Request` because `@Size(max = 100)` fails.

### Test E: Description exceeds 500 characters

Send a description containing more than 500 characters.

Expected: `400 Bad Request` because `@Size(max = 500)` fails.

### Test F: Optional description omitted

```json
{
  "name": "Exercise"
}
```

Expected: validation passes for the example constraints because the name is nonblank and the optional description is absent. Whether the rest of the request succeeds depends on your existing application logic.

### Test G: Valid PUT request

Use the ID of an existing habit:

```http
PUT http://localhost:8080/api/v1/habits/1
```

Body:

```json
{
  "name": "Exercise Updated",
  "description": "Exercise for 30 minutes"
}
```

Expected: validation passes and the existing update logic runs.

### Test H: Invalid PUT request

Use an existing ID but send a blank name:

```json
{
  "name": "",
  "description": "Exercise for 30 minutes"
}
```

Expected: `400 Bad Request`. The invalid request should not reach the normal update logic.

## 10. Troubleshooting

### Constraints are not being triggered
Check:
- The controller parameter has `@Valid`.
- The constraint annotations are on the DTO fields or properties.
- The validation starter is present.
- The imports use `jakarta.validation` for your Spring Boot project.
- Maven has reloaded successfully.

### `jakarta.validation` imports cannot be resolved
Check that `spring-boot-starter-validation` is present and Maven has downloaded the dependency. Reload Maven and inspect the build output.

### Invalid input returns a successful response
Check that the correct endpoint is being called, that `@Valid` is on the actual request parameter, and that the constraint is on the DTO field being populated from the JSON property.

### Validation returns 400 but the response body is not user-friendly
That is expected with default handling in many configurations. A custom, consistent validation error response belongs to the later exception-handling tasks.

## 11. Practical assignment

- [ ] Open your actual `HabitRequest` class.
- [ ] Add `@NotBlank` to the habit name.
- [ ] Add `@Size(max = 100)` to the habit name.
- [ ] Add `@Size(max = 500)` to the optional description.
- [ ] Preserve existing constructors, getters, setters and package name.
- [ ] Confirm `@Valid` is present on the POST request parameter.
- [ ] Confirm `@Valid` is present on the PUT request parameter.
- [ ] Confirm the validation starter is present in `pom.xml`.
- [ ] Test a valid POST request.
- [ ] Test a blank and whitespace-only name.
- [ ] Test a name longer than 100 characters.
- [ ] Test a description longer than 500 characters.
- [ ] Test a valid PUT and an invalid PUT.
- [ ] Confirm invalid requests do not create or update a habit.

## 12. Knowledge check

1. Which annotation rejects a null, empty or whitespace-only habit name?
   - A. `@Size`
   - B. `@NotBlank`
   - C. `@Max`
   - D. `@Email`

2. What does `@Size(max = 100)` do?
   - A. Makes the field required
   - B. Limits the field length/size to at most 100
   - C. Makes the field unique in MySQL
   - D. Converts the field to an integer

3. Does `@Size(max = 500)` alone reject a null description?
   - A. Yes
   - B. No

4. Where should `@Valid` be placed for a request-body DTO?
   - A. On the database table
   - B. On the controller request parameter alongside `@RequestBody`
   - C. On the repository interface
   - D. On the main application class

5. Which HTTP status is commonly returned for a request-body validation failure?
   - A. 201 Created
   - B. 204 No Content
   - C. 400 Bad Request
   - D. 404 Not Found

6. Why should the PUT endpoint also validate `HabitRequest`?
   - A. Because updates must not accept invalid replacement data
   - B. Because PUT creates a database
   - C. Because PUT does not have a request body
   - D. Because validation only applies to GET

### Answer key

1. B — `@NotBlank` rejects null, empty and whitespace-only character sequences.
2. B — `@Size(max = 100)` limits the length/size to at most 100.
3. B — `@Size` does not reject null by itself.
4. B — Put `@Valid` on the controller parameter receiving the request body.
5. C — Spring MVC commonly returns 400 Bad Request for request-body validation failure.
6. A — PUT must also reject invalid data before the update logic processes it.

## 13. Interview questions and answers

### 1. What is `@NotBlank`?
It is a Jakarta validation constraint for character sequences. It rejects null, empty and whitespace-only values.

### 2. What is `@Size`?
It checks the size or length of a supported value against configured minimum and maximum limits.

### 3. Does `@Size` make a field mandatory?
No. A null value is considered valid by `@Size`. Combine it with `@NotNull` or an appropriate constraint such as `@NotBlank` when the field is required.

### 4. What is the difference between `@NotEmpty` and `@NotBlank`?
`@NotEmpty` rejects null and empty values. `@NotBlank` also rejects strings containing only whitespace.

### 5. Why do we use `@Valid` with `@RequestBody`?
`@Valid` asks Spring MVC to validate the DTO after the JSON body has been converted into the Java object.

### 6. What happens when a request DTO fails validation?
Spring MVC normally raises `MethodArgumentNotValidException` for this request-body validation scenario and returns HTTP 400 by default.

### 7. Why validate both POST and PUT?
Both operations receive client-supplied data. Validation prevents invalid data from being created or applied to an existing resource.

### 8. Can the validation message be customized?
Yes. A constraint annotation supports a `message` attribute, for example `@NotBlank(message = "Habit name is required")`.

### 9. Does validation replace business logic?
No. Constraints validate input properties. Business rules may depend on application state and belong in the appropriate application layer.

### 10. Where should request DTO validation constraints be declared?
Typically on the request DTO fields or properties, with `@Valid` used at the controller boundary to trigger validation.

## 14. Git and documentation

After implementing and testing:
- Keep the DTO and controller code on `Main_Code_Branch`.
- Save this Markdown lesson on `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-2.md
```

Both branches belong to the same Git repository.

## 15. Completion checklist

Do not mark the tracker row complete until you have implemented and verified the constraints.

- [ ] I added `@NotBlank` to the habit name.
- [ ] I added `@Size` to the habit name.
- [ ] I added `@Size` to the optional description.
- [ ] I confirmed `@Valid` is used for POST and PUT.
- [ ] I tested valid input.
- [ ] I tested blank and whitespace-only names.
- [ ] I tested values exceeding the configured lengths.
- [ ] I confirmed invalid input does not reach normal create/update processing.
- [ ] I reviewed the quiz and interview questions.

## 16. Next scheduled tracker topic

**Month 1 – Week 4 – Day 3**

Exact tracker task: **Create a custom `HabitNotFoundException`.**

That lesson will focus on representing the case where a requested habit ID does not exist. We will keep it separate from today's request validation work.
