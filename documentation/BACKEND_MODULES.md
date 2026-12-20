# Phase 4 – Core Backend Modules

This document explains the academic backend modules in plain language.

## 1. What was added

### Services

| Service | Main job |
|---|---|
| `StudentService` | Student create, update, delete, search, pagination, sorting |
| `TeacherService` | Teacher CRUD and owner-aware reads |
| `CourseService` | Course CRUD for admin; safe reads for any logged-in user |
| `SubjectService` | Subject CRUD, semester/credit mapping, teacher assignment, student enrollment |
| `AttendanceService` | Attendance recording, duplicate prevention, and attendance percentage |
| `MarkService` | Marks entry, duplicate prevention, and role-filtered mark reads |
| `GradeService` | One shared grade scale and credit-weighted GPA calculation |
| `ResultService` | Student result listing and report-card assembly |
| `DashboardService` | Role-aware counters for Admin, Teacher, and Student |
| `AccessControlService` | Record-level permission checks shared by all services |

### Controllers

Controllers were added under `com.cse.sms.controller` for students, teachers, courses, subjects, attendance, marks, results, and dashboards. Controllers only read HTTP input and return `ApiResponse<T>`. All decisions stay inside services.

## 2. Who can do what

| Action | Admin | Teacher | Student |
|---|---|---|---|
| Create/edit students, teachers, courses, subjects | Yes | No | No |
| View student directory | Yes | Yes | No |
| View own student profile | Yes | No | Yes |
| Assign teacher / enroll student | Yes | No | No |
| Record attendance and marks | Yes | Only assigned subjects | No |
| View attendance/marks | All | Only assigned subjects | Only own records |
| View report card | Any student | No | Only own report card |
| View dashboard | System totals | Assigned-subject totals | Own totals |

There are two security layers:

1. **URL rules** in `SecurityConfig` check the role broadly.
2. **`AccessControlService`** checks the specific record, for example whether a teacher is actually assigned to that subject.

The second layer is important because hiding a button in React is not real security. The backend must refuse the request too.

## 3. Validation and duplicate rules

- Academic year must look like `2026-2027`.
- Semester must be between `1` and `12`.
- A student and subject must belong to the same course before enrollment.
- Attendance is unique for student + subject + date.
- Marks are unique for student + subject + examination type + academic year.
- Marks obtained cannot be greater than maximum marks.
- Attendance and marks require an existing student enrollment.
- Search pagination is clamped so negative page/size values cannot break queries.
- Only an allowed list of sort column names is accepted; anything else becomes `id`.

## 4. Grade and GPA rules

`GradeService` is the single source of truth:

| Percentage | Grade | Points |
|---:|:---:|---:|
| >= 90 | A+ | 4.0 |
| >= 80 | A | 4.0 |
| >= 70 | B+ | 3.5 |
| >= 60 | B | 3.0 |
| >= 50 | C+ | 2.5 |
| >= 40 | C | 2.0 |
| >= 33 | D | 1.0 |
| < 33 | F | 0.0 |

```text
GPA = SUM(grade points x subject credits) / SUM(subject credits)
```

The report card sums all examination components for each subject first. For example, Internal + Assignment + Midterm + Final become one subject line. Credits are counted once per subject, not once per exam.

## 5. Report cards

`GET /api/results/report-card/{studentId}` returns:

- Student identity and course
- Academic year and optional semester
- One row per subject
- Marks, maximum marks, percentage, grade, and grade points
- Credit-weighted GPA
- Total marks obtained and maximum marks
- Overall percentage and grade

If `academicYear` is omitted, the latest year found in marks is used. If `semester` is provided, only marks from that semester are included.

## 6. Dashboard counters

### Admin

- Total users, students, teachers, courses, subjects
- Pending fees
- Published announcements

### Teacher

- Assigned subjects
- Distinct students enrolled in those subjects
- Marks recorded in assigned subjects
- Attendance percentage across assigned subjects

### Student

- Enrolled subjects
- Own marks recorded
- Own attendance percentage

Fields that do not apply to the current role stay `0` or `null` instead of leaking another role's data.

## 7. Safe data handling

- JPA entities are never returned by controllers.
- Password hashes, JWT secrets, and raw environment values are never included in DTOs.
- Mappers convert entities to response DTOs at the service boundary.
- Errors go through `GlobalExceptionHandler` and keep the same JSON shape.

## 8. Tests

The following Mockito/JUnit 5 tests were added:

- `AccessControlServiceTest`
- `StudentServiceTest`
- `AttendanceServiceTest`
- `MarkServiceTest`
- `GradeServiceTest`
- `ResultServiceTest`
- `DashboardServiceTest`

Verification command:

```powershell
cd backend
mvn clean test
```

The portable Maven command used during development was:

```powershell
& 'C:\Users\User\AppData\Local\Temp\opencode\maven-3.9.9\bin\mvn.cmd' -B clean test
```

Result: **41 tests passed** (14 from Phases 1–3 plus 27 new Phase 4 tests).

## 9. Important runtime note

Tests do not need a running MySQL server because repositories are mocked. Starting the application and logging in do need MySQL, valid `DB_USERNAME`/`DB_PASSWORD`, and a user row with a BCrypt password hash. Development seed accounts are still planned for Phase 8, so a usable login is not expected yet.
