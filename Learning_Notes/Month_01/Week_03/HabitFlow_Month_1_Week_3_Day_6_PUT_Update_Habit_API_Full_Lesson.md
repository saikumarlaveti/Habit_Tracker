# HabitFlow – Month 1, Week 3, Day 6
## Implement PUT `/api/v1/habits/{id}`

**Exact tracker topic:** Update API – Implement `PUT /api/v1/habits/{id}`.

Today we update an existing habit by its ID. DELETE and complete CRUD testing are separate tracker topics. Validation and custom exception handling are scheduled for Week 4.

Examples assume the Habit entity has `id`, `name`, and `description`, and the base package is `com.habitflow.backend`. Reuse your existing classes; adapt package names and fields to your project.

## 1. What are we building?

Suppose habit ID 1 currently contains:

| ID | Name | Description |
|---:|---|---|
| 1 | Read Java | Read Java for 30 minutes |

We want to change it to:

| ID | Name | Description |
|---:|---|---|
| 1 | Learn Spring Boot | Study Spring Boot for 1 hour daily |

Request:

```http
PUT http://localhost:8080/api/v1/habits/1
Content-Type: application/json
```

```json
{
  "name": "Learn Spring Boot",
  "description": "Study Spring Boot for 1 hour daily"
}
```

Expected response: `200 OK`

```json
{
  "id": 1,
  "name": "Learn Spring Boot",
  "description": "Study Spring Boot for 1 hour daily"
}
```

The ID stays the same. We update the existing resource, not create a new habit.

## 2. POST versus PUT

| POST | PUT |
|---|---|
| Creates a resource in our API | Replaces/updates a resource at a known URI |
| `POST /api/v1/habits` | `PUT /api/v1/habits/1` |
| Server/database generates the new ID | URL identifies the existing resource |
| Common response: `201 Created` | Common response: `200 OK` or `204 No Content` |

PUT generally replaces the resource representation at the target URI. Therefore, this lesson sends both editable fields. PATCH is commonly used for partial modifications and is not today's task.

## 3. Request flow

```text
Postman / Frontend
       |
       | PUT + ID + JSON body
       v
HabitController
       |
       v
HabitService
       |
       | find existing habit
       | update fields
       v
HabitRepository
       |
       | save modified entity
       v
MySQL
       |
       | updated row
       v
Service maps saved entity to HabitResponse
       |
       v
Controller returns HTTP response
```

## 4. Reuse the Request DTO and Entity

Reuse the `HabitRequest` from Day 3/Day 4. It should contain `name` and `description`, with getters and setters. The ID comes from the URL, not the request body.

Your existing `Habit` entity must have setters for the fields being updated:

```java
public void setName(String name) {
    this.name = name;
}

public void setDescription(String description) {
    this.description = description;
}
```

Do not replace your entity. Preserve its existing JPA annotations, fields, constructors and mappings.

## 5. Repository methods

Reuse:

```java
public interface HabitRepository
        extends JpaRepository<Habit, Long> {
}
```

Today's update logic uses:

```java
habitRepository.findById(id);
habitRepository.save(habit);
```

`findById()` returns `Optional<Habit>` because the ID might not exist. `save()` persists the modified entity.

## 6. Implement the Service method

Open your existing `HabitService.java`. Keep the constructor, `createHabit()`, `getAllHabits()` and `getHabitById()` methods. Add:

```java
public Optional<HabitResponse> updateHabit(
        Long id,
        HabitRequest request) {

    return habitRepository.findById(id)
            .map(habit -> {

                // Update the existing entity.
                habit.setName(request.getName());
                habit.setDescription(request.getDescription());

                // Persist the modified entity.
                Habit updatedHabit = habitRepository.save(habit);

                // Return the saved values as a Response DTO.
                return new HabitResponse(
                        updatedHabit.getId(),
                        updatedHabit.getName(),
                        updatedHabit.getDescription()
                );
            });
}
```

### Understand the code

**Find the existing record**

```java
habitRepository.findById(id)
```

The repository searches for the row whose primary key matches the URL ID.

**Run the update only if found**

```java
.map(habit -> { ... })
```

The mapping function runs only when the Optional contains a Habit. If no record exists, the Optional remains empty.

**Change the existing entity**

```java
habit.setName(request.getName());
habit.setDescription(request.getDescription());
```

We modify the entity retrieved from the database. We do not create a new Habit object, so we preserve the original ID.

**Save and map**

```java
Habit updatedHabit = habitRepository.save(habit);
```

The modified entity is persisted. Then the saved values are copied to `HabitResponse`.

Why return `Optional<HabitResponse>`? It represents both possible outcomes: a response when the habit exists, or an empty result when it does not.

## 7. Implement the Controller endpoint

Open your existing `HabitController.java`. Keep your POST and GET methods. Add:

```java
@PutMapping("/{id}")
public ResponseEntity<HabitResponse> updateHabit(
        @PathVariable Long id,
        @RequestBody HabitRequest request) {

    Optional<HabitResponse> updatedHabit =
            habitService.updateHabit(id, request);

    return updatedHabit
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
}
```

The class already has:

```java
@RequestMapping("/api/v1/habits")
```

Therefore, the complete endpoint is:

```text
PUT /api/v1/habits/{id}
```

Annotations and response methods:

- `@PutMapping("/{id}")`: maps HTTP PUT requests.
- `@PathVariable`: extracts the ID from the URL.
- `@RequestBody`: converts incoming JSON into `HabitRequest`.
- `ResponseEntity.ok(...)`: returns `200 OK` and the updated DTO.
- `ResponseEntity.notFound().build()`: returns `404 Not Found` when the ID is missing.

Required imports if not already present:

```java
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
```

Do not duplicate imports. Add the method to the existing controller rather than replacing the class.

## 8. Test with Postman

### Test A – Update an existing habit

- Method: `PUT`
- URL: `http://localhost:8080/api/v1/habits/1`
- Body → raw → JSON

```json
{
  "name": "Learn Spring Boot",
  "description": "Study Spring Boot for 1 hour daily"
}
```

Expected status: `200 OK`

Expected response:

```json
{
  "id": 1,
  "name": "Learn Spring Boot",
  "description": "Study Spring Boot for 1 hour daily"
}
```

### Test B – Update a nonexistent habit

- Method: `PUT`
- URL: `http://localhost:8080/api/v1/habits/99999`
- Body → raw → JSON

```json
{
  "name": "Unknown Habit",
  "description": "This ID should not exist"
}
```

Expected status: `404 Not Found`. No new habit should be inserted by this update operation.

### Test C – Verify the database

In MySQL Workbench:

```sql
USE habit_tracker;

SELECT id, name, description
FROM habits
WHERE id = 1;
```

Confirm that the values changed and the ID remains 1.

## 9. Common mistakes

| Problem | What to check |
|---|---|
| `404` for an ID you expect to exist | Confirm the row exists in the configured database. |
| `405 Method Not Allowed` | Select PUT and check `@PutMapping`. |
| `400 Bad Request` | Check JSON syntax and property names. |
| `415 Unsupported Media Type` | Select raw JSON in Postman. |
| `500 Internal Server Error` | Inspect the backend console and stack trace. |
| A new row appears instead | Modify the entity returned by `findById()`; don't create a new entity. |
| ID becomes null or changes | Preserve the ID of the retrieved entity. |
| POST/GET stops working | Keep existing methods and add PUT without replacing the class. |

## 10. Practical assignment

1. Reuse `HabitRequest`.
2. Confirm the Habit entity has setters for the updated fields.
3. Implement `updateHabit(Long id, HabitRequest request)` in `HabitService`.
4. Implement `PUT /api/v1/habits/{id}` in `HabitController`.
5. Test an existing ID and verify `200 OK`.
6. Test a nonexistent ID and verify `404 Not Found`.
7. Verify the updated values in MySQL Workbench.
8. Confirm the ID remains unchanged.
9. Confirm your POST and GET endpoints still work.

Do not implement DELETE or the full CRUD test suite today. They are separate tracker topics.

## 11. Knowledge check – MCQs

**Q1. Which HTTP method are we implementing?**

A. GET  
B. POST  
C. PUT  
D. DELETE

**Q2. What does the ID in `PUT /api/v1/habits/5` identify?**

A. A new ID to generate  
B. The existing habit to update  
C. The database name  
D. The request DTO

**Q3. Which repository method checks whether the habit exists?**

A. `save()`  
B. `findAll()`  
C. `findById()`  
D. `deleteAll()`

**Q4. What should happen if the requested ID does not exist?**

A. Insert a new habit  
B. Return `404 Not Found`  
C. Return `201 Created`  
D. Return a random habit

**Q5. Why update the entity retrieved by `findById()`?**

A. To preserve the existing resource and its ID  
B. To generate a different ID  
C. To create a second row  
D. To avoid using the repository

**Q6. Which annotation maps the update endpoint?**

A. `@GetMapping`  
B. `@PostMapping`  
C. `@PutMapping`  
D. `@DeleteMapping`

### Answer key

1. C – PUT.
2. B – It identifies the existing habit.
3. C – `findById()` checks whether the record exists.
4. B – The Controller returns 404 when the Optional is empty.
5. A – We modify the existing entity and preserve its ID.
6. C – `@PutMapping` maps HTTP PUT requests.

## 12. Interview questions and sample answers

### 1. What is the purpose of a PUT API?

PUT is used to create or replace the state of a resource at a known URI. In today's HabitFlow implementation, it updates an existing habit identified by its ID.

### 2. What is the difference between POST and PUT?

POST is commonly used to create a resource under a collection endpoint. PUT targets a known resource URI and replaces its state. In HabitFlow, POST creates a habit and PUT updates a habit by ID.

### 3. What does `@PutMapping` do?

It maps HTTP PUT requests for a specified path to a Spring MVC controller method.

### 4. Why use `@PathVariable` in the update API?

The ID in the URL identifies which habit should be updated. `@PathVariable` extracts that ID and passes it to the Controller method.

### 5. Why call `findById()` before updating?

We check whether the resource exists and load the existing entity before changing its fields. This also lets us return 404 when the ID is missing.

### 6. Why not create a new Habit object during an update?

Creating a new entity can result in an insert rather than updating the existing record. Loading the existing entity and changing its fields preserves its identity and ID.

### 7. Why does the Service return `Optional<HabitResponse>`?

The requested habit may or may not exist. Optional represents both outcomes and allows the Controller to return 200 or 404.

### 8. Why return the updated entity as a Response DTO?

The client needs the updated values. A Response DTO returns those values while keeping the API contract separate from the JPA entity.

### 9. What is the difference between PUT and PATCH?

PUT generally replaces the resource representation at the target URI. PATCH applies partial modifications. Today's tracker task is PUT, not PATCH.

### 10. What status codes are used in today's implementation?

`200 OK` when the existing habit is successfully updated, and `404 Not Found` when the requested ID does not exist.

## 13. Completion checklist

Mark these only after you have completed and verified them:

- [ ] I understand the difference between POST and PUT.
- [ ] I reused `HabitRequest`.
- [ ] I implemented `updateHabit()` in the Service.
- [ ] I implemented `@PutMapping("/{id}")` in the Controller.
- [ ] Updating an existing ID returns `200 OK`.
- [ ] Updating a nonexistent ID returns `404 Not Found`.
- [ ] The database row contains the new values.
- [ ] The original ID remains unchanged.
- [ ] My existing POST and GET APIs still work.
- [ ] I can explain the update request flow.

**Tracker status:** Keep the task as `Not Yet` until you complete and verify the practical work. Update it yourself according to your actual progress.

## 14. Git notes

Your project uses one repository with two branches:

- `Main_Code_Branch` – application code.
- `Main_Notes_Branch` – learning notes and documentation.

Commit tested application changes on `Main_Code_Branch`. Save this lesson on `Main_Notes_Branch`:

```text
learning-notes/
└── Month-1/
    └── Week-3/
        └── Day-6-PUT-Update-Habit-API.md
```

Suggested commit messages:

```text
Implement PUT update habit API
Add HabitFlow Week 3 Day 6 lesson notes
```

## 15. Key takeaways

- PUT updates the resource identified by the URL.
- `@PutMapping` maps the HTTP PUT request.
- `@PathVariable` extracts the habit ID.
- `@RequestBody` converts JSON into `HabitRequest`.
- `findById()` checks whether the habit exists.
- Update the retrieved entity rather than creating a new one.
- `save()` persists the modified entity.
- Return `200 OK` with the updated DTO or `404 Not Found` if the ID is missing.

## 16. Next scheduled tracker topic

**Month 1 – Week 3 – Day 7:** Implement `DELETE /api/v1/habits/{id}`.

The full CRUD API testing task is a separate row in your tracker, so we will not silently combine it with today's lesson.
