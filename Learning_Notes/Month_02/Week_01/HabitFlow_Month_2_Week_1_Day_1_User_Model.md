# HabitFlow — Month 2, Week 1, Day 1
## User Model: Design the Users Table and User Entity

**Month 2 focus:** User accounts, authentication, authorization, and secure habit ownership  
**Day 1 topic:** Design the `users` table and create the `User` JPA entity.

---

## 1. Learning objectives

By the end of this lesson, you should understand:

- Why HabitFlow needs a `users` table.
- The purpose of the main user-account columns.
- How a database table is represented by a JPA entity.
- How `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, and `@Column` work.
- Why email must be unique.
- Why passwords must be stored as hashes rather than plain text.

## 2. Why does HabitFlow need a users table?

HabitFlow needs user accounts so that each person can have their own habits and account settings.

The `users` table stores account information. In a later lesson, we will connect each habit to its owner. That relationship is deliberately not implemented in Day 1; it is the subject of **Month 2, Week 1, Day 2 — Relationships**.

## 3. Users table design

The proposed table is named `users`.

| Column | Suggested SQL type | Purpose |
|---|---|---|
| `id` | `BIGINT` | Unique identifier for each user; primary key and auto-increment |
| `name` | `VARCHAR(100)` | User's display name |
| `email` | `VARCHAR(255)` | User's email address; must be unique |
| `password_hash` | `VARCHAR(255)` | Password hash, never the plain-text password |
| `timezone` | `VARCHAR(100)` | User's timezone setting |
| `created_at` | `DATETIME` | When the account was created |
| `updated_at` | `DATETIME` | When the account was last updated |

### Important design decisions

**Why is email unique?**

A user account should be associated with one unique email address. The database-level unique constraint prevents two user records from having the same email.

**Why `password_hash` instead of `password`?**

The application must not store a user's plain-text password. A password encoder such as BCrypt will hash the password before it is saved. Password hashing and BCrypt configuration are covered in **Day 5**.

**Why use `BIGINT` for the ID?**

It provides a large range of integer values for identifying records. In the entity, Java uses `Long` to represent this database identifier.

**Why store timestamps?**

`created_at` records when the account was created. `updated_at` records when the account was last changed.

## 4. What is a JPA entity?

A JPA entity is a Java class mapped to a database table. The fields in the class represent the table's columns, and JPA/Hibernate handles the mapping between Java objects and database records.

For HabitFlow, the `User` class will represent the `users` table.

## 5. Create the User entity

Create a Java class named `User` in the existing entity package:

`com.habitflow.Entity`

### User.java

```java
package com.habitflow.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "timezone", length = 100)
    private String timezone;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
```

## 6. Understand the annotations

### `@Entity`

Marks the class as a JPA entity. Hibernate can map it to a database table.

### `@Table(name = "users")`

Specifies the database table name. Here, the Java class is `User`, while the table is named `users`.

### `@Id`

Marks the field that acts as the primary key.

### `@GeneratedValue(strategy = GenerationType.IDENTITY)`

Tells JPA to use the database's identity/auto-increment mechanism to generate the primary-key value when a new row is inserted.

### `@Column`

Customizes how a Java field maps to a database column.

For example:

```java
@Column(name = "email", nullable = false, unique = true, length = 255)
private String email;
```

- `name = "email"`: database column name.
- `nullable = false`: the column must have a value.
- `unique = true`: the column must contain unique values.
- `length = 255`: maximum configured string length for this column.

### Lombok annotations

- `@Data` generates common methods such as getters, setters, `toString`, `equals`, and `hashCode`.
- `@NoArgsConstructor` generates a no-argument constructor. JPA entities need a no-argument constructor (at least with protected visibility).
- `@AllArgsConstructor` generates a constructor with parameters for all fields.

### `LocalDateTime`

A Java date-time type used here for `createdAt` and `updatedAt`.

## 7. Important note about timestamps

The entity declares both timestamp columns as `nullable = false`. That means a new user must have values for `createdAt` and `updatedAt` before it is inserted.

There are two common ways to populate them:

1. Set the values in the service when creating a user.
2. Add JPA lifecycle callbacks such as `@PrePersist` and `@PreUpdate`.

We will decide where to populate these values when implementing the registration flow. Do not assume that `LocalDateTime` automatically fills itself.

## 8. Compare with the existing Habit entity

Your existing `Habit` entity uses the same basic JPA mapping pattern:

- `@Entity` marks it as an entity.
- `@Table(name = "Habit")` maps it to the `Habit` table.
- `@Id` marks its ID.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` uses database-generated identity values.
- `@Column` configures the column mapping.

Your current Habit entity has `name` mapped to `habit_name` with a length of 150 and `description` with a length of 500. Keep those existing mappings unchanged while completing this user-model lesson.

The `User` entity uses a separate `users` table and introduces fields needed for user accounts.

## 9. Day 1 implementation checklist

- [ ] Create `User.java` under `com.habitflow.Entity`.
- [ ] Add the fields shown in the entity example.
- [ ] Add the JPA and Lombok annotations.
- [ ] Save the class and resolve any IDE/compiler errors.
- [ ] Run the project and check that Hibernate can process the entity.
- [ ] Inspect the database to confirm whether the `users` table was created, if schema generation is enabled in the project.
- [ ] Confirm that the email column is configured as unique.
- [ ] Do not add the `User`–`Habit` relationship yet; that belongs to Day 2.

**Reminder:** With Hibernate schema generation such as `ddl-auto=update`, the table may be created or updated when the application starts. The result depends on your actual configuration. Verify it in MySQL rather than assuming it happened.

## 10. Key takeaways

1. The `users` table stores account information for HabitFlow.
2. `User` is the Java entity mapped to the `users` table.
3. `@Id` identifies the primary key.
4. `GenerationType.IDENTITY` uses the database identity/auto-increment mechanism.
5. `unique = true` configures the email column to reject duplicate values.
6. Store a password hash, not a plain-text password.
7. Non-null timestamp fields must be populated before inserting a user.
8. The user-to-habit relationship is a separate topic for Day 2.

## 11. Interview questions and answers

### Q1. What is a JPA entity?

**Answer:** A JPA entity is a Java class mapped to a database table. Its fields represent columns, and JPA manages persistence of its objects.

### Q2. What is the purpose of `@Entity`?

**Answer:** `@Entity` marks a Java class as a JPA-managed entity so that the persistence provider can map it to a database table.

### Q3. What is the purpose of `@Table`?

**Answer:** `@Table` specifies table-level mapping details, such as the database table name. In this lesson, `@Table(name = "users")` maps `User` to the `users` table.

### Q4. What does `@Id` do?

**Answer:** It identifies the primary-key field of an entity. The primary key uniquely identifies each row.

### Q5. What does `GenerationType.IDENTITY` mean?

**Answer:** It tells JPA to rely on the database identity/auto-increment mechanism to generate the primary-key value when a row is inserted.

### Q6. What is the purpose of `@Column`?

**Answer:** It configures the mapping between an entity field and a database column. It can specify the column name, nullability, uniqueness, and length.

### Q7. Why should the email column be unique?

**Answer:** To prevent multiple user records from being registered with the same email address. The database constraint provides protection even if application-level validation is missed.

### Q8. Why should we store `password_hash` instead of a plain-text password?

**Answer:** A password should be processed by a suitable password-hashing algorithm before storage. If the database is exposed, storing hashes is safer than storing users' original passwords. BCrypt configuration is covered on Day 5.

### Q9. Why are `created_at` and `updated_at` useful?

**Answer:** They record when a record was created and when it was last modified. This helps with auditing and tracking changes.

### Q10. Does declaring `LocalDateTime` automatically populate a timestamp?

**Answer:** No. The application or an appropriate persistence/database mechanism must assign the value before the record is inserted or updated.

## 12. Day 1 knowledge check

These are the answers you selected during the lesson:

1. **What does `unique = true` do?**  
   It prevents duplicate values in the email column.

2. **What does `GenerationType.IDENTITY` use?**  
   The database identity/auto-increment mechanism to generate IDs.

3. **Why should we store a password hash?**  
   To avoid storing plain-text passwords.

## 13. Before moving to Day 2

Make sure the `User.java` class is created and compiles successfully. Day 2 will cover the one-to-many relationship between a user and their habits, including the foreign key.

Do not mark Day 1 complete in the progress tracker until you have completed and verified the implementation.
