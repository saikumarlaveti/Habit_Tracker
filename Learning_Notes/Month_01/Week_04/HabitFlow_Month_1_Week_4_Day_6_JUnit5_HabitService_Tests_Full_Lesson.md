# HabitFlow – Month 1, Week 4, Day 6
## JUnit 5 – HabitService Unit Tests (CRUD Coverage)

**Official tracker task:** Write initial JUnit 5 tests for the Habit service.

**Goals**
1. Understand unit testing and JUnit 5.
2. Understand common JUnit annotations and assertions.
3. Understand Mockito and mock dependencies.
4. Write tests for HabitService CRUD operations and not-found scenarios.
5. Use Mockito stubbing and interaction verification.
6. Run tests using IntelliJ and Maven.

---

## 1. What is unit testing?

A unit test checks a small, isolated part of an application, such as one method or class.

In HabitFlow, the service layer contains business logic such as creating, retrieving, updating and deleting habits. Unit tests help verify that this logic behaves as expected.

Manual testing with Postman is useful for testing HTTP endpoints. Unit tests are useful for checking service logic directly. They complement one another; neither replaces the other.

## 2. What is JUnit 5?

JUnit 5 is a Java testing framework used to write and execute automated tests.

```java
@Test
void shouldAddTwoNumbers() {
    int result = 10 + 20;
    assertEquals(30, result);
}
```

- `@Test` marks a method as a test.
- `assertEquals(expected, actual)` checks that the actual value equals the expected value.

JUnit 5 is commonly referred to as JUnit Jupiter when discussing its programming model and annotations.

## 3. Check the Maven test dependency

Open your backend `pom.xml`. A Spring Boot project commonly uses:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

This starter provides common testing libraries, including JUnit Jupiter, Mockito, Spring Test and AssertJ.

If this dependency is already present, do not add duplicate JUnit or Mockito dependencies.

## 4. Test folder structure

Maven separates application code from test code:

```text
src/
├── main/
│   └── java/
│       └── com/habitflow/
│           ├── Controller/
│           ├── Service/
│           ├── Repository/
│           └── Entity/
└── test/
    └── java/
        └── com/habitflow/
            └── Service/
                └── HabitServiceTest.java
```

- `src/main/java` contains application code.
- `src/test/java` contains automated tests.
- Keep the test package aligned with the package of the class being tested.

## 5. Important JUnit annotations

### `@Test`

Marks a method as a test method.

### `@BeforeEach`

Runs before each test method in the class. It is useful for preparing test data or common setup.

```java
@BeforeEach
void setUp() {
    // Prepare test data or common setup
}
```

### `@AfterEach`

Runs after each test method. It can be used for cleanup when necessary.

```java
@AfterEach
void tearDown() {
    // Cleanup if required
}
```

## 6. Common assertions

Assertions verify whether the program behaves as expected.

| Assertion | Purpose |
|---|---|
| `assertEquals(expected, actual)` | Checks equality |
| `assertNotNull(value)` | Checks that a value is not null |
| `assertNull(value)` | Checks that a value is null |
| `assertTrue(condition)` | Checks that a condition is true |
| `assertFalse(condition)` | Checks that a condition is false |
| `assertThrows(Type.class, executable)` | Checks that an operation throws the expected exception |

Example:

```java
@Test
void shouldCheckHabitName() {
    String habitName = "Reading";

    assertEquals("Reading", habitName);
    assertNotNull(habitName);
    assertTrue(habitName.length() > 0);
}
```

## 7. What is Mockito?

A service often depends on a repository:

```text
HabitService
     |
     v
HabitRepository
     |
     v
Database
```

When unit testing `HabitService`, we usually want to test its logic without connecting to the real database.

Mockito lets us create a mock repository whose behaviour we control in the test.

| Annotation | Purpose |
|---|---|
| `@Mock` | Creates a mock dependency |
| `@InjectMocks` | Creates the class under test and injects its mocks |
| `@ExtendWith(MockitoExtension.class)` | Integrates Mockito with JUnit Jupiter |

## 8. Prepare the HabitService test class

Create `HabitServiceTest.java` under `src/test/java`, mirroring your service package.

```java
@ExtendWith(MockitoExtension.class)
class HabitServiceTest {

    @Mock
    private HabitRepository habitRepository;

    @InjectMocks
    private HabitService habitService;
}
```

Relevant imports:

```java
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
```

`@ExtendWith(MockitoExtension.class)` initializes Mockito support for the test. `@Mock` creates the simulated repository. `@InjectMocks` creates the service and injects the mock dependency.

## 9. Example service behaviour

For the next examples, assume the service method behaves like this:

```java
public HabitResponse getHabitById(Long id) {

    Habit habit = habitRepository.findById(id)
            .orElseThrow(() ->
                    new HabitNotFoundException(
                            "Habit not found with id: " + id
                    )
            );

    return mapToResponse(habit);
}
```

The exact method names and DTO/entity fields in your project may differ. Adapt the examples to your actual code.

## 10. Test case 1 – habit exists

We configure the mock repository to return a habit when `findById()` is called.

```java
@Test
void shouldReturnHabitWhenIdExists() {

    Long habitId = 1L;

    Habit habit = new Habit();
    habit.setId(habitId);
    habit.setName("Reading");

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.of(habit));

    HabitResponse response =
            habitService.getHabitById(habitId);

    assertNotNull(response);
    assertEquals("Reading", response.getName());

    verify(habitRepository).findById(habitId);
}
```

Imports used by this example:

```java
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
```

### Arrange – Act – Assert

**Arrange:** Prepare the ID and Habit test object, then configure the mock.

```java
when(habitRepository.findById(habitId))
        .thenReturn(Optional.of(habit));
```

This tells Mockito to return the prepared Habit when the repository is called with that ID.

**Act:** Call the actual service method.

```java
HabitResponse response = habitService.getHabitById(habitId);
```

**Assert:** Check the returned value.

```java
assertNotNull(response);
assertEquals("Reading", response.getName());
```

**Verify:** Confirm the repository method was called.

```java
verify(habitRepository).findById(habitId);
```

This pattern is called Arrange – Act – Assert (AAA).

## 11. Test case 2 – habit does not exist

When the repository returns `Optional.empty()`, the service should throw `HabitNotFoundException` if that is the contract implemented by your service.

```java
@Test
void shouldThrowExceptionWhenHabitDoesNotExist() {

    Long habitId = 100L;

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.empty());

    assertThrows(
            HabitNotFoundException.class,
            () -> habitService.getHabitById(habitId)
    );

    verify(habitRepository).findById(habitId);
}
```

Import:

```java
import static org.junit.jupiter.api.Assertions.assertThrows;
```

`Optional.empty()` represents the absence of a result. `assertThrows()` verifies that the service throws the expected exception.

**Important:** This test assumes your service throws `HabitNotFoundException`. If your actual implementation returns `null`, an `Optional`, or a boolean, the test must match that actual contract. Do not change working application logic just to match an example.

## 12. Mockito methods to remember

| Method | Meaning |
|---|---|
| `when()` | Defines what happens when a mock method is called |
| `thenReturn()` | Defines the value returned by the mock |
| `verify()` | Checks whether a mock method was called |

Example:

```java
when(habitRepository.findById(1L))
        .thenReturn(Optional.of(habit));

verify(habitRepository).findById(1L);
```

## 13. Run the tests

### IntelliJ IDEA

1. Open `HabitServiceTest.java`.
2. Click the green run icon beside the test class or method.
3. Select Run.
4. Inspect the test results.

### Maven – PowerShell

From the backend project directory:

```powershell
.\mvnw.cmd test
```

To run only this test class:

```powershell
.\mvnw.cmd -Dtest=HabitServiceTest test
```

If the tests pass, Maven should report `BUILD SUCCESS`. If a test fails, inspect the failure message and compare the expected and actual values.

## 14. Common mistakes

| Problem | What to check |
|---|---|
| `@Test` is not recognized | Check test dependency and imports |
| Mockito annotations are not initialized | Check `@ExtendWith(MockitoExtension.class)` |
| `when()` is not recognized | Check Mockito static imports |
| Test cannot find `HabitService` | Check package and test source structure |
| Constructor mismatch | Check the actual service constructor |
| `getName()` does not exist | Check the actual response DTO getter |
| Test unexpectedly accesses MySQL | Check that the repository mock is injected |
| Maven reports failure | Read the first relevant compiler or test failure |

Do not change package names or method signatures just to match an example. Adapt the test to your actual project.

## 15. Practical assignment

### Task 1 – dependency check

- [ ] Open `pom.xml`.
- [ ] Confirm `spring-boot-starter-test` exists with test scope.
- [ ] Avoid duplicate dependencies.

### Task 2 – create the test class

- [ ] Create `HabitServiceTest.java` under `src/test/java`.
- [ ] Add `@ExtendWith(MockitoExtension.class)`.
- [ ] Add a mock for `HabitRepository`.
- [ ] Add `@InjectMocks` for `HabitService`.

### Task 3 – write initial tests

- [ ] Test retrieving an existing habit.
- [ ] Test the not-found behaviour.
- [ ] Use assertions to check the result.
- [ ] Use Mockito `verify()` where appropriate.

### Task 4 – execute

- [ ] Run the tests from IntelliJ.
- [ ] Run `.\mvnw.cmd test`.
- [ ] Fix compilation or test failures.
- [ ] Understand why each test passes or fails.

Do not attempt every CRUD test today if the first two tests are still unclear. Understand the fundamentals first.

## 16. Knowledge check

**Q1. What is the main purpose of JUnit?**

A. Database management  
B. Automated testing  
C. API authentication  
D. Dependency downloading

**Q2. Which annotation marks a JUnit test method?**

A. `@Service`  
B. `@Mock`  
C. `@Test`  
D. `@Entity`

**Q3. What does `@Mock` do?**

A. Creates a database table  
B. Creates a mock dependency  
C. Starts Spring Boot  
D. Creates an HTTP endpoint

**Q4. What does `@InjectMocks` do?**

A. Injects mock dependencies into the class under test  
B. Connects to MySQL  
C. Creates a REST endpoint  
D. Validates JSON

**Q5. What does `assertEquals(10, result)` check?**

A. Whether result is null  
B. Whether result equals 10  
C. Whether an exception is thrown  
D. Whether a repository method was called

**Q6. Why mock the repository when unit testing the service?**

A. To delete database records  
B. To avoid testing the service  
C. To isolate service logic from the real database  
D. To start the web server

**Q7. What does `assertThrows()` verify?**

A. A method returns a string  
B. A method throws the expected exception  
C. A repository saves data  
D. A controller returns JSON

**Q8. Which command runs Maven tests?**

A. `.\mvnw.cmd clean`  
B. `.\mvnw.cmd test`  
C. `.\mvnw.cmd package-only`  
D. `java test`

### Answer key

| Question | Correct answer | Explanation |
|---|---|---|
| Q1 | B | JUnit is used for automated tests. |
| Q2 | C | `@Test` marks a test method. |
| Q3 | B | `@Mock` creates a mock dependency. |
| Q4 | A | `@InjectMocks` injects mocks into the class under test. |
| Q5 | B | It checks equality between expected and actual values. |
| Q6 | C | Mocking isolates the service from the real database. |
| Q7 | B | It verifies that the expected exception is thrown. |
| Q8 | B | This Maven command runs the test phase. |

## 17. Completion checklist

Do not mark the tracker row complete until you have implemented and run the tests.

- [ ] I understand unit testing.
- [ ] I understand the purpose of JUnit 5.
- [ ] I understand `@Test`, `@BeforeEach` and `@AfterEach`.
- [ ] I understand common assertions.
- [ ] I understand Mockito.
- [ ] I understand `@Mock` and `@InjectMocks`.
- [ ] I created `HabitServiceTest`.
- [ ] I tested an existing habit.
- [ ] I tested the not-found behaviour.
- [ ] I ran the tests successfully.
- [ ] I can explain Arrange – Act – Assert.
- [ ] I reviewed the quiz and interview questions.

## 18. Save your notes in Git

Save this lesson in your existing repository's notes branch:

```text
learning-notes/
└── Month-1/
    └── Week-4/
        └── Day-6.md
```

```bash
git switch Main_Notes_Branch
git add learning-notes/Month-1/Week-4/Day-6.md
git commit -m "Add HabitFlow Week 4 Day 6 JUnit service testing lesson"
git push origin Main_Notes_Branch
```

Keep Java test code in `Main_Code_Branch` and Markdown learning notes in `Main_Notes_Branch`. Both are branches of the same Git repository.

## 19. Interview questions and answers

**1. What is unit testing?**

Unit testing is the process of testing a small, isolated unit of code, such as a method or class, to verify its behaviour.

**2. What is JUnit 5?**

JUnit 5 is a Java testing framework used to write and execute automated tests.

**3. What is the difference between JUnit and Mockito?**

JUnit provides the test framework, annotations and assertions. Mockito creates and configures mock dependencies.

**4. What is the purpose of `@Test`?**

It identifies a method as a test method that the JUnit engine can execute.

**5. What is the purpose of `@BeforeEach`?**

It executes before each test method in a test class, commonly to prepare test data or setup.

**6. What is a mock object?**

A mock object is a simulated dependency whose behaviour can be controlled during a test.

**7. What is the difference between `@Mock` and `@InjectMocks`?**

`@Mock` creates a mock dependency. `@InjectMocks` creates the class under test and injects its mock dependencies.

**8. Why do we mock the repository when testing a service?**

To isolate the service's business logic from database access and test it without depending on a real database.

**9. What is `assertThrows()`?**

It verifies that executing a particular operation throws an expected exception.

**10. What is Arrange – Act – Assert?**

It is a common test structure: Arrange prepares test data and mock behaviour; Act executes the method; Assert verifies the result.

**11. What is the purpose of Mockito's `verify()`?**

It verifies that a particular method on a mock object was called, optionally with specific arguments.

**12. How do you run tests using Maven?**

Run:

```powershell
.\mvnw.cmd test
```

## 20. Key takeaways

- JUnit 5 helps automate Java testing.
- Mockito helps isolate a service from its dependencies.
- `@Mock` creates mock dependencies.
- `@InjectMocks` injects mocks into the class under test.
- Assertions verify expected results.
- `assertThrows()` checks exception behaviour.
- Maven runs tests through `.\mvnw.cmd test`.

## 21. Next scheduled tracker topic – Week 4, Day 7

**Test all CRUD and invalid-input scenarios, document learnings and push to GitHub.**

This final Month 1 task brings together your CRUD APIs, validation, exception handling, HTTP response conventions and initial tests.


---

## 20. Expanded practical work – test all HabitService CRUD operations

After the initial lookup tests, the practical work was expanded to cover the actual `HabitService` implementation used in HabitFlow.

The service uses these repository methods:

- `habitRepository.save(habit)` to create or update a habit.
- `habitRepository.findAll()` to retrieve all habits.
- `habitRepository.findById(id)` to find one habit.
- `habitRepository.delete(habit)` to delete a habit.

The service also throws `HabitNotFoundException` when a requested habit ID does not exist.

### Important imports

Add any imports not already present in your test class:

```java
import com.habitflow.DTO.Request.HabitRequest;
import com.habitflow.DTO.Response.HabitResponse;
import com.habitflow.Entity.Habit;
import com.habitflow.Exception.HabitNotFoundException;
import com.habitflow.Service.HabitService;
import com.habitflow.repository.HabitRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
```

Use the package names and capitalization from your actual project. In this project, the service package is `com.habitflow.Service` and the repository package is `com.habitflow.repository`.

### Test 3 – create a habit successfully

```java
@Test
void shouldCreateHabitSuccessfully() {
    HabitRequest request = new HabitRequest();
    request.setName("Reading");
    request.setDescription("Read Java for 30 minutes");

    when(habitRepository.save(any(Habit.class)))
            .thenAnswer(invocation -> {
                Habit habitToSave = invocation.getArgument(0);
                habitToSave.setId(1L);
                return habitToSave;
            });

    HabitResponse response = habitService.createHabit(request);

    assertNotNull(response);
    assertEquals(1L, response.getId());
    assertEquals("Reading", response.getName());
    assertEquals("Read Java for 30 minutes", response.getDescription());

    verify(habitRepository).save(any(Habit.class));
}
```

**Why use `thenAnswer()` here?**

The service creates a new `Habit` and passes it to `save()`. The test uses `thenAnswer()` to retrieve that object, assign an ID to simulate the database-generated ID, and return it.

### Test 4 – retrieve all habits

```java
@Test
void shouldReturnAllHabits() {
    Habit habit1 = new Habit();
    habit1.setId(1L);
    habit1.setName("Reading");
    habit1.setDescription("Read Java daily");

    Habit habit2 = new Habit();
    habit2.setId(2L);
    habit2.setName("Exercise");
    habit2.setDescription("Exercise for 30 minutes");

    List<Habit> habits = List.of(habit1, habit2);

    when(habitRepository.findAll()).thenReturn(habits);

    List<HabitResponse> responses = habitService.getAllHabit();

    assertNotNull(responses);
    assertEquals(2, responses.size());
    assertEquals("Reading", responses.get(0).getName());
    assertEquals("Exercise", responses.get(1).getName());
    assertEquals(1L, responses.get(0).getId());
    assertEquals(2L, responses.get(1).getId());

    verify(habitRepository).findAll();
}
```

This test checks that the service maps the repository's two `Habit` objects into two `HabitResponse` objects.

### Test 5 – update an existing habit

```java
@Test
void shouldUpdateHabitSuccessfully() {
    Long habitId = 1L;

    Habit existingHabit = new Habit();
    existingHabit.setId(habitId);
    existingHabit.setName("Reading");
    existingHabit.setDescription("Read Java");

    HabitRequest request = new HabitRequest();
    request.setName("Exercise");
    request.setDescription("Exercise for 30 minutes");

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.of(existingHabit));

    when(habitRepository.save(any(Habit.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    HabitResponse response = habitService.updateById(habitId, request);

    assertNotNull(response);
    assertEquals(habitId, response.getId());
    assertEquals("Exercise", response.getName());
    assertEquals("Exercise for 30 minutes", response.getDescription());

    verify(habitRepository).findById(habitId);
    verify(habitRepository).save(existingHabit);
}
```

The service first calls `findById()` to make sure the habit exists. It then changes the existing entity's fields and calls `save()`.

### Test 6 – updating a missing habit throws an exception

```java
@Test
void shouldThrowExceptionWhenUpdatingNonExistingHabit() {
    Long habitId = 100L;

    HabitRequest request = new HabitRequest();
    request.setName("Exercise");
    request.setDescription("Exercise daily");

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.empty());

    HabitNotFoundException exception = assertThrows(
            HabitNotFoundException.class,
            () -> habitService.updateById(habitId, request)
    );

    assertEquals("Habit not found with id: 100", exception.getMessage());

    verify(habitRepository).findById(habitId);
    verify(habitRepository, never()).save(any(Habit.class));
}
```

`never()` verifies that `save()` was not called. Since the habit was not found, the service should throw an exception before attempting to save an update.

### Test 7 – delete an existing habit

```java
@Test
void shouldDeleteHabitSuccessfully() {
    Long habitId = 1L;

    Habit habit = new Habit();
    habit.setId(habitId);
    habit.setName("Reading");
    habit.setDescription("Read Java");

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.of(habit));

    habitService.deleteHabit(habitId);

    verify(habitRepository).findById(habitId);
    verify(habitRepository).delete(habit);
}
```

The `deleteHabit()` service method returns `void`, so there is no response object to assert. Instead, verify that the repository's `delete()` method was called with the expected entity.

### Test 8 – deleting a missing habit throws an exception

```java
@Test
void shouldThrowExceptionWhenDeletingNonExistingHabit() {
    Long habitId = 100L;

    when(habitRepository.findById(habitId))
            .thenReturn(Optional.empty());

    HabitNotFoundException exception = assertThrows(
            HabitNotFoundException.class,
            () -> habitService.deleteHabit(habitId)
    );

    assertEquals("Habit not found with id: 100", exception.getMessage());

    verify(habitRepository).findById(habitId);
    verify(habitRepository, never()).delete(any(Habit.class));
}
```

Again, `never()` checks that the repository did not attempt to delete anything when the requested habit was missing.

## 21. Mockito concepts practised in the expanded tests

| Mockito expression | Meaning in these tests |
|---|---|
| `when(...).thenReturn(...)` | Configure a mock method to return a known value |
| `when(...).thenAnswer(...)` | Configure a mock method with custom behaviour |
| `verify(mock).method(...)` | Confirm that a method was called |
| `verify(mock, never()).method(...)` | Confirm that a method was not called |
| `any(Habit.class)` | Match any `Habit` object passed to the mocked method |

## 22. Actual test result

The expanded test class was run successfully.

<badge color="success">8 tests passed</badge>

| Service operation | Scenarios covered |
|---|---|
| Create | Successful creation |
| Read by ID | Existing ID; missing ID |
| Read all | Returns all habits |
| Update | Successful update; missing ID |
| Delete | Successful deletion; missing ID |

This gives initial unit-test coverage of all five service operations and their relevant not-found cases.

**Important distinction:** These are isolated unit tests. Mockito supplies the repository behaviour, so these tests do not connect to the real MySQL database. Database integration testing is a separate kind of test.

## 23. Updated Day 6 completion checklist

- [x] Understand unit testing and JUnit 5 basics.
- [x] Understand `@Test`, common assertions and test structure.
- [x] Understand Mockito, `@Mock` and `@InjectMocks`.
- [x] Test retrieval of an existing habit.
- [x] Test the not-found behaviour when retrieving by ID.
- [x] Test successful habit creation.
- [x] Test retrieval of all habits.
- [x] Test successful habit update.
- [x] Test updating a missing habit.
- [x] Test successful habit deletion.
- [x] Test deleting a missing habit.
- [x] Run the test class successfully – 8 tests passed.
- [ ] Review the concepts and commit the notes and test code to their correct Git branches.

Only mark the relevant tracker task complete after you have finished your own review and Git work.

## 24. Additional interview questions and answers

**1. Why do we use Mockito when unit testing a service?**

Mockito lets us simulate the service's dependencies, such as a repository. This allows us to test service logic without connecting to the real database.

**2. What is the difference between `thenReturn()` and `thenAnswer()`?**

`thenReturn()` supplies a predefined return value. `thenAnswer()` runs custom logic when the mock method is called and can use the method's invocation arguments.

**3. What does `verify()` do in Mockito?**

It checks whether a particular method on a mock object was called.

**4. What does `verify(repository, never())` mean?**

It verifies that the specified repository method was not called during the test.

**5. Why does the update method call `findById()` before `save()`?**

It first checks whether the requested habit exists. If it does not exist, the service throws `HabitNotFoundException` instead of saving an update.

**6. Why don't we assert a response from `deleteHabit()`?**

The method returns `void`, so it has no response value. We verify the repository interaction to confirm that the expected entity was deleted.

**7. Do these Mockito-based unit tests prove that MySQL saves the data correctly?**

No. The repository is mocked, so the tests isolate the service from MySQL. A database integration test is needed to verify actual persistence behaviour.

**8. What is the Arrange – Act – Assert pattern?**

- Arrange: prepare test data and configure mock behaviour.
- Act: call the method being tested.
- Assert: check the result or expected exception. Mockito verification can additionally check dependency interactions.
