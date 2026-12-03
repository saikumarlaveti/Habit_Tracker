# HabitFlow – Month 1, Week 4, Day 4
## Implement global exception handling using `@RestControllerAdvice`

**Tracker area:** Exception handling  
**Exact tracker task:** Implement global exception handling using `@RestControllerAdvice`

> Scope: Today we centralize exception handling. We handle `HabitNotFoundException` as HTTP 404 and request-body validation failures as HTTP 400. Standardizing all API responses is the separate Day 5 task.

## 1. Learning objectives

- Explain global exception handling.
- Understand `@RestControllerAdvice` and `@ExceptionHandler`.
- Create a central exception handler.
- Convert `HabitNotFoundException` into HTTP 404.
- Convert request-body validation failures into HTTP 400.
- Return a consistent JSON error response.

## 2. What is global exception handling?

HabitFlow has multiple REST endpoints. If a client requests a habit ID that does not exist, the application should return a clear response instead of a generic server error.

Example:

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "message": "Habit not found with id: 999",
  "status": 404
}
```

Global exception handling defines this behaviour centrally instead of repeating error-handling code in every controller.

## 3. What is `@RestControllerAdvice`?

`@RestControllerAdvice` is a Spring annotation used to define centralized advice for REST controllers. It combines:
- `@ControllerAdvice`: shared advice across controllers.
- `@ResponseBody`: writes returned values directly into the HTTP response body.

## 4. What is `@ExceptionHandler`?

`@ExceptionHandler` marks a method that handles a particular exception type.

```java
@ExceptionHandler(HabitNotFoundException.class)
```

Spring can use that method when a matching `HabitNotFoundException` is raised.

## 5. Request flow

```text
Client / Postman
       |
       v
Controller -> Service -> Repository
       |
       v
Habit does not exist
       |
       v
HabitNotFoundException is thrown
       |
       v
GlobalExceptionHandler
       |
       v
HTTP 404 + JSON error response
```

The Service reports the application condition by throwing an exception. The advice translates it into an HTTP response.

## 6. Create an error response type

Create `ApiErrorResponse.java` in your exception package:

```java
package com.habitflow.exception;

public record ApiErrorResponse(
        String message,
        int status
) {
}
```

Adjust the package to match your project. A Java record is a concise immutable data carrier. If your project already has an error-response DTO, reuse it rather than creating a duplicate.

## 7. Create the global exception handler

Create `GlobalExceptionHandler.java` in your exception package:

```java
package com.habitflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HabitNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleHabitNotFound(
            HabitNotFoundException exception) {

        ApiErrorResponse error = new ApiErrorResponse(
                exception.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ApiErrorResponse error = new ApiErrorResponse(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }
}
```

Update the package and imports for your actual project. Keep one central advice class rather than duplicating handlers across controllers.

## 8. Understand the not-found handler

- `@ExceptionHandler(HabitNotFoundException.class)` connects the method to the custom exception created on Day 3.
- `exception.getMessage()` retrieves the message passed when the exception was created.
- `HttpStatus.NOT_FOUND.value()` returns numeric status `404`.
- `ResponseEntity.status(...).body(error)` creates the HTTP response with the error object.

## 9. Understand the validation handler

In Day 2, we added constraints such as `@NotBlank` and `@Size` to `HabitRequest`.

For invalid `@Valid @RequestBody` data, Spring MVC commonly raises `MethodArgumentNotValidException`.

The handler:
1. Gets the binding result.
2. Reads field errors.
3. Converts each error into `field: message`.
4. Joins the messages.
5. Returns HTTP 400 with the error response.

Example (exact wording depends on your constraint message):

```json
{
  "message": "name: Habit name is required",
  "status": 400
}
```

This does not replace DTO constraints or `@Valid`. It handles the exception produced when validation fails.

## 10. Check the Service layer

The Service should throw `HabitNotFoundException` when the requested habit does not exist:

```java
public HabitResponse getHabitById(Long id) {

    Habit habit = habitRepository.findById(id)
            .orElseThrow(() ->
                    new HabitNotFoundException(
                            "Habit not found with id: " + id
                    )
            );

    return new HabitResponse(
            habit.getId(),
            habit.getName(),
            habit.getDescription()
    );
}
```

The Controller can then call the Service:

```java
@GetMapping("/{id}")
public ResponseEntity<HabitResponse> getHabitById(
        @PathVariable Long id) {

    HabitResponse response = habitService.getHabitById(id);
    return ResponseEntity.ok(response);
}
```

Apply the same principle to update and delete: if the ID does not exist, the Service throws `HabitNotFoundException`, and the advice returns 404.

**Important:** Your existing method signatures and DTO constructors may differ. Adapt the Service and Controller together; do not paste over working code without checking its types and logic.

## 11. Test with Postman

Use your actual port and base URL. The examples assume `http://localhost:8080/api/v1/habits`.

### Test A: Existing habit

```http
GET /api/v1/habits/1
```

Expected: `200 OK` if habit 1 exists.

### Test B: Nonexistent habit

```http
GET /api/v1/habits/999
```

Expected: `404 Not Found`.

```json
{
  "message": "Habit not found with id: 999",
  "status": 404
}
```

### Test C: Invalid POST request

```http
POST /api/v1/habits
Content-Type: application/json
```

```json
{
  "name": "",
  "description": "Read books daily"
}
```

Expected: `400 Bad Request`, provided the DTO constraint and `@Valid` parameter are in place.

### Test D: Invalid PUT request

Send PUT for an existing ID with a blank name. Expected: `400 Bad Request`, provided the PUT parameter also uses `@Valid`.

### Test E: Nonexistent update or delete

Use a missing ID for PUT or DELETE. If those Service methods throw `HabitNotFoundException`, the handler should return 404.

## 12. Troubleshooting

**Handler is not called**
- Confirm `GlobalExceptionHandler` has `@RestControllerAdvice`.
- Confirm the class is under a package scanned by your Spring Boot application.
- Confirm the exception type matches the `@ExceptionHandler`.
- Confirm the Service actually throws `HabitNotFoundException`.

**Missing habit still returns 500**
- Inspect the console and check which exception was actually raised.
- Ensure the Service throws the custom exception, not an unrelated exception.

**Validation response is unexpected**
- Check `spring-boot-starter-validation`.
- Check DTO constraints and `@Valid`.
- Check the import `org.springframework.web.bind.MethodArgumentNotValidException`.

## 13. Practical assignment

- [ ] Create `ApiErrorResponse` or reuse your existing error DTO.
- [ ] Create `GlobalExceptionHandler`.
- [ ] Add `@RestControllerAdvice`.
- [ ] Handle `HabitNotFoundException` with HTTP 404.
- [ ] Handle `MethodArgumentNotValidException` with HTTP 400.
- [ ] Test GET with a missing ID.
- [ ] Test POST with a blank name.
- [ ] Test PUT with invalid input.
- [ ] Test missing IDs for update/delete if those services throw the custom exception.
- [ ] Confirm the project compiles and the JSON error response is consistent.

## 14. Knowledge check

1. What is the purpose of `@RestControllerAdvice`?
   - A. Create database tables
   - B. Centralize REST controller advice and exception handling
   - C. Map entities to tables
   - D. Start Maven

2. What does `@ExceptionHandler` identify?
   - A. A repository method
   - B. A method that handles a specified exception type
   - C. A SQL query
   - D. A DTO constructor

3. Which status should `HabitNotFoundException` return?
   - A. 200
   - B. 201
   - C. 400
   - D. 404

4. Which exception is commonly raised for invalid `@Valid @RequestBody` data in Spring MVC?
   - A. `NullPointerException`
   - B. `MethodArgumentNotValidException`
   - C. `HabitNotFoundException`
   - D. `IOException`

5. What does `ResponseEntity.status(HttpStatus.NOT_FOUND).body(error)` do?
   - A. Deletes a habit
   - B. Returns a 404 response containing the error object
   - C. Creates a new DTO
   - D. Validates a password

6. Does `@RestControllerAdvice` replace `@NotBlank` and `@Valid`?
   - A. Yes
   - B. No

### Answer key

1. B — It centralizes advice for REST controllers.
2. B — It identifies the method that handles a particular exception type.
3. D — A missing habit is represented by HTTP 404.
4. B — Spring MVC commonly raises `MethodArgumentNotValidException` for invalid request-body validation.
5. B — It returns the selected status and error object.
6. B — Constraints and `@Valid` perform validation; advice handles the resulting exception.

## 15. Interview questions and answers

### 1. What is `@RestControllerAdvice`?
A Spring annotation for centralized advice across REST controllers, including global exception handling.

### 2. What is `@ExceptionHandler`?
It marks a method that handles a specified exception type.

### 3. Why use global exception handling?
It avoids repeating error-response logic in controllers and provides consistent API error responses.

### 4. How do you handle `HabitNotFoundException`?
Use `@ExceptionHandler(HabitNotFoundException.class)` and return a `ResponseEntity` with HTTP 404.

### 5. What is `ResponseEntity`?
It represents an HTTP response, allowing the application to set status, headers and body.

### 6. What is `MethodArgumentNotValidException`?
A Spring MVC exception commonly raised when validation of a request-body argument annotated with `@Valid` fails.

### 7. Difference between 400 and 404?
400 indicates an invalid request. 404 indicates the requested resource was not found.

### 8. Does `@RestControllerAdvice` handle exceptions from multiple controllers?
Yes, by default it provides shared advice across controllers within its configured scope.

### 9. Why return a consistent error DTO?
It gives API clients a predictable response structure.

### 10. Should every exception be converted to 404?
No. The status must match the condition. A missing resource is 404; invalid request data is 400.

## 16. Git and documentation

- Application exception classes and handler: `Main_Code_Branch`.
- This Markdown lesson: `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-4.md
```

Both branches belong to the same Git repository.

## 17. Completion checklist

- [ ] I understand `@RestControllerAdvice`.
- [ ] I understand `@ExceptionHandler`.
- [ ] I created or reused a consistent API error response DTO.
- [ ] I handled `HabitNotFoundException` with HTTP 404.
- [ ] I handled request-body validation errors with HTTP 400.
- [ ] I tested a missing habit ID.
- [ ] I tested invalid POST and PUT requests.
- [ ] I verified the JSON error responses.
- [ ] My project compiles.
- [ ] I reviewed the quiz and interview questions.

Do not mark the tracker row complete until the practical work is implemented and tested.

## 18. Next scheduled tracker topic

**Month 1 – Week 4 – Day 5**

Exact tracker task: **Return appropriate HTTP status codes and consistent error responses.**

That lesson will focus on reviewing and standardizing API success and error responses across HabitFlow. Today's work is the central exception-handling foundation.
