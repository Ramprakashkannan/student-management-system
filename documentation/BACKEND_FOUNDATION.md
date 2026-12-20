# Backend Foundation – Phase 2

## 1. Purpose

Phase 2 adds the persistence and API-contract foundation without exposing any REST endpoints yet. Controllers and feature services arrive in Phases 3–4.

## 2. Entity Map

| Java class | Table | Key relationships |
|---|---|---|
| `User` | `users` | One-to-one to `Student` or `Teacher` based on role |
| `Student` | `students` | Many-to-one `Course`; one-to-many enrollments, attendance, marks, fees |
| `Teacher` | `teachers` | One-to-many subject assignments, marked attendance, recorded marks |
| `Course` | `courses` | One-to-many `Student` and `Subject` |
| `Subject` | `subjects` | Many-to-one `Course`; junction collections for teachers and students |
| `TeacherSubject` | `teacher_subjects` | Composite key with `TeacherSubjectId` |
| `StudentSubject` | `student_subjects` | Composite key with `StudentSubjectId` |
| `Attendance` | `attendance` | Many-to-one student, subject, optional teacher |
| `Mark` | `marks` | Many-to-one student, subject, optional teacher |
| `Fee` | `fees` | Many-to-one student |
| `Announcement` | `announcements` | Many-to-one course and creator user |

`BaseEntity` supplies `createdAt` and `updatedAt` through JPA lifecycle callbacks. All enums use `EnumType.STRING` so database values remain readable.

## 3. Repository Layer

Repositories extend `JpaRepository` and expose only data-access methods:

- uniqueness checks such as `existsByRollNumber` and `existsByEmail`
- search methods using JPQL with a nullable search term
- role-relevant lookups such as `findByStudent_Id` and `findByTeacher_Id`
- duplicate checks for attendance and marks
- assignment/enrollment lookups using embedded ID paths

Business rules remain in future service classes, not in repositories.

## 4. DTO Layer

Request DTOs carry Jakarta Bean Validation annotations. Response DTOs are built with Lombok and contain no password hashes or JPA entities.

Examples:

- `StudentRequest` validates roll number, name, email, date of birth, gender, admission date, status, and course.
- `MarkRequest` validates academic year format, marks range, and examination type.
- `UserResponse` deliberately omits `passwordHash`.

`ApiResponse<T>` is the success envelope for future controllers.

## 5. Manual Mapping

Each mapper is a Spring `@Component` with explicit conversion methods.

- `toEntity(...)` accepts the related entities as parameters, so services remain responsible for lookups.
- `updateEntity(...)` mutates managed entities inside a transaction.
- `toResponse(...)` flattens relations to IDs and display names to avoid recursive object graphs.
- `MarkMapper` calculates percentage in the backend using `RoundingMode.HALF_UP`.

## 6. Exception Handling

`GlobalExceptionHandler` is annotated with `@RestControllerAdvice` and maps:

| Exception | HTTP status |
|---|---:|
| Bean validation failure | 400 |
| Unreadable JSON / bad parameter | 400 |
| `BadRequestException` | 400 |
| `ResourceNotFoundException` | 404 |
| `DuplicateResourceException` | 409 |
| `ForbiddenException` | 403 |
| Unsupported HTTP method | 405 |
| Unexpected exception | 500 |

Every response uses `ErrorResponse` with `success`, `status`, `error`, `message`, `path`, `timestamp`, and optional `fieldErrors`.

## 7. Configuration

- `CorsConfig` exposes one `CorsConfigurationSource` bean reused by MVC and the Phase 3 security filter chain.
- `OpenApiConfig` declares the JWT bearer scheme for Swagger UI.
- `application.properties` reads database, JWT, CORS, and Hibernate settings from environment variables.
- `pom.xml` uses the correct `com.mysql:mysql-connector-j` artifact and pins Lombok 1.18.48 with an explicit annotation processor path so compilation works on newer JDKs while targeting Java 17.

## 8. Testing

`SystemHealthServiceTest` demonstrates the JUnit 5 + Mockito pattern used for service tests.

Run:

```bash
cd backend
mvn test
```

## 9. Phase Boundaries

Completed in Phase 2:

- entities, repositories, DTOs, manual mappers, exception handling, CORS/OpenAPI beans, service test pattern

Not yet implemented:

- authentication filter chain and login endpoint
- feature services and controllers
- role-specific authorization
- frontend API integration

The canonical schema remains `database/schema.sql`. In particular, the composite enrollment FK used by attendance and marks is defined there; Hibernate `ddl-auto=update` is development convenience only.
