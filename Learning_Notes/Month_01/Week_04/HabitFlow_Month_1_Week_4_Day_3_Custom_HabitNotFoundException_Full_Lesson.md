# HabitFlow – Month 1, Week 4, Day 3
## Create a custom `HabitNotFoundException`

**Tracker area:** Exception handling  
**Exact tracker task:** Create a custom `HabitNotFoundException`

> Scope boundary: Today we create the custom exception and understand when to throw it. Global exception handling using `@RestControllerAdvice` is the separate Week 4 Day 4 task.

## 1. Learning objectives

By the end of this lesson, you should be able to:
- Explain what an exception is.
- Explain why an application may need a custom exception.
- Create a `HabitNotFoundException` class.
- Understand `throw` and `throws`.
- Throw the custom exception when a habit ID does not exist.
- Recognize which existing service methods need this exception.

## 2. What is an exception?

An exception is an event that interrupts the normal flow of a program when an error or unexpected condition occurs.

For example, a client requests:

```http
GET /api/v1/habits/999
```

But habit ID `999` does not exist in the database. The application needs to communicate that the requested habit could not be found.

## 3. What is a custom exception?

Java provides built-in exception classes such as `RuntimeException`, `IllegalArgumentException` and `NullPointerException`.

A custom exception lets us define an application-specific exception with a meaningful name. In HabitFlow, `HabitNotFoundException` represents the condition that the requested habit does not exist.

## 4. Create the exception package and class

Inside your existing Java source package, create an `exception` package. For example:

```text
com.habitflow
├── controller
├── service
├── repository
├── entity
├── dto
└── exception
```

Create `HabitNotFoundException.java`:

```java
package com.habitflow.exception;

public class HabitNotFoundException extends RuntimeException {

    public HabitNotFoundException(String message) {
        super(message);
    }
}
```

Adjust the package declaration to match your actual base package and folder structure.

### Understand the code

- `extends RuntimeException`: makes this an unchecked exception. Callers are not required to catch it or declare it in a `throws` clause.
- The constructor accepts a descriptive message.
- `super(message)` passes the message to the parent exception class, making it available through `getMessage()`.

## 5. Understand `throw` and `throws`

### `throw`

Use `throw` to actually raise an exception:

```java
throw new HabitNotFoundException("Habit not found with id: " + id);
```

### `throws`

`throws` appears in a method declaration to state that a method may pass an exception to its caller. It is commonly needed for checked exceptions.

Because `HabitNotFoundException` extends `RuntimeException`, adding `throws HabitNotFoundException` to a method declaration is optional.

## 6. Use the exception in the Service layer

For example, your GET-by-ID service method may currently return an `Optional<HabitResponse>`. For today's exercise, change its behaviour to throw the custom exception when the habit is missing:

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

`findById(id)` returns an `Optional<Habit>`:
- If the habit exists, `orElseThrow()` returns the entity.
- If it does not exist, the supplied lambda creates and throws `HabitNotFoundException`.

The response mapping continues only when the habit exists.

**Project-specific note:** This is an example. Your current service method and DTO constructor may differ. Adapt it to your project rather than replacing unrelated methods.

## 7. Apply the same rule to update and delete

The same missing-resource rule applies when updating or deleting a habit.

### Update example

```java
public HabitResponse updateHabit(Long id, HabitRequest request) {

    Habit habit = habitRepository.findById(id)
            .orElseThrow(() ->
                    new HabitNotFoundException(
                            "Habit not found with id: " + id
                    )
            );

    habit.setName(request.getName());
    habit.setDescription(request.getDescription());

    Habit updatedHabit = habitRepository.save(habit);

    return new HabitResponse(
            updatedHabit.getId(),
            updatedHabit.getName(),
            updatedHabit.getDescription()
    );
}
```

### Delete example

```java
public void deleteHabit(Long id) {

    Habit habit = habitRepository.findById(id)
            .orElseThrow(() ->
                    new HabitNotFoundException(
                            "Habit not found with id: " + id
                    )
            );

    habitRepository.delete(habit);
}
```

These examples show service behaviour after adopting the custom exception. They replace the previous `Optional`/boolean missing-ID approach for these operations. Do not paste them blindly over methods with different signatures; adapt the service and controller together when implementing the change.

## 8. What happens when the exception is thrown?

```text
Client requests a habit ID
       |
       v
Controller calls Service
       |
       v
Service calls Repository
       |
       v
Repository returns Optional.empty()
       |
       v
orElseThrow() raises HabitNotFoundException
       |
       v
Exception travels back through the call stack
       |
       v
Normal response mapping does not continue
```

At this stage, we have created the exception but have not written a global exception handler. Without a custom handler, Spring's default error handling may produce a generic server-error response for this unchecked exception. Day 4 will handle it cleanly with `@RestControllerAdvice`.

## 9. Practical assignment

- [ ] Create the `exception` package in the correct base package.
- [ ] Create `HabitNotFoundException.java`.
- [ ] Extend `RuntimeException`.
- [ ] Add a constructor that accepts a message.
- [ ] Call `super(message)` in the constructor.
- [ ] Use `orElseThrow()` in the GET-by-ID service method.
- [ ] Understand how the same missing-habit rule applies to update and delete.
- [ ] Run the application and check that the project compiles.
- [ ] Do not create `GlobalExceptionHandler` or `@RestControllerAdvice` yet.

## 10. Knowledge check

1. What is an exception?
   - A. A database table
   - B. An event that interrupts normal program flow
   - C. A REST endpoint
   - D. A Java package

2. Why create `HabitNotFoundException`?
   - A. To create a habit
   - B. To connect to MySQL
   - C. To represent the specific case where a requested habit does not exist
   - D. To validate a JSON body

3. Which class should this custom exception extend?
   - A. `String`
   - B. `RuntimeException`
   - C. `Thread`
   - D. `Optional`

4. What does `throw` do?
   - A. Declares a package
   - B. Creates a database
   - C. Actually raises an exception
   - D. Catches every exception

5. What does `orElseThrow()` do when an Optional is empty?
   - A. Returns null automatically
   - B. Throws the exception supplied to it
   - C. Saves a new entity
   - D. Deletes the row

6. Is `throws HabitNotFoundException` mandatory when it extends `RuntimeException`?
   - A. Yes, always
   - B. No, it is optional for an unchecked exception
   - C. Only for GET requests
   - D. Only for repositories

### Answer key

1. B — An exception interrupts normal program flow.
2. C — It represents the specific missing-habit condition.
3. B — Extending `RuntimeException` makes this an unchecked exception.
4. C — `throw` raises an exception.
5. B — `orElseThrow()` throws the supplied exception if the Optional is empty.
6. B — Unchecked exceptions do not need to be declared in a `throws` clause.

## 11. Interview questions and answers

### 1. What is an exception in Java?
An exception is an event that interrupts the normal flow of program execution.

### 2. What is a custom exception?
It is an application-defined exception class used to represent a specific error or condition.

### 3. Why does `HabitNotFoundException` extend `RuntimeException`?
It represents an application condition as an unchecked exception, so callers are not forced to catch or declare it.

### 4. What is the difference between checked and unchecked exceptions?
Checked exceptions must be caught or declared by the method. Unchecked exceptions extend `RuntimeException` and do not have that compile-time requirement.

### 5. What is the difference between `throw` and `throws`?
`throw` raises an exception. `throws` declares possible exceptions in a method signature.

### 6. What does `super(message)` do?
It invokes the parent exception constructor with the message, making it available through `getMessage()`.

### 7. What does `Optional.orElseThrow()` do?
It returns the value if present; otherwise it throws the exception supplied to it.

### 8. Where should the missing-habit check normally be performed?
In the Service layer, where application logic is handled and repository results are interpreted.

### 9. Should a missing habit be represented by `HabitNotFoundException`?
Yes. It gives the missing-resource condition a clear, meaningful application-specific name.

### 10. Does creating a custom exception automatically produce a clean HTTP 404 response?
No. An exception handler must translate the exception into an appropriate HTTP response. That is the next tracker task using `@RestControllerAdvice`.

## 12. Git and documentation

After implementing and checking the code:
- Application exception and Service changes: `Main_Code_Branch`.
- This Markdown lesson: `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-3.md
```

Both branches belong to the same Git repository.

## 13. Completion checklist

Do not mark this tracker task complete until you have implemented and verified the exception.

- [ ] I created `HabitNotFoundException`.
- [ ] I understand why it extends `RuntimeException`.
- [ ] I understand the constructor and `super(message)`.
- [ ] I understand the difference between `throw` and `throws`.
- [ ] I used `orElseThrow()` for a missing habit.
- [ ] I understand how the missing-resource rule applies to update and delete.
- [ ] My project compiles.
- [ ] I reviewed the quiz and interview questions.

## 14. Next scheduled tracker topic

**Month 1 – Week 4 – Day 4**

Exact tracker task: **Implement global exception handling using `@RestControllerAdvice`.**

In that lesson, we will handle `HabitNotFoundException` and convert it into a consistent HTTP response. Keep today's work focused on creating and throwing the custom exception.
