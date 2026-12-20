# Integration and Testing (Phase 7)

This document records what was checked when the backend and frontend were brought together.

## 1. What changed in Phase 7

### Backend URL role rules were corrected

The security rules used singular paths such as `/api/teacher/**`, but the real controllers use plural paths such as `/api/teachers`. These rules were updated in `SecurityConfig.java`:

| Request | Allowed roles |
|---|---|
| `GET /api/students/{id}` | Admin, Teacher, Student |
| All other `/api/students` requests | Admin, Teacher |
| `GET /api/teachers/{id}` | Admin, Teacher |
| All other `/api/teachers` requests | Admin |

The URL rule only decides whether the role may reach the endpoint. Services still check record ownership. For example, a Student can reach the student-detail URL only for their own id.

### New backend tests

- `RoleUrlAccessIntegrationTest` uses MockMvc to check JSON 401 and JSON 403 responses and role access to student and teacher URLs. Services are mocked, so this test checks URL rules only.
- `RepositoryRelationshipTest` uses an in-memory H2 database to save related Course, Student, Teacher, Subject, User, assignment, attendance, and mark records. It also checks that duplicate attendance is rejected by the unique constraint.

H2 is added only as a test dependency. The real database is still MySQL 8.

## 2. Commands used

From the `backend` folder:

```bash
mvn clean test
```

In this workspace Maven is not on `PATH`, so portable Maven 3.9.9 was used from the approved temporary folder. Java 25 ran the tests with the existing Byte Buddy compatibility flag from `pom.xml`.

From the `frontend` folder:

```bash
npm run build
```

No MySQL or running backend is needed for the frontend build.

## 3. Results

### Backend

- 14 test suites ran.
- 51 tests ran.
- 0 failures, 0 errors, 0 skipped.

This includes the earlier service and authentication tests plus the new Phase 7 integration tests.

### Frontend

- Vite 5.4.21 built the production bundle.
- 1379 modules were transformed.
- The large-chunk warning is gone.
- The preview login page opened without React console errors.

### Responsive layout

The login page was checked in a 390-pixel-wide preview frame, about the width of a small phone:

- Email and password fields stayed inside the screen.
- The Sign in button used the full form width.
- The page had no horizontal overflow.
- No browser console errors appeared.

The responsive breakpoints in the source were also reviewed: `xs`, `sm`, `md`, and `lg` are used on grids, stacks, the app drawer, and page headers.

## 4. What was not tested here

Real login was not tested because MySQL is not running in this workspace and the development user accounts are planned for Phase 8. To test login later:

1. Create the schema with `database/schema.sql`.
2. Start the backend with valid MySQL environment variables.
3. Create user rows with BCrypt password hashes.
4. Start the frontend and sign in as Admin, Teacher, and Student.

These steps do not affect the passing tests or production build above.

## 5. Simple summary

Phase 7 confirmed that:

- All frontend pages use real existing APIs.
- Backend role rules match the real controller paths.
- Database relationships work with an in-memory test database.
- The project compiles and the tests pass.
- The frontend builds and the login layout works on a narrow screen.

Stop after Phase 7 and wait for the explicit instruction `NEXT` before starting Phase 8.
