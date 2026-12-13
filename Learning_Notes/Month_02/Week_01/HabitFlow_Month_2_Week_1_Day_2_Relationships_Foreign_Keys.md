# HabitFlow — Month 2, Week 1, Day 2
## Relationships: One-to-Many User-to-Habit Relationship and Foreign Keys

**Tracker task:** Understand one-to-many user-to-habit relationship and foreign keys.  
**Status:** Completed — application startup and existing habit retrieval were verified.

## 1. Learning objectives

- Understand why users and habits need a relationship.
- Understand one-to-many and many-to-one relationships.
- Understand primary keys and foreign keys.
- Learn `@OneToMany`, `@ManyToOne`, `@JoinColumn`, and `mappedBy`.
- Understand why a database migration is needed when entity mappings change.

## 2. Why does HabitFlow need this relationship?

Each HabitFlow user should manage their own habits. One user can create many habits, while each habit belongs to one user.

This is a **one-to-many relationship** from User to Habit.

Example:

### users

| id (PK) | name |
|---:|---|
| 1 | Ravi |
| 2 | Kumar |

### habits

| id (PK) | habit_name | user_id (FK) |
|---:|---|---:|
| 101 | Exercise | 1 |
| 102 | Reading | 1 |
| 103 | Walking | 2 |

Habits 101 and 102 belong to Ravi. Habit 103 belongs to Kumar.

## 3. What is a foreign key?

A foreign key is a column (or group of columns) in one table that references a key in another table.

In HabitFlow:
- `users.id` is the primary key.
- `habits.user_id` is the foreign key.
- `habits.user_id` references `users.id`.

The foreign-key constraint helps maintain referential integrity. It prevents a habit from referencing a user ID that does not exist.

## 4. JPA relationship annotations

### Habit side — `@ManyToOne`

Many habits can belong to one user.

```java
@ManyToOne
@JoinColumn(name = "user_id")
private User user;
```

- `@ManyToOne`: many Habit records can be associated with one User.
- `@JoinColumn(name = "user_id")`: specifies the foreign-key column in the `habits` table.
- `private User user`: represents the associated user as a Java object.

### User side — `@OneToMany`

One user can have multiple habits.

```java
@OneToMany(mappedBy = "user")
private List<Habit> habits;
```

- `@OneToMany`: one User can be associated with multiple Habit records.
- `mappedBy = "user"`: refers to the Java field named `user` in the Habit entity.
- `List<Habit>`: holds the user's associated habits.

**Important:** `mappedBy` refers to the Java field name, not the database column name. In this mapping, Habit is the owning side because it declares `@JoinColumn`; the foreign key is stored in `habits`.

## 5. Why did Hibernate report a missing column?

The startup error was:

```text
Schema validation: missing column [user_id] in table [habits]
```

This happened because:
1. The Java relationship mapping expected `habits.user_id`.
2. The existing MySQL `habits` table did not contain that column.
3. Hibernate was configured to validate the schema.
4. Validation detected the mismatch and stopped application startup.

Schema validation checks the database against entity mappings. It does not automatically add missing columns.

## 6. Flyway migration used

The project uses Flyway. The migration created was:

`V3__add_user_id_to_habits.sql`

```sql
ALTER TABLE habits
ADD COLUMN user_id BIGINT NULL;

ALTER TABLE habits
ADD CONSTRAINT fk_habit_user
FOREIGN KEY (user_id)
REFERENCES users(id);
```

### Explanation

First statement:

- `ALTER TABLE habits`: modify the existing habits table.
- `ADD COLUMN user_id BIGINT`: add a column with the same numeric type as `users.id`.
- `NULL`: allow existing habits to remain without an assigned user for now.

Second statement:

- `ADD CONSTRAINT fk_habit_user`: create a named constraint.
- `FOREIGN KEY (user_id)`: declare the foreign-key column.
- `REFERENCES users(id)`: reference the primary key in the users table.

### Why is `user_id` nullable?

The habits table already contained records created before user ownership was introduced. Those records had no user ID. Adding the column as nullable preserves those records while the ownership flow is developed.

Do not make this column `NOT NULL` until existing habits have valid owners and the application is ready to enforce ownership.

## 7. Debugging steps and resolution

1. Inspected the tables using `DESCRIBE habits;` and `DESCRIBE users;`.
2. Confirmed that `users.id` was `BIGINT`.
3. Confirmed that `habits` did not contain `user_id`.
4. Added the V3 Flyway migration.
5. Restarted the Spring Boot application.
6. Hibernate initialized successfully.
7. Verified the `user_id` column and foreign-key constraint.
8. Tested the existing GET habits API and confirmed previous records were still returned.

Successful startup log lines included:

```text
Initialized JPA EntityManagerFactory for persistence unit 'default'
Tomcat started on port 8080
Started HabitflowBackendApplication
```

## 8. Database verification commands

```sql
DESCRIBE habits;
DESCRIBE users;
SHOW CREATE TABLE habits;
```

Verify that:
- `habits.user_id` exists.
- Its type is `BIGINT`.
- The foreign key references `users(id)`.

## 9. Important note about existing habits

The migration added `user_id` as nullable. Existing habits may still have `user_id = NULL`. That is expected at this stage.

The relationship is defined in the database, but we have not yet implemented the registration and habit-ownership flows that assign habits to users. Never assign existing habits to an arbitrary user.

## 10. Day 2 completion checklist

- [x] Understand one-to-many user-to-habit relationship.
- [x] Understand primary keys and foreign keys.
- [x] Understand `@OneToMany`, `@ManyToOne`, and `@JoinColumn`.
- [x] Identify why Hibernate reported the missing `user_id` column.
- [x] Add `user_id` through a Flyway migration.
- [x] Add the foreign-key constraint referencing `users(id)`.
- [x] Start the Spring Boot application successfully.
- [x] Verify the column and constraint in MySQL.
- [x] Verify the existing GET habits API still returns previous records.

## 11. Key takeaways

1. One user can own many habits.
2. Each habit belongs to one user.
3. `habits.user_id` references `users.id`.
4. `@ManyToOne` and `@JoinColumn` define the foreign-key mapping on the Habit side.
5. `@OneToMany(mappedBy = "user")` defines the inverse collection on the User side.
6. `mappedBy` refers to a Java field name, not a database column name.
7. Hibernate schema validation detects mismatches; it does not create missing columns.
8. Flyway migrations provide a versioned history of schema changes.
9. Nullable `user_id` preserves existing habits until ownership is assigned.

## 12. Interview questions and answers

**Q1. What is a one-to-many relationship?**  
A: One record in a parent table can be associated with multiple records in a child table. In HabitFlow, one user can have many habits.

**Q2. What is a foreign key?**  
A: A column or group of columns that references a key in another table and helps maintain referential integrity.

**Q3. What is the primary key in the users table?**  
A: `users.id`.

**Q4. What is the foreign key in the habits table?**  
A: `habits.user_id`, which references `users.id`.

**Q5. What is the purpose of `@ManyToOne`?**  
A: It maps many entity records to one associated entity. Many Habit objects can belong to one User.

**Q6. What is the purpose of `@OneToMany`?**  
A: It maps one entity to a collection of related entities. One User can have a list of Habit objects.

**Q7. What does `@JoinColumn(name = "user_id")` do?**  
A: It specifies the join column used for the relationship, here the foreign-key column in `habits`.

**Q8. What does `mappedBy = "user"` mean?**  
A: It tells JPA that the relationship is mapped by the `user` field in the Habit entity.

**Q9. Why did Hibernate report a missing `user_id` column?**  
A: The entity mapping expected the column, but the existing database table did not contain it. Schema validation detected the mismatch.

**Q10. Why was `user_id` added as nullable?**  
A: Existing habit records did not have an owner ID. Nullable allowed those records to remain while ownership is developed.

**Q11. Why use Flyway for this schema change?**  
A: Flyway stores database changes as versioned migration scripts, making schema changes trackable and repeatable.

**Q12. Does adding a foreign key automatically assign an owner to every existing habit?**  
A: No. Existing records need an explicit ownership assignment. A foreign key only enforces valid references when a value is supplied.

## 13. Before Day 3

Day 2 is complete based on the implementation and verification performed.

The next tracker task is **Month 2, Week 1, Day 3 — User APIs: Implement user registration request/response DTOs**.
