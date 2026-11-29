# HabitFlow – Month 1, Week 3, Day 7
## Implement DELETE `/api/v1/habits/{id}`

**Tracker area:** Delete API  
**Exact tracker task:** Implement `DELETE /api/v1/habits/{id}`

> Scope note: The Excel tracker has a separate task for testing all CRUD endpoints and status codes in Postman. This lesson focuses on implementing the DELETE endpoint; the full CRUD testing exercise remains separate.

## 1. Learning objective

By the end of this lesson, you should be able to:
- Explain what the HTTP DELETE method does.
- Understand the Controller → Service → Repository → Database request flow.
- Check whether a habit exists before deleting it.
- Implement a delete method in the Service layer.
- Expose the method through a Controller endpoint.
- Return `204 No Content` when deletion succeeds and `404 Not Found` when the habit does not exist.

## 2. Understand the DELETE API

Suppose the database contains:

| ID | Name | Description |
|---:|---|---|
| 1 | Reading | Read 10 pages |
| 2 | Exercise | Exercise for 30 minutes |
| 3 | Java | Study Java daily |

A client sends:

```http
DELETE /api/v1/habits/2
```

The application should delete only the habit with ID `2`. The other habits remain.

## 3. Request flow

1. The client sends a DELETE request with a habit ID in the URL.
2. The Controller receives the ID using `@PathVariable`.
3. The Controller calls the Service method.
4. The Service asks the Repository to find the habit.
5. If found, the Service asks the Repository to delete it.
6. The Controller returns the appropriate HTTP status.

```text
Postman / Client
       |
       | DELETE /api/v1/habits/2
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
```

## 4. Repository methods

Because `HabitRepository` extends `JpaRepository`, Spring Data JPA provides methods such as:

| Method | Purpose |
|---|---|
| `findById(id)` | Finds a record by ID and returns an `Optional`. |
| `delete(entity)` | Deletes the supplied entity. |
| `deleteById(id)` | Requests deletion using the ID. |

For this lesson, use `findById()` followed by `delete()`. Checking first allows the Service to distinguish a found habit from a missing one.

## 5. Implement the Service layer

Open your existing `HabitService` class and add this method. Make sure the class already has access to `HabitRepository` through its existing constructor injection.

```java
public boolean deleteHabit(Long id) {

    Optional<Habit> habit = habitRepository.findById(id);

    if (habit.isPresent()) {
        habitRepository.delete(habit.get());
        return true;
    }

    return false;
}
```

### Explanation

**Step 1**
```java
Optional<Habit> habit = habitRepository.findById(id);
```
Searches for the habit. `findById()` returns an `Optional<Habit>` because the record may or may not exist.

**Step 2**
```java
if (habit.isPresent()) {
```
Checks whether the Optional contains a Habit entity.

**Step 3**
```java
habitRepository.delete(habit.get());
```
Gets the entity and asks the repository to delete it.

**Step 4**
```java
return true;
```
Indicates that the habit was found and the deletion operation was requested.

**Step 5**
```java
return false;
```
Indicates that no habit with the supplied ID was found.

## 6. Implement the Controller layer

Add this endpoint to your existing `HabitController`:

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteHabit(@PathVariable Long id) {

    boolean deleted = habitService.deleteHabit(id);

    if (deleted) {
        return ResponseEntity.noContent().build();
    }

    return ResponseEntity.notFound().build();
}
```

### Explanation

- `@DeleteMapping("/{id}")` maps an HTTP DELETE request to this method.
- `@PathVariable Long id` reads the ID from the URL.
- `ResponseEntity<Void>` represents a response with no body.
- `ResponseEntity.noContent().build()` returns `204 No Content`.
- `ResponseEntity.notFound().build()` returns `404 Not Found`.

## 7. Expected API behaviour

### Case 1: Habit exists

```http
DELETE /api/v1/habits/2
```

Expected response:

```http
204 No Content
```

The habit is deleted, and the response has no body.

### Case 2: Habit does not exist

```http
DELETE /api/v1/habits/999
```

Expected response:

```http
404 Not Found
```

No habit is deleted.

## 8. Quick verification

This is a quick check of today's implementation, not the separate full CRUD testing lesson.

1. Start your Spring Boot application.
2. Open Postman and select the `DELETE` method.
3. Enter a URL such as `http://localhost:8080/api/v1/habits/2`. Use your actual application port and endpoint path if they differ.
4. Send the request.
5. Confirm an existing ID returns `204` and a nonexistent ID returns `404`.
6. Check the database:

```sql
SELECT * FROM habits;
```

The deleted habit should no longer appear.

## 9. Practical assignment

- [ ] Add `deleteHabit(Long id)` to `HabitService`.
- [ ] Use `findById()` to check whether the habit exists.
- [ ] Delete the entity using `habitRepository.delete()`.
- [ ] Return `true` when found and deletion is requested; otherwise return `false`.
- [ ] Add the DELETE endpoint to `HabitController`.
- [ ] Return `204 No Content` when deletion succeeds.
- [ ] Return `404 Not Found` when the ID does not exist.
- [ ] Verify the deleted row is absent from MySQL.

**Important:** Keep your existing project structure and naming conventions. If your `HabitService` or `HabitController` differs from these examples, adapt the method to your existing code rather than replacing the whole class.

## 10. Knowledge check

Try these questions before checking the answer key.

1. Which HTTP method is used to delete a resource?
   - A. GET
   - B. POST
   - C. PUT
   - D. DELETE

2. Which annotation maps a DELETE request in Spring Boot?
   - A. `@GetMapping`
   - B. `@DeleteMapping`
   - C. `@PutMapping`
   - D. `@PostMapping`

3. What does `findById(id)` return in a `JpaRepository`?
   - A. `Habit`
   - B. `boolean`
   - C. `Optional<Habit>`
   - D. `void`

4. Which status code is appropriate for a successful deletion with no response body?
   - A. 200 OK
   - B. 201 Created
   - C. 204 No Content
   - D. 500 Internal Server Error

5. Which status code should this implementation return when the ID does not exist?
   - A. 400 Bad Request
   - B. 401 Unauthorized
   - C. 404 Not Found
   - D. 204 No Content

6. Why check `findById()` before deleting in this implementation?
   - A. To change the habit name
   - B. To determine whether the habit exists
   - C. To create a new habit
   - D. To return a list

### Answer key

1. D — DELETE is the HTTP method used to request removal of a resource.
2. B — `@DeleteMapping` maps HTTP DELETE requests to a controller method.
3. C — `findById()` returns an Optional containing the entity if found, or empty if not found.
4. C — 204 No Content indicates success without a response body.
5. C — 404 Not Found indicates that the requested resource could not be found.
6. B — The existence check lets the Service distinguish a successful deletion from a missing ID.

## 11. Interview questions and answers

### 1. What is the purpose of the DELETE HTTP method?
It is used to request deletion of a resource identified by its URL.

### 2. What is `@DeleteMapping`?
It is a Spring MVC annotation that maps HTTP DELETE requests to a controller method.

### 3. What is `@PathVariable`?
It binds a value from the URL path to a method parameter.

### 4. What is the difference between `delete()` and `deleteById()`?
`delete()` accepts an entity, whereas `deleteById()` accepts the entity's ID.

### 5. Why are we using `Optional` with `findById()`?
Because the requested record may not exist. `Optional` represents the possible presence or absence of the entity.

### 6. What does HTTP 204 mean?
The request succeeded, and the server has no response content to return.

### 7. What does HTTP 404 mean?
The requested resource could not be found.

### 8. Why should database operations be handled in the Service layer?
The Service layer contains business logic and coordinates repository operations. The Controller should handle HTTP requests and responses.

### 9. What is the purpose of `ResponseEntity<Void>`?
It allows the controller to return an HTTP status and headers without a response body.

### 10. What is the difference between PUT and DELETE?
PUT is used to update or replace a resource, while DELETE requests its removal.

## 12. Git and documentation

After implementing and checking your code:

- Push application code to `Main_Code_Branch`.
- Save this Markdown lesson in `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-3/
        └── Day-7.md
```

These are two branches in the same Git repository.

## 13. Completion checklist

Do not mark the tracker row complete until you have implemented and verified the work.

- [ ] I understand the DELETE request flow.
- [ ] I understand `findById()`, `isPresent()` and `delete()`.
- [ ] I implemented the Service method.
- [ ] I implemented the Controller endpoint.
- [ ] I get `204 No Content` for an existing habit.
- [ ] I get `404 Not Found` for a nonexistent habit.
- [ ] I verified the deleted row in MySQL.
- [ ] I attempted the quiz and reviewed the interview questions.

## 14. Next scheduled tracker topic

**Week 3 – API testing:** Test CRUD endpoints and status codes in Postman.

This is a separate tracker task. The next lesson will cover the complete Create, Read, Update and Delete API testing workflow.
