# HabitFlow – Month 1, Week 3, Day 5
## Implement GET `/api/v1/habits` and GET `/api/v1/habits/{id}`

### Today's exact tracker objective

**Area:** Read APIs  
**Task / Learning Topic:** Implement `GET /api/v1/habits` and `GET /api/v1/habits/{id}`.

Today we implement two read endpoints:
1. Retrieve all habits.
2. Retrieve one habit by its ID.

**Not in scope today:** PUT, DELETE, complete CRUD testing, custom `HabitNotFoundException`, validation and global exception handling. Those are separate tracker topics.

Examples assume your base package is `com.habitflow.backend` and your Habit entity has `id`, `name` and `description`. Adapt examples to your actual project and reuse existing classes; do not create duplicates.

---

## 1. What are we building?

Suppose the database contains:

| ID | Name | Description |
|---:|---|---|
| 1 | Read Java | Read Java for 30 minutes |
| 2 | Exercise | Exercise for 20 minutes |
| 3 | Learn SQL | Practice SQL daily |

We need these APIs:

| Method and endpoint | Purpose |
|---|---|
| `GET /api/v1/habits` | Retrieve all habits |
| `GET /api/v1/habits/1` | Retrieve the habit with ID 1 |

The collection endpoint returns a JSON array. The single-resource endpoint returns one JSON object if the ID exists.

## 2. Request flow

```text
Client / Postman
       |
       | GET request
       v
HabitController
       |
       v
HabitService
       |
       v
HabitRepository
       |
       v
MySQL database
       |
       | Matching row(s)
       v
HabitService
       |
       | Entity -> Response DTO
       v
HabitController
       |
       v
Client / Postman
```

The Controller handles HTTP concerns, the Service coordinates the use case, the Repository retrieves entities, and the Service maps those entities to Response DTOs.

## 3. Step 1 – Understand repository methods

Reuse your existing repository:

```java
public interface HabitRepository
        extends JpaRepository<Habit, Long> {
}
```

`JpaRepository` provides the methods required today.

### `findAll()`

```java
List<Habit> habits = habitRepository.findAll();
```

Retrieves all Habit entities and returns them as a list.

### `findById(id)`

```java
Optional<Habit> habit = habitRepository.findById(1L);
```

Retrieves the Habit with the specified primary key. It returns an `Optional<Habit>` because the record may not exist.

- If ID 1 exists, the Optional contains the Habit.
- If ID 999 does not exist, the result is `Optional.empty()`.

Optional makes the absence of a result explicit and helps avoid unsafe null handling.

## 4. Step 2 – Reuse `HabitResponse`

Reuse the Response DTO created on Day 3. A minimal example is:

```java
public class HabitResponse {

    private Long id;
    private String name;
    private String description;

    public HabitResponse() {
    }

    public HabitResponse(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
```

Do not create another `HabitResponse` class if you already have one.

## 5. Step 3 – Implement the Service methods

Open your existing `HabitService.java`. Keep the constructor and `createHabit()` method from Day 4. Add these imports:

```java
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
```

### A. Retrieve all habits

```java
public List<HabitResponse> getAllHabits() {

    List<Habit> habits = habitRepository.findAll();

    return habits.stream()
            .map(habit -> new HabitResponse(
                    habit.getId(),
                    habit.getName(),
                    habit.getDescription()
            ))
            .collect(Collectors.toList());
}
```

Understand the code:

1. `habitRepository.findAll()` retrieves the Habit entities.
2. `habits.stream()` creates a stream from the list.
3. `map()` converts each Habit entity into a `HabitResponse`.
4. `collect(Collectors.toList())` collects the mapped objects into a list.

The data transformation is:

```text
List<Habit>
    |
    | stream()
    v
Stream<Habit>
    |
    | map(entity -> response DTO)
    v
Stream<HabitResponse>
    |
    | collect(toList())
    v
List<HabitResponse>
```

### B. Retrieve one habit by ID

```java
public Optional<HabitResponse> getHabitById(Long id) {

    return habitRepository.findById(id)
            .map(habit -> new HabitResponse(
                    habit.getId(),
                    habit.getName(),
                    habit.getDescription()
            ));
}
```

Understand the steps:

- `findById(id)` searches for the record.
- If present, `Optional.map()` converts the entity into a Response DTO.
- If absent, the result remains `Optional.empty()`.

Returning `Optional<HabitResponse>` lets the Controller decide which HTTP response to send.

## 6. Step 4 – Implement the Controller methods

Open your existing `HabitController.java`. Keep your Day 4 POST endpoint. Add these methods to the same controller.

### A. GET all habits

```java
@GetMapping
public ResponseEntity<List<HabitResponse>> getAllHabits() {

    List<HabitResponse> habits = habitService.getAllHabits();

    return ResponseEntity.ok(habits);
}
```

Because the class has:

```java
@RequestMapping("/api/v1/habits")
```

the complete endpoint is:

```text
GET /api/v1/habits
```

`@GetMapping` maps an HTTP GET request to this method. `ResponseEntity.ok(...)` returns HTTP 200 OK with the list in the response body.

### B. GET one habit by ID

```java
@GetMapping("/{id}")
public ResponseEntity<HabitResponse> getHabitById(
        @PathVariable Long id) {

    Optional<HabitResponse> habit =
            habitService.getHabitById(id);

    return habit
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
}
```

`@PathVariable` extracts the ID from the URL.

For example:

```text
GET /api/v1/habits/5
```

Spring supplies `5` to the `id` parameter.

- If the habit exists, `ResponseEntity::ok` returns HTTP 200 with the response DTO.
- If it does not exist, `ResponseEntity.notFound().build()` returns HTTP 404 with an empty body.

We are handling the missing record directly today. The custom exception approach is scheduled for Week 4.

### Required imports

```java
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
```

## 7. Combined class structure

Your service should contain the existing constructor and `createHabit()` method, plus the two new methods:

```java
@Service
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    // Keep your existing createHabit() method here.

    public List<HabitResponse> getAllHabits() {
        List<Habit> habits = habitRepository.findAll();

        return habits.stream()
                .map(habit -> new HabitResponse(
                        habit.getId(),
                        habit.getName(),
                        habit.getDescription()
                ))
                .collect(Collectors.toList());
    }

    public Optional<HabitResponse> getHabitById(Long id) {
        return habitRepository.findById(id)
                .map(habit -> new HabitResponse(
                        habit.getId(),
                        habit.getName(),
                        habit.getDescription()
                ));
    }
}
```

Your controller should contain the existing POST endpoint plus these GET methods:

```java
@RestController
@RequestMapping("/api/v1/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    // Keep your existing POST endpoint here.

    @GetMapping
    public ResponseEntity<List<HabitResponse>> getAllHabits() {
        List<HabitResponse> habits = habitService.getAllHabits();
        return ResponseEntity.ok(habits);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HabitResponse> getHabitById(
            @PathVariable Long id) {

        Optional<HabitResponse> habit = habitService.getHabitById(id);

        return habit
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
```

Do not replace your existing files blindly. Integrate the new methods into the classes you already created.

## 8. Step 5 – Test using Postman

### Test A – Retrieve all habits

- Method: `GET`
- URL: `http://localhost:8080/api/v1/habits`
- Body: None

Expected status: `200 OK`

Example response:

```json
[
  {
    "id": 1,
    "name": "Read Java",
    "description": "Read Java for 30 minutes"
  },
  {
    "id": 2,
    "name": "Exercise",
    "description": "Exercise for 20 minutes"
  },
  {
    "id": 3,
    "name": "Learn SQL",
    "description": "Practice SQL daily"
  }
]
```

Actual IDs and data depend on your database.

### Test B – Retrieve one habit

- Method: `GET`
- URL: `http://localhost:8080/api/v1/habits/1`
- Body: None

Expected status: `200 OK`

Example response:

```json
{
  "id": 1,
  "name": "Read Java",
  "description": "Read Java for 30 minutes"
}
```

### Test C – Request an ID that does not exist

- Method: `GET`
- URL: `http://localhost:8080/api/v1/habits/99999`
- Body: None

Expected status: `404 Not Found`

The response body can be empty because the controller uses `ResponseEntity.notFound().build()`.

## 9. Common mistakes

| Problem | What to check |
|---|---|
| `404 Not Found` for collection endpoint | Check the URL and controller mapping. |
| `405 Method Not Allowed` | Confirm the HTTP method is GET. |
| `500 Internal Server Error` | Inspect the backend console and stack trace. |
| `Optional` import error | Import `java.util.Optional`. |
| `List` import error | Import `java.util.List`. |
| Stream code error | Check `Collectors` import and the DTO constructor. |
| Empty list returned | Check the database and confirm that records exist. |
| Existing POST API stops working | Ensure you did not overwrite the existing methods. |

## 10. Practical assignment

Complete these tasks yourself:

1. Add `getAllHabits()` to `HabitService`.
2. Add `getHabitById(Long id)` to `HabitService`.
3. Add `GET /api/v1/habits` to `HabitController`.
4. Add `GET /api/v1/habits/{id}` to `HabitController`.
5. Test the collection endpoint in Postman.
6. Test the single-habit endpoint in Postman.
7. Test a nonexistent ID and verify `404 Not Found`.
8. Confirm your existing POST endpoint still works.

Do not implement PUT, DELETE or the complete CRUD test suite today. They are separate tracker topics.

## 11. Knowledge check – MCQs

**Q1. Which repository method retrieves all Habit records?**

A. `save()`  
B. `findAll()`  
C. `findById()`  
D. `deleteById()`

**Q2. What is the return type of `findById()`?**

A. `Habit`  
B. `List<Habit>`  
C. `Optional<Habit>`  
D. `HabitResponse`

**Q3. Which annotation reads the ID from the URL path?**

A. `@RequestBody`  
B. `@RequestParam`  
C. `@PathVariable`  
D. `@RequestMapping`

**Q4. What does `GET /api/v1/habits` retrieve?**

A. One habit  
B. All habits  
C. Delete a habit  
D. Create a habit

**Q5. What should happen when the requested habit ID does not exist in today's implementation?**

A. 201 Created  
B. 200 OK with a random habit  
C. 404 Not Found  
D. 204 No Content

**Q6. Why map Habit entities to HabitResponse DTOs?**

A. To expose the persistence entity directly  
B. To keep API response data separate from the entity  
C. To create a new table  
D. To change GET into POST

### Answer key

1. B – `findAll()` retrieves all records.
2. C – `Optional` represents a possibly missing result.
3. C – `@PathVariable` binds the URL path value.
4. B – It retrieves the collection.
5. C – The controller maps an empty Optional to 404.
6. B – DTOs separate the API response contract from persistence.

## 12. Interview questions and sample answers

### 1. What is the difference between `findAll()` and `findById()`?

`findAll()` retrieves all records and returns a list. `findById()` retrieves a record by its primary key and returns an Optional because the record may not exist.

### 2. Why does `findById()` return Optional?

Because the requested ID may not exist in the database. Optional represents the presence or absence of a result.

### 3. What is `@PathVariable`?

It is a Spring MVC annotation that extracts a value from the URL path and binds it to a controller method parameter.

### 4. What is the purpose of `@GetMapping`?

It maps an HTTP GET request to a controller method, commonly to retrieve a resource or collection.

### 5. What is the difference between retrieving all habits and retrieving one habit?

Retrieving all habits uses `findAll()` and returns a collection. Retrieving one habit uses `findById(id)` and returns one matching record if it exists.

### 6. What does `Optional.map()` do?

It applies a mapping function when a value is present. If the Optional is empty, it returns an empty Optional without invoking the mapping function.

### 7. Why return `ResponseEntity`?

It allows a controller to specify the HTTP status and response body. Here, we use it to return 200 OK or 404 Not Found.

### 8. Why should we not return JPA entities directly from our API?

Response DTOs keep the API contract separate from the persistence model and let us control which fields are exposed.

### 9. What is the difference between HTTP 200 and 404?

`200 OK` indicates that the request succeeded. `404 Not Found` indicates that the requested resource could not be found.

### 10. Explain the flow of `GET /api/v1/habits/{id}`.

The client sends a GET request with an ID. The Controller extracts it using `@PathVariable`. The Service calls `findById()`, maps the result to a Response DTO if present, and the Controller returns 200 OK or 404 Not Found.

## 13. Completion checklist

Mark each item only after you have completed and verified it:

- [ ] I understand `findAll()`.
- [ ] I understand `findById()` and `Optional`.
- [ ] I implemented the Service method for retrieving all habits.
- [ ] I implemented the Service method for retrieving one habit.
- [ ] I implemented both GET endpoints.
- [ ] I tested both endpoints in Postman.
- [ ] I tested a nonexistent ID.
- [ ] My existing POST endpoint still works.
- [ ] I can explain the request flow without copying the notes.

**Tracker status:** Keep the task as `Not Yet` until you complete the practical work. Update it yourself according to your actual progress.

## 14. Git notes

Your project uses one repository with two branches:

- `Main_Code_Branch` – application code.
- `Main_Notes_Branch` – learning notes and documentation.

Commit tested application changes on `Main_Code_Branch`. Save this lesson on `Main_Notes_Branch`:

```text
learning-notes/
└── Month-1/
    └── Week-3/
        └── Day-5-GET-Read-Habit-APIs.md
```

Suggested commit messages:

```text
Implement GET habit read APIs
Add HabitFlow Week 3 Day 5 lesson notes
```

## 15. Key takeaways

- `findAll()` retrieves all habits.
- `findById()` retrieves a habit by its ID.
- `Optional` represents a possibly missing result.
- `@GetMapping` maps GET requests.
- `@PathVariable` extracts the ID from the URL.
- Response DTOs separate the API response from the entity.
- `ResponseEntity` lets us return the appropriate status and body.

## 16. Next scheduled tracker topic

**Month 1 – Week 3 – Day 6:** Implement `PUT /api/v1/habits/{id}`.

Do not start the update API until you are ready for the next tracker lesson.
