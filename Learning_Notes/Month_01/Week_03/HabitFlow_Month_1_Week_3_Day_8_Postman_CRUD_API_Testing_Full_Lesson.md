# HabitFlow – Month 1, Week 3, Day 8
## Test CRUD endpoints and status codes in Postman

**Tracker area:** API testing  
**Exact tracker task:** Test CRUD endpoints and status codes in Postman

> Scope: This lesson tests the POST, GET, PUT and DELETE endpoints implemented in the previous Week 3 tasks. It does not add new API functionality.

## 1. Learning objectives

By the end of this lesson, you should be able to:
- Test POST, GET, PUT and DELETE requests using Postman.
- Send JSON request bodies for POST and PUT.
- Read HTTP status codes and response bodies.
- Test both successful and unsuccessful requests.
- Verify that the database reflects the API operations.

## 2. Prepare the application

1. Open your HabitFlow project.
2. Start the Spring Boot application.
3. Check the application console for a successful startup message.
4. Confirm the port your application is using.

For the examples, assume the base URL is:

```text
http://localhost:8080/api/v1/habits
```

Replace `8080` with your actual application port if it is different. Use your actual endpoint path if your controller has a different class-level mapping.

## 3. Prepare Postman

For each request:
1. Open Postman and create a new HTTP request.
2. Select the HTTP method: POST, GET, PUT or DELETE.
3. Enter the URL.
4. For POST and PUT, select **Body → raw → JSON** and enter the JSON request.
5. Click **Send**.
6. Inspect the response status, response body and response time.

For POST and PUT, Postman should send the `Content-Type: application/json` header. Selecting JSON in the Body tab usually adds it automatically. You can check it in the Headers tab.

## 4. Test POST – Create a habit

**Method:** POST  
**URL:**

```text
http://localhost:8080/api/v1/habits
```

**Body → raw → JSON:**

```json
{
  "name": "Reading",
  "description": "Read 10 pages every day"
}
```

Click **Send**.

### What to verify

- The request is accepted.
- The response contains the created habit if your controller returns a response body.
- The returned ID is present if your response DTO includes it.
- A new row exists in the database.

The exact success status depends on your controller implementation:
- `201 Created` is a common REST response when a resource is created.
- `200 OK` is also possible if that is what your current controller returns.

Do not assume the status code: compare it with the `ResponseEntity` returned by your own POST controller.

Record the ID returned for the created habit. You will use it for GET, PUT and DELETE. In the examples below, assume it is `1`.

## 5. Test GET – Read habits

### Test A: Get all habits

**Method:** GET  
**URL:**

```text
http://localhost:8080/api/v1/habits
```

Click **Send**.

Expected status for a successful request: `200 OK`.

Verify:
- The response is a list of habits.
- The habit you created appears in the list.
- Its name and description match the POST request.

### Test B: Get one habit by ID

**Method:** GET  
**URL:**

```text
http://localhost:8080/api/v1/habits/1
```

Replace `1` with the actual ID returned by POST.

Expected status for an existing habit: `200 OK`.

Verify that the response contains the correct habit.

If your GET-by-ID controller currently returns `404 Not Found` for a missing ID, test that behaviour separately using an ID that does not exist.

## 6. Test PUT – Update a habit

**Method:** PUT  
**URL:**

```text
http://localhost:8080/api/v1/habits/1
```

Replace `1` with the ID of the habit you created.

**Body → raw → JSON:**

```json
{
  "name": "Reading Updated",
  "description": "Read 20 pages every day"
}
```

Click **Send**.

Expected status for an existing habit in the implementation from the previous lesson: `200 OK`.

Verify:
- The response contains the updated name and description.
- The habit ID remains the same.
- The database row has been updated rather than a second habit being created.

### Test a nonexistent ID

Try a PUT request with an ID that does not exist, for example:

```text
http://localhost:8080/api/v1/habits/999
```

Use the same JSON body.

Expected status for the previous lesson's implementation: `404 Not Found`.

## 7. Test DELETE – Delete a habit

**Method:** DELETE  
**URL:**

```text
http://localhost:8080/api/v1/habits/1
```

Replace `1` with the actual ID of the habit you created.

Click **Send**.

Expected status for the previous lesson's implementation: `204 No Content`.

Verify:
- The response has no body.
- The habit has been removed from the database.
- A subsequent GET request for that ID returns `404 Not Found`, assuming your GET-by-ID endpoint uses that status for a missing habit.

### Test deleting a nonexistent ID

Try:

```text
http://localhost:8080/api/v1/habits/999
```

Expected status for the previous lesson's implementation: `404 Not Found`.

## 8. CRUD test summary

| Operation | Method | Example endpoint | Expected result |
|---|---|---|---|
| Create | POST | `/api/v1/habits` | Success status as implemented; commonly 201 or 200 |
| Read all | GET | `/api/v1/habits` | 200 OK |
| Read one | GET | `/api/v1/habits/1` | 200 OK if found |
| Update | PUT | `/api/v1/habits/1` | 200 OK if found |
| Delete | DELETE | `/api/v1/habits/1` | 204 No Content if deleted |

For missing IDs, the GET, PUT and DELETE implementations from the previous lessons are expected to return `404 Not Found`.

## 9. Verify the database in MySQL Workbench

After creating and updating a habit, run:

```sql
SELECT * FROM habits;
```

Check that:
- The POST request created a row.
- The PUT request changed the intended row.
- The habit ID remained unchanged after the update.

After DELETE, run the same query again. The deleted row should no longer appear.

If your table has a different name, use the actual table name mapped by your `Habit` entity.

## 10. Troubleshooting common Postman errors

### 404 Not Found
Possible causes:
- The URL path is incorrect.
- The class-level or method-level mapping differs from the URL.
- The ID does not exist.

Check your `@RequestMapping`, `@GetMapping`, `@PutMapping` and `@DeleteMapping` annotations.

### 405 Method Not Allowed
The URL may exist, but the HTTP method is not mapped. For example, sending GET to an endpoint that only accepts POST.

Check the method selected in Postman.

### 400 Bad Request
Possible causes:
- Invalid JSON syntax.
- A missing or incorrectly named JSON field.
- A request body that cannot be converted into your DTO.

Check the JSON body and request DTO field names.

### 415 Unsupported Media Type
Check that POST and PUT requests use `Content-Type: application/json`. In Postman, choose **Body → raw → JSON**.

### Connection refused
Check that the Spring Boot application is running and that the URL uses the correct port.

### 500 Internal Server Error
Inspect the Spring Boot console logs. The server encountered an error while processing the request. Do not guess the cause from the status code alone.

## 11. Practical assignment

Use Postman to perform the following sequence:

- [ ] Start the HabitFlow application.
- [ ] POST a new habit named `Reading`.
- [ ] Record the ID returned by the API.
- [ ] GET all habits and confirm the new habit appears.
- [ ] GET the habit by its ID.
- [ ] PUT an updated name and description for that same ID.
- [ ] GET the habit again and verify the updated values.
- [ ] DELETE the habit using the same ID.
- [ ] GET the deleted ID and verify the not-found response.
- [ ] Try an invalid/nonexistent ID for PUT and DELETE.
- [ ] Run `SELECT * FROM habits;` in MySQL Workbench and verify the final database state.

Keep screenshots or notes of the request method, endpoint, status code and important response for each test.

## 12. Knowledge check

1. Which Postman method should you select to create a habit?
   - A. GET
   - B. POST
   - C. PUT
   - D. DELETE

2. Where do you enter the JSON body in Postman?
   - A. Params
   - B. Authorization
   - C. Body → raw → JSON
   - D. Cookies

3. What is the usual successful response status for a GET request?
   - A. 200 OK
   - B. 201 Created
   - C. 204 No Content
   - D. 500 Internal Server Error

4. What does HTTP 404 indicate?
   - A. The resource was created
   - B. The request succeeded with no body
   - C. The requested resource was not found
   - D. The server started successfully

5. Which header indicates that the request body contains JSON?
   - A. `Accept-Language: en`
   - B. `Content-Type: application/json`
   - C. `Cache-Control: no-cache`
   - D. `Host: localhost`

6. After a successful DELETE returning 204, what should you expect when requesting that same ID again?
   - A. The habit is automatically recreated
   - B. The GET-by-ID endpoint should return 404 if it handles missing IDs that way
   - C. The server must return 201
   - D. The database should contain a duplicate

### Answer key

1. B — POST creates a resource.
2. C — Enter JSON in Body → raw → JSON.
3. A — 200 OK is the usual successful GET response.
4. C — 404 means the requested resource was not found.
5. B — `Content-Type: application/json` identifies the request body's media type.
6. B — After deletion, the GET-by-ID endpoint should report that the resource is missing, according to the implementation used in this project.

## 13. Interview questions and answers

### 1. What is Postman?
Postman is an API development and testing tool used to send HTTP requests and inspect responses.

### 2. What is the difference between POST and GET?
POST sends data to create or process a resource. GET retrieves a resource without requesting a change to it.

### 3. What is the difference between PUT and DELETE?
PUT requests an update or replacement of a resource. DELETE requests removal of a resource.

### 4. What does HTTP 200 OK mean?
The request was successfully processed.

### 5. What does HTTP 201 Created mean?
The request successfully created a resource.

### 6. What does HTTP 204 No Content mean?
The request succeeded, and the response has no content body.

### 7. What does HTTP 400 Bad Request mean?
The server could not process the request because it was invalid, such as malformed JSON or invalid request data.

### 8. What does HTTP 404 Not Found mean?
The requested resource or endpoint could not be found.

### 9. What is the `Content-Type` header?
It tells the server the media type of the request body, such as `application/json`.

### 10. Why verify API changes in the database?
It helps confirm that the API operation produced the intended persistent change, rather than only returning an apparently successful response.

## 14. Git and documentation

After completing the practical work:
- Keep application code on `Main_Code_Branch`.
- Keep this Markdown lesson on `Main_Notes_Branch`.

Suggested notes path:

```text
learning-notes/
└── Month-1/
    └── Week-3/
        └── Day-8.md
```

Both branches belong to the same Git repository.

## 15. Completion checklist

Do not mark the tracker row complete until you have performed the tests.

- [ ] I tested POST and confirmed the habit was created.
- [ ] I tested GET all and GET by ID.
- [ ] I tested PUT and confirmed the values changed.
- [ ] I tested DELETE and confirmed the habit was removed.
- [ ] I checked successful and unsuccessful status codes.
- [ ] I verified the final database state in MySQL Workbench.
- [ ] I reviewed the quiz and interview questions.
- [ ] I documented my test results.

## 16. Week 3 completion

This is the eighth and final task listed under Week 3 in the Excel tracker. After completing and verifying this task, Week 3's tracker items can be reviewed for completion. Do not mark them complete until the corresponding practical work has actually been done.

The next scheduled section in the tracker is **Month 1, Week 4 – Validation and exception handling**.
