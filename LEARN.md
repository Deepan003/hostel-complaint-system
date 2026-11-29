# 📘 LEARN.md: understand every part of this project

Read this top to bottom once, then open each file it mentions. By the end you should be able to explain the project in an interview without notes.

---

## 1. The 30-second pitch

> "Hostel complaints in my college were handled over WhatsApp and got lost. I built a Spring Boot REST API where students raise complaints and wardens track them from OPEN to IN_PROGRESS to RESOLVED. It uses Spring Security with BCrypt-hashed passwords and two roles, JPA with MySQL, validation and a global exception handler, and it's covered by unit tests with Mockito and API tests with MockMvc."

---

## 2. What happens when a student raises a complaint

Follow one request through the code:

```
POST /api/complaints   (header: Authorization: Basic base64(email:password))
{"title": "Wi-Fi down", "description": "...", "category": "INTERNET"}
```

1. **Spring Security** (`SecurityConfig`) reads the Authorization header.
   It calls `AppUserDetailsService.loadUserByUsername(email)` to load the user from the database,
   checks the password against the BCrypt hash, and checks the rule
   `POST /api/complaints → hasRole("STUDENT")`. If any of that fails, the request stops with **401** (not logged in) or **403** (wrong role).
2. **`ComplaintController.create()`** receives the JSON. Spring turns it into a `CreateComplaintRequest` record.
   `@Valid` checks the annotations (`@NotBlank`, `@Size`…). If they fail, `GlobalExceptionHandler` returns **400** with the list of bad fields.
3. The controller calls **`ComplaintService.create(email, request)`**. The service finds the student, builds a new `Complaint` (status starts as `OPEN`) and saves it.
4. **`ComplaintRepository.save()`** (we never wrote this method; `JpaRepository` gives it to us) makes Hibernate run an `INSERT INTO complaints ...`. `@PrePersist` sets `createdAt`.
5. The service converts the entity to a **`ComplaintResponse`** (a DTO) and the controller returns it as JSON with **201 Created**.

---

## 3. File by file

### `model/`: the data
| File | Explain it as |
|---|---|
| `AppUser` | A table of users. `@Entity` maps the class to a table, `@Id @GeneratedValue` is an auto-increment primary key, `email` is `unique`. The password is stored **hashed**. |
| `Complaint` | A table of complaints. `@ManyToOne` = many complaints belong to one student (foreign key `raised_by_id`). `FetchType.LAZY` = the student row is only loaded when needed. `changeStatus()` refuses illegal moves. |
| `ComplaintStatus` | Enum with the rule `canMoveTo()`. A tiny **state machine**: OPEN → IN_PROGRESS → RESOLVED, never backwards. |
| `Role`, `ComplaintCategory` | Enums. `@Enumerated(EnumType.STRING)` saves them as text, so the DB stays readable and adding a new value doesn't break old rows. |

### `repository/`: talking to the database
- `UserRepository.findByEmail()`: Spring Data **derives the SQL from the method name**.
- `ComplaintRepository.countByStatus()`: a hand-written **JPQL** query with `GROUP BY`. JPQL uses class/field names, not table/column names. The result goes into the `StatusCount` **projection** interface.

### `dto/`: what goes in and out
- Requests: `RegisterRequest`, `CreateComplaintRequest`, `UpdateStatusRequest` (Java **records** with validation annotations).
- Responses: `ComplaintResponse`, `UserResponse`.
- **Why not return entities directly?** It would expose the password hash, tie the API to the DB structure, and can cause lazy-loading errors. DTOs control exactly what the client sees.

### `service/`: the business rules
- `UserService.registerStudent()`: rejects duplicate emails, hashes the password, always creates a **STUDENT** (wardens can't self-register).
- `ComplaintService`: create, list mine, list all (with optional status filter), view one (**owner or warden only**), update status, status summary.
- `@Transactional`: all DB work in the method succeeds or fails together. In `updateStatus()` there's **no `save()` call**: inside a transaction, JPA's *dirty checking* sees the changed field and writes it on commit.

### `security/`
- `SecurityConfig`: the **access rules** in one place, HTTP Basic login, stateless sessions, CSRF disabled (because it's a token/header-based API, not a cookie-based browser form).
- `AppUserDetailsService`: connects Spring Security to *our* user table.
- **BCrypt**: a slow, salted one-way hash. The same password gives a different hash each time (because of the salt), and you can't reverse it.

### `web/`
- `AuthController`, `ComplaintController`: thin. They only translate HTTP ⇄ service calls.
- `GlobalExceptionHandler` (`@RestControllerAdvice`): turns exceptions into clean JSON errors: `NotFoundException → 404`, `BadRequestException → 400`, `ForbiddenException → 403`, validation errors → 400 with field list.

### `config/DataSeeder`
Runs on startup (`CommandLineRunner`) and creates the warden account if missing.

### `resources/`
- `application.properties`: H2 in-memory DB by default, so it runs with zero setup.
- `application-mysql.properties`: switch to MySQL with the `mysql` **profile**.

---

## 4. Tests (and how to talk about them)

| Test | Type | What it proves |
|---|---|---|
| `ComplaintStatusTest` | Pure unit test | Status rules work |
| `ComplaintServiceTest` | Unit test with **Mockito** | Service logic works without a DB (repositories are mocked) |
| `ComplaintApiTest` | Integration test with **MockMvc** + H2 | The full flow works through security, controllers, services and the DB |

---

## 5. Interview questions: practise these out loud

1. **Why layers (controller/service/repository)?** Each class has one job, easier to test and change. You can swap MySQL for Postgres without touching controllers.
2. **What is dependency injection?** Spring creates objects (beans) and passes them into constructors. Classes don't `new` their dependencies, so you can pass mocks in tests.
3. **`@Entity` vs DTO?** Entity = database shape. DTO = API shape. Keep them separate.
4. **What does `@Transactional` do?** Starts a DB transaction; commits if the method finishes, rolls back on a runtime exception.
5. **LAZY vs EAGER?** LAZY loads related rows only when accessed (fewer queries). EAGER loads them immediately.
6. **What's the N+1 problem?** Loading N complaints, then 1 extra query per complaint for its student. Fix with `JOIN FETCH` or an entity graph. *(Good thing to mention as an improvement.)*
7. **How are passwords stored?** BCrypt hash with a salt, never plain text.
8. **401 vs 403?** 401 = not logged in / wrong password. 403 = logged in but not allowed.
9. **Why HTTP Basic and not JWT?** Simpler for a first version. Next step is JWT so the password isn't sent on every request.
10. **How do you stop a complaint going backwards?** `ComplaintStatus.canMoveTo()`, checked in `Complaint.changeStatus()`, turned into a 400 by the exception handler.
11. **What SQL does `countByStatus` run?** `SELECT status, COUNT(*) FROM complaints GROUP BY status`.
12. **How would you scale this?** Pagination, indexes on `status` and `raised_by_id`, caching the stats, JWT.

---

## 6. Make it truly yours: small exercises

Do at least two of these **yourself** (use AI only to explain errors):

1. Add a `category` filter: `GET /api/complaints?category=MESS`.
2. Let a student **delete** their complaint only while it's still `OPEN`.
3. Add pagination to the warden list using `Pageable`.
4. Add an index on `status` with `@Table(indexes = ...)` and explain why it helps.
5. Write one more test for exercise 2.

After that, you're not explaining "a project AI made". You're explaining *your* project.
