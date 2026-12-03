# HabitFlow – Month 1, Week 4, Day 5

**Tracker topic:** Return appropriate HTTP status codes and consistent error responses.

## 1. Learning goals

1. Choose the correct status code for each API operation.
2. Understand `200`, `201`, `204`, `400`, `404` and `500`.
3. Return consistent error responses through the existing global exception handler.
4. Test success and failure responses in Postman.

## 2. What is an HTTP status code?

An HTTP status code is a three-digit number returned by the server to tell the client what happened to its request.

For example:

```http
GET /api/v1/habits
HTTP/1.1 200 OK
Content-Type: application/json
```

| Range | Meaning | Example |
|---|---|---|
| 1xx | Informational | 100 Continue |
| 2xx | Success | 200 OK |
| 3xx | Redirection | 301 Moved Permanently |
| 4xx | Client error | 400 Bad Request |
| 5xx | Server error | 500 Internal Server Error |

For HabitFlow, focus mainly on the 2xx, 4xx and 5xx groups.

## 3. Important status codes

| Status | Name | When to use it |
|---|---|---|
| `200` | OK | Request succeeded and a response body is returned |
| `201` | Created | A new habit was successfully created |
| `204` | No Content | Request succeeded without a response body |
| `400` | Bad Request | Request data is invalid |
| `401` | Unauthorized | Authentication is missing or invalid |
| `403` | Forbidden | User is authenticated but lacks permission |
| `404` | Not Found | Requested resource does not exist |
| `405` | Method Not Allowed | HTTP method is not supported for that endpoint |
| `415` | Unsupported Media Type | Request uses an unsupported content type |
| `500` | Internal Server Error | Unexpected server-side failure |

### Important differences

- **200 vs 201:** `200 OK` means the request succeeded. `201 Created` means it successfully created a resource.
- **200 vs 204:** `200 OK` can contain a response body. `204 No Content` must not contain a response body.
- **401 vs 403:** `401` means authentication is missing or invalid. `403` means the user is authenticated but lacks permission.
- **400 vs 404:** `400` means the request is invalid. `404` means the requested resource cannot be found.

## 4. Status codes for HabitFlow CRUD APIs

Use this response convention for the current HabitFlow CRUD endpoints:

| Operation | Endpoint | Success status |
|---|---|---|
| Create habit | `POST /api/v1/habits` | `201 Created` |
| Get all habits | `GET /api/v1/habits` | `200 OK` |
| Get one habit | `GET /api/v1/habits/{id}` | `200 OK` |
| Update habit | `PUT /api/v1/habits/{id}` | `200 OK` |
| Delete habit | `DELETE /api/v1/habits/{id}` | `204 No Content` |

For failures:
- Invalid request data → `400 Bad Request`
- Habit ID does not exist → `404 Not Found`
- Unexpected server failure → `500 Internal Server Error`

An API can use `204` for a successful update if it intentionally returns no body. Keep one convention consistently across your project.

## 5. Return 201 Created when creating a habit

If your controller currently returns:

```java
return ResponseEntity.ok(habitResponse);
```

that returns `200 OK`. For successful creation, use `201 Created`.

```java
@PostMapping
public ResponseEntity<HabitResponse> createHabit(
        @Valid @RequestBody HabitRequest request) {

    HabitResponse response = habitService.createHabit(request);

    URI location = URI.create("/api/v1/habits/" + response.getId());

    return ResponseEntity
            .created(location)
            .body(response);
}
```

Required import:

```java
import java.net.URI;
```

Explanation:
- `@PostMapping` handles POST requests.
- `@Valid` triggers validation of the request DTO.
- `@RequestBody` converts incoming JSON into a Java object.
- `habitService.createHabit(request)` creates the habit.
- `URI.create(...)` builds the URL of the newly created habit.
- `ResponseEntity.created(location)` returns `201 Created` and sets the `Location` header.
- `.body(response)` adds the created habit's response DTO.

**Important:** This example assumes `HabitResponse` has an ID getter named `getId()`. Use the actual getter and service method in your project.

## 6. Return 200 OK when retrieving a habit

```java
@GetMapping("/{id}")
public ResponseEntity<HabitResponse> getHabitById(
        @PathVariable Long id) {

    HabitResponse response = habitService.getHabitById(id);

    return ResponseEntity.ok(response);
}
```

If the habit does not exist, the service should throw the `HabitNotFoundException` created in Day 3. The Day 4 global exception handler should convert it into `404 Not Found`.

## 7. Return 200 OK when updating a habit

If the PUT endpoint returns the updated habit in the response body, use `200 OK`.

```java
@PutMapping("/{id}")
public ResponseEntity<HabitResponse> updateHabit(
        @PathVariable Long id,
        @Valid @RequestBody HabitRequest request) {

    HabitResponse response = habitService.updateHabit(id, request);

    return ResponseEntity.ok(response);
}
```

If the habit does not exist, let the service throw `HabitNotFoundException`. Do not return `200 OK` for a failed update.

## 8. Return 204 No Content when deleting a habit

When deletion succeeds and no response body is needed:

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteHabit(@PathVariable Long id) {

    habitService.deleteHabit(id);

    return ResponseEntity.noContent().build();
}
```

`Void` indicates that this endpoint does not return a response body. `noContent()` creates a `204 No Content` response.

If the habit does not exist, let the service throw `HabitNotFoundException`, which the global handler converts into `404 Not Found`.

## 9. Keep error responses consistent

Different error formats make frontend development harder. For example, avoid returning a different JSON structure for each error.

Continue using the Day 4 `ApiErrorResponse` record:

```java
public record ApiErrorResponse(
        String message,
        int status
) {
}
```

Example missing-habit response:

```json
{
  "message": "Habit not found with id: 100",
  "status": 404
}
```

Example validation response:

```json
{
  "message": "Habit name must not be blank",
  "status": 400
}
```

The message can differ, but the response structure stays the same.

## 10. Review the global exception handler

A simplified example:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HabitNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleHabitNotFound(
            HabitNotFoundException ex) {

        ApiErrorResponse error = new ApiErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request");

        ApiErrorResponse error = new ApiErrorResponse(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .badRequest()
                .body(error);
    }
}
```

Imports:

```java
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
```

Understand:
- `@RestControllerAdvice` centralizes exception handling.
- `@ExceptionHandler` maps a particular exception to a handler method.
- `HttpStatus.NOT_FOUND` represents `404`.
- `HttpStatus.BAD_REQUEST` represents `400`.
- `ResponseEntity` controls the status and response body.

Do not create another `ApiErrorResponse` or another global handler if you already have them. Review and improve your existing Day 4 code instead.

## 11. Do not expose internal server errors

Do not return Java stack traces or raw database exception details to the client.

A safe client-facing response could be:

```json
{
  "message": "An unexpected error occurred",
  "status": 500
}
```

Record the actual exception details in server-side logs for debugging. Do not expose passwords, tokens, SQL details or stack traces in API responses.

## 12. Practical assignment – Postman

Start the HabitFlow Spring Boot application and test:

| Test | Request | Expected status |
|---|---|---|
| Create a valid habit | POST `/api/v1/habits` | `201` |
| Get all habits | GET `/api/v1/habits` | `200` |
| Get an existing habit | GET `/api/v1/habits/1` | `200` |
| Get a missing habit | GET `/api/v1/habits/99999` | `404` |
| Update an existing habit | PUT `/api/v1/habits/1` | `200` |
| Send invalid habit data | POST `/api/v1/habits` | `400` |
| Delete an existing habit | DELETE `/api/v1/habits/1` | `204` |
| Delete a missing habit | DELETE `/api/v1/habits/99999` | `404` |

For each request, inspect:
1. HTTP status code.
2. Response body.
3. Response headers.
4. Whether the response matches your API convention.

For the `204` response, confirm that there is no response body.

## 13. Knowledge check

Try answering before looking at the answers.

**Q1. Which status code should normally be returned after successfully creating a habit?**

A. 200  
B. 201  
C. 400  
D. 404

**Q2. Which status code means the request succeeded without a response body?**

A. 200  
B. 201  
C. 204  
D. 500

**Q3. A user requests habit ID 100, but it does not exist. Which status code is appropriate?**

A. 200  
B. 201  
C. 400  
D. 404

**Q4. What is the purpose of a consistent error response DTO?**

A. To connect to MySQL  
B. To provide a predictable error structure  
C. To create Java objects automatically  
D. To authenticate users

**Q5. Should a server return a Java stack trace to the frontend?**

A. Yes, always  
B. Only for GET  
C. No, keep internal details in server logs  
D. Only for POST

**Q6. What does the `Location` header commonly indicate after a resource is created?**

A. The database password  
B. The URL of the created resource  
C. The server's Java version  
D. The request body size

### Answer key

| Question | Answer | Explanation |
|---|---|---|
| Q1 | B | `201 Created` indicates successful resource creation. |
| Q2 | C | `204 No Content` means success without a response body. |
| Q3 | D | `404 Not Found` indicates the resource does not exist. |
| Q4 | B | A consistent DTO gives clients a predictable structure. |
| Q5 | C | Stack traces can expose sensitive internal details. |
| Q6 | B | The Location header identifies the created resource's URL. |

## 14. Completion checklist

Do not mark the tracker task complete until you have performed and tested the work.

- [ ] I understand the important HTTP status codes.
- [ ] I understand the difference between 200, 201 and 204.
- [ ] I understand the difference between 400 and 404.
- [ ] I understand the difference between 401 and 403.
- [ ] My POST endpoint returns 201 when a habit is created.
- [ ] My GET endpoints return 200 when successful.
- [ ] My PUT endpoint returns 200 when successful.
- [ ] My DELETE endpoint returns 204 without a response body.
- [ ] Missing habits return 404.
- [ ] Validation errors return 400.
- [ ] My error responses use a consistent DTO.
- [ ] I tested the responses in Postman.
- [ ] I reviewed the quiz and interview questions.

## 15. Save your notes in Git

Save this lesson in your existing repository's notes branch:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-5.md
```

```bash
git switch Main_Notes_Branch
git add learning-notes/Month-1/Week-4/Day-5.md
git commit -m "Add HabitFlow Week 4 Day 5 HTTP response standards"
git push origin Main_Notes_Branch
```

Keep application code in `Main_Code_Branch` and lesson notes in `Main_Notes_Branch`. They are two branches of the same repository.

## 16. Interview questions and answers

**1. What is an HTTP status code?**

An HTTP status code is a three-digit code returned by a server to indicate the result of an HTTP request.

**2. What is the difference between 200 and 201?**

`200 OK` indicates that a request succeeded. `201 Created` indicates that a request successfully created a new resource.

**3. What is the difference between 200 and 204?**

`200 OK` can return a response body, whereas `204 No Content` indicates success without a response body.

**4. Why is 201 Created suitable for a POST request?**

Because POST is commonly used to create resources. When creation succeeds, `201 Created` communicates that a new resource was created.

**5. Why do we use ResponseEntity in Spring Boot?**

`ResponseEntity` allows us to control the HTTP status code, response headers and response body.

**6. What is the purpose of the Location header?**

It identifies the URL of a newly created resource, commonly returned with `201 Created`.

**7. What is the difference between 400 and 404?**

`400 Bad Request` indicates that the request is invalid. `404 Not Found` indicates that the requested resource does not exist.

**8. What is the difference between 401 and 403?**

`401 Unauthorized` indicates missing or invalid authentication. `403 Forbidden` indicates that the user is authenticated but does not have permission.

**9. Why should API error responses be consistent?**

A consistent structure makes it easier for frontend applications and other API clients to process errors predictably.

**10. Why should we not expose stack traces in API responses?**

Stack traces can reveal internal implementation details and sensitive information. They should be recorded in server-side logs instead.

**11. What is the purpose of @RestControllerAdvice?**

It provides centralized handling of exceptions across REST controllers.

**12. What happens when a requested Habit ID does not exist?**

The service can throw `HabitNotFoundException`. The global exception handler catches it and returns `404 Not Found` with the standard error response.

## 17. Key takeaways

- Use status codes to communicate the actual outcome of an API request.
- Use `201 Created` when a resource is successfully created.
- Use `204 No Content` when an operation succeeds without returning a body.
- Use `400` for invalid input and `404` for missing resources.
- Keep error response structures consistent.
- Never expose internal stack traces to API clients.
- Test both successful and failed requests in Postman.

## 18. Next scheduled topic – Week 4, Day 6

**Write initial JUnit 5 tests for the Habit service.**
