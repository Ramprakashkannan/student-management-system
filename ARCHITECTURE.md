# Architecture – Student Management System

## 1. Architectural Goals

- Clean separation between HTTP, business logic, persistence, and security.
- DTO-based API contracts; JPA entities never exposed directly.
- Backend-enforced role-based access control.
- Normalized relational data with explicit referential integrity.
- Responsive, component-based React frontend.
- Environment-driven configuration with no committed secrets.
- Incremental phase-based development.

## 2. High-Level Architecture

```text
Browser (React + Vite)
  │
  │ Axios + JWT interceptor
  ▼
Spring Boot REST API
  │
  ├── Security filter chain (JWT validation + role checks)
  ├── Controller (HTTP request/response only)
  ├── Service (business logic + transactions)
  ├── Repository (Spring Data JPA)
  └── MySQL 8 (InnoDB, normalized schema)
```

## 3. Backend Package Structure

```text
com.cse.sms
├── config       // framework configuration (CORS, OpenAPI, beans)
├── controller   // REST controllers; no business logic
├── dto          // request/response objects with validation annotations
├── entity       // JPA entities; internal only
├── exception    // custom exceptions + @ControllerAdvice handler
├── mapper       // entity <-> DTO mapping (manual in early phases)
├── repository   // Spring Data JPA repositories
├── security     // JWT filter, user details, authorization rules
└── service      // transactional business logic
```

### Request Flow

1. React sends a request with `Authorization: Bearer <token>`.
2. Spring Security filter chain validates the JWT and loads the authenticated user.
3. Controller validates the DTO with Jakarta Bean Validation.
4. Controller delegates to a service method.
5. Service performs authorization-sensitive checks and database operations inside a transaction.
6. Mapper converts entities to response DTOs.
7. Global exception handler converts errors into a consistent JSON response.

### Layer Rules

- Controllers must not contain business rules.
- Services must not know about HTTP status codes.
- Entities must not be returned by controllers.
- Repositories must not contain business logic beyond query definition.
- All academic record access must be checked in the service layer, not only in the frontend.

### Phase 2 Implementation Notes

- All 11 tables have JPA entities; junction tables use `@EmbeddedId` and `@MapsId`.
- `BaseEntity` populates audit timestamps with `@PrePersist` and `@PreUpdate`.
- Manual mappers accept related entities as arguments; services own all lookups.
- `ApiResponse<T>` and `ErrorResponse` define the JSON envelopes.
- The composite enrollment FK for attendance/marks is canonical in `database/schema.sql`; Hibernate remains in `ddl-auto=update` for development only.
- `SystemHealthServiceTest` establishes the Mockito pattern for future service tests.

### Phase 3 Implementation Notes

- `CustomUserDetails` is the only authentication principal; controllers never receive the `User` entity.
- `JwtAuthenticationFilter` is stateless and runs before `UsernamePasswordAuthenticationFilter`.
- `DaoAuthenticationProvider` combines `CustomUserDetailsService` with a `BCryptPasswordEncoder`.
- `RestAuthenticationEntryPoint` and `RestAccessDeniedHandler` keep 401/403 responses in the same JSON error format as validation failures.
- URL role rules are declared in `SecurityConfig`; per-record ownership checks are implemented in `AccessControlService` and used by Phase 4 services.

### Phase 4 Implementation Notes

- `StudentService`, `TeacherService`, `CourseService`, and `SubjectService` own CRUD rules; controllers contain no business logic.
- `PageResponse<T>` is the stable pagination envelope returned to the frontend.
- `AccessControlService` performs record-level authorization after the JWT role filter has passed.
- `AttendanceService` and `MarkService` enforce enrollment, duplicate prevention, and subject assignment before saving.
- `GradeService` owns the grade scale and credit-weighted GPA so frontend and backend do not drift.
- `ResultService` aggregates examination components into one report-card row per subject.
- `DashboardService` returns only counters the caller is allowed to see.
- 27 new Mockito/JUnit tests cover access control, student rules, attendance, marks, grading, results, and dashboards.

## 4. Security Model

### Roles

| Role | Backend authority | Primary responsibilities |
|---|---|---|
| Admin | `ROLE_ADMIN` | Full system management and dashboards |
| Teacher | `ROLE_TEACHER` | Assigned subjects, attendance, marks |
| Student | `ROLE_STUDENT` | Own profile, attendance, results, announcements |

### Implemented Rules (Phase 3)

- Passwords are verified as BCrypt hashes in `users.password_hash`.
- JWT access tokens are issued by `POST /api/auth/login`.
- Private endpoints require authentication; missing or invalid credentials return JSON 401.
- `/api/admin/**` requires `ROLE_ADMIN`. Student detail reads allow Admin, Teacher, and Student; other `/api/students` requests allow Admin and Teacher. Teacher detail reads allow Admin and Teacher; other `/api/teachers` requests allow Admin only.
- CORS allows `http://localhost:5173` only by default.
- JWT secret is read from the `JWT_SECRET` environment variable.

### Implemented Ownership Rules (Phase 4)

- Admin can access all academic records.
- A student can access only their own profile, attendance, marks, and report card.
- A teacher can access only assigned subjects and students enrolled in those subjects.
- `AccessControlService` centralizes these checks; services call it before reads and writes.

## 5. Database Model Summary

The schema in `database/schema.sql` uses these core tables:

| Table | Purpose |
|---|---|
| `users` | Authentication identity, role, and profile link |
| `students` | Student profile and admission information |
| `teachers` | Teacher profile and employment information |
| `courses` | Academic programs |
| `subjects` | Course subjects mapped to semesters |
| `teacher_subjects` | Teacher-to-subject assignments |
| `student_subjects` | Student subject enrollments |
| `attendance` | Daily attendance records |
| `marks` | Examination marks by type |
| `fees` | Fee records |
| `announcements` | Role/course-targeted announcements |

Detailed relationships are documented in `documentation/DATABASE_DESIGN.md`.

## 6. Frontend Structure (Implemented in Phases 5–6)

```text
frontend/src/
├── api/          // Axios instance, auth API, and centralized resource API layer
├── components/   // Layout, guards, tables, dialogs, cards, chips, and feedback UI
├── context/      // AuthProvider and authentication state
├── hooks/        // useAuth and useRequest
├── pages/        // Login, dashboard, and all real feature pages
├── routes/       // AppRoutes, navigation items, and route guards
├── theme/        // extracted MUI theme
└── utils/        // storage, API errors, academic options, formatters, constants, routes
```

Phase 5 replaced the Phase 1 shell with the full router shell. `main.jsx` wires `ThemeProvider`, `CssBaseline`, `AuthProvider`, and `BrowserRouter` around `App`. `AppRoutes.jsx` separates public login routes from protected application routes, and nested `ProtectedRoute` elements enforce Admin/Teacher/Student access in the browser.

The API client adds the saved JWT as a `Bearer` header to every request. A non-login `401` response clears the saved session and emits `sms:unauthorized`; `AuthProvider` listens for that event and resets the UI state. A failed login stays on the login form because `/auth/login` is excluded from that automatic logout path.

Phase 6 replaced every placeholder with an API-backed page. P1 and P2 later added profile/password self-service, PDF and CSV downloads, Fees, Announcements, and live notifications. `api/resources.js` is the only place that defines resource URLs and unwraps `ApiResponse<T>`. Pages call that layer through `useRequest`, which owns loading, error, and retry state. React Hook Form handles all create/edit forms, and shared components keep tables, dialogs, status labels, and empty states consistent.

`AppRoutes.jsx` uses `React.lazy` so each page is loaded only when its route is opened. This removes the single large initial bundle and keeps the login screen fast.

Frontend route guards improve user experience; they are not a security boundary. Backend role and record-level authorization remain mandatory. The frontend hides actions a role should not perform, but the backend still checks every request before reading or changing data.

### Phase 6 Implementation Notes

- Dashboards consume `/dashboard/stats`; the frontend does not calculate role statistics itself.
- All lists use the backend page envelope and allow-listed sort fields.
- Students see only their own attendance, marks, and report card because the backend enforces ownership.
- Teachers see only assigned subjects and enrolled students because the backend enforces assignment rules.
- Teachers never call the report-card endpoint; report cards are Admin/owner Student only.
- Profile identity comes from `/auth/me`; P1 added limited self-service contact updates and password changes.
- Recharts renders backend-provided dashboard numbers; GPA and grades come from backend results.
- Phase 6 had no fees, announcements, CSV, PDF, or profile-edit screens; P1/P2 subsequently added those endpoints and screens.

### Phase 7 Integration Notes

- URL role rules now match the plural controller paths and are covered by MockMvc tests.
- Record ownership is still checked in services, not only in frontend route guards.
- JPA relationships are checked with an in-memory H2 test database; MySQL remains the production database.
- `mvn clean test` passes 51/51 tests and `npm run build` passes with no large-chunk warning.
- Real MySQL login and development seed users are documented in Phase 8; local DB setup is user-managed because the workspace does not contain MySQL credentials.

### P1/P2 Implementation Notes

- Change-password, admin password reset, and profile updates reuse the same JWT identity and BCrypt hashing as login.
- Fees and announcements are exposed through DTO-backed controllers/services; the JPA entities are never returned directly.
- Admin-only writes are checked in `SecurityConfig`; record ownership and announcement visibility are checked again in services.
- PDF report cards are generated from the same `ResultService` report DTO used by the JSON endpoint, so permissions and numbers stay consistent.
- CSV import validates each row independently and returns only counts and safe error text; exported CSV never includes passwords.
- Native WebSocket handshake validates the JWT query token. Notifications are best-effort and do not block the academic write operation.
- Frontend notifications are derived from `VITE_API_BASE_URL`, so a deployed HTTPS API automatically uses `wss://`.

`mvn test` passes 92/92 tests and `npm run build` passes after P2. See `documentation/INTEGRATION_TESTING.md` for the earlier verification record and `documentation/API_ENDPOINTS.md` for the current contract.

## 7. API Design

- Base path: `/api`
- JSON request and response bodies.
- Consistent error response structure implemented in Phase 2:

```json
{
  "timestamp": "2026-01-01T10:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Please correct the highlighted fields",
  "path": "/api/students",
  "fieldErrors": {}
}
```

The implemented endpoint list is in `documentation/API_ENDPOINTS.md`.

## 8. Grading and GPA Scale (Implemented in Phase 4)

Marks are stored per student, subject, examination type, and academic year. `GradeService` is the single source of truth for this scale:

| Percentage | Grade | Grade points |
|---:|:---:|---:|
| 90–100 | A+ | 4.0 |
| 80–89.99 | A | 4.0 |
| 70–79.99 | B+ | 3.5 |
| 60–69.99 | B | 3.0 |
| 50–59.99 | C+ | 2.5 |
| 40–49.99 | C | 2.0 |
| 33–39.99 | D | 1.0 |
| Below 33 | F | 0.0 |

GPA is the credit-weighted average of grade points:

```text
GPA = Σ(subject grade point × subject credits) / Σ(subject credits)
```

Report cards first sum all examination components for a subject, so credits are counted once per subject. The frontend must consume these calculated values instead of inventing its own grading rules.

## 9. Configuration Strategy

- Backend: environment variables with safe development defaults in `application.properties`.
- Frontend: only `VITE_` variables; no secrets.
- Database schema: versioned SQL script in `database/schema.sql`.
- Swagger UI: enabled for development documentation.

## 10. Phase Boundaries

| Phase | Deliverable |
|---|---|
| 1 | Foundation, config, schema, docs |
| 2 | Entities, repositories, DTOs, exception handling |
| 3 | JWT authentication and authorization |
| 4 | Students, teachers, courses, subjects, attendance, marks, dashboards |
| 5 | React routing, Axios, auth state, reusable components |
| 6 | All frontend pages |
| 7 | Integration, permissions, responsive verification |
| 8 | Postman, seed data, final README and verification |

Do not begin the next phase until explicitly requested.
