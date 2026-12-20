# Project Requirements Baseline

This file captures the agreed requirements and current implementation status. It is the source of truth for phase boundaries.

## A. Roles

- [x] Admin, Teacher, and Student roles documented
- [x] Backend role enforcement (Phase 3)
- [x] Frontend role-based routes (Phase 5)

### Admin

- Full system access
- Manage students and teachers
- Manage courses and subjects
- View attendance and marks
- Manage user accounts
- View overall dashboard statistics

### Teacher

- View assigned subjects
- View assigned students
- Mark student attendance
- Enter examination marks
- View student academic performance

### Student

- View personal profile
- View enrolled course and subjects
- View attendance percentage
- View examination marks and results
- View GPA and report card
- View announcements

## B. Core Features

| Feature | Status | Target phase |
|---|---|---|
| Login with email/password + JWT | Implemented | 3 |
| BCrypt password hashing | Implemented | 3 |
| Student CRUD, search, pagination, sorting | Implemented | 4 |
| Teacher CRUD | Implemented | 4 |
| Course CRUD | Implemented | 4 |
| Subject CRUD, semester mapping, teacher assignment | Implemented | 4 |
| Attendance with duplicate prevention | Implemented | 4 |
| Attendance percentage calculation | Implemented | 4 |
| Marks: Internal/Assignment/Midterm/Final | Implemented | 4 |
| Grade and GPA calculation | Implemented | 4 |
| Report cards (backend data) | Implemented | 4 |
| Role-specific dashboards with Recharts | Implemented | 6 (stats API implemented in 4) |
| Announcements | Optional | 8 |
| Fee management | Optional | 8 |
| CSV import | Optional | 8 |
| PDF report-card export | Optional | 8 |

## C. Database

- [x] Database named `student_management_system`
- [x] Required tables: users, students, teachers, courses, subjects, attendance, marks, fees, announcements
- [x] Junction tables: teacher_subjects, student_subjects
- [x] Primary keys, foreign keys, unique constraints, indexes
- [x] Duplicate attendance prevention
- [x] CHECK constraints for marks and user/profile consistency
- [ ] Seed/development data (Phase 8)

## D. Backend Architecture

- [x] Package structure defined
- [x] Maven/Spring Boot configuration
- [x] Environment-based configuration
- [x] Entities, repositories, DTOs, mappers (Phase 2)
- [x] Global exception handling (Phase 2)
- [x] CORS and OpenAPI configuration beans (Phase 2)
- [x] JWT + Spring Security (Phase 3)
- [x] Authentication unit tests (Phase 3)
- [x] Service unit tests for academic feature modules (Phase 4)
- [ ] Swagger annotations (Phase 8)

## E. Frontend Architecture

- [x] Vite + React shell
- [x] MUI bootstrap theme (extracted in Phase 5)
- [x] React Router public and protected route tree (Phase 5)
- [x] Axios instance and JWT interceptor (Phase 5)
- [x] 401 handling that skips failed login requests (Phase 5)
- [x] Auth context and protected routes (Phase 5)
- [x] Reusable components (Phase 5)
- [x] Basic login page and dashboard shell (Phase 5)
- [x] Validated login form with show/hide password (Phase 6)
- [x] Role-specific dashboard with Recharts (Phase 6)
- [x] Required feature pages with real data (Phase 6)
- [x] Central resource API layer and form/formatting helpers (Phase 6)

## F. Required Pages

1. Login
2. Admin Dashboard
3. Teacher Dashboard
4. Student Dashboard
5. Students List
6. Add Student
7. Edit Student
8. Student Details
9. Teachers
10. Courses
11. Subjects
12. Attendance
13. Marks
14. Results
15. Profile

## G. API Endpoints

See `documentation/API_ENDPOINTS.md`.

## H. Security Rules

- Never expose JPA entities directly.
- Never expose passwords or JWT secrets.
- Students must only access their own academic records.
- Teachers must only access assigned subjects and authorized student records.
- Backend authorization is mandatory even when frontend routes are protected.
- Validate all incoming requests.

## I. Documentation Deliverables

- [x] Initial README
- [x] Initial ARCHITECTURE
- [x] Database design document
- [x] Backend foundation document
- [x] Backend core modules document
- [x] Authentication document
- [x] Development checklist
- [x] Frontend foundation document
- [x] Frontend modules document
- [x] Integration testing document
- [x] Postman collection
- [x] Swagger/OpenAPI enrichment
- [x] Development sample data
- [x] Final README

## J. Phase Status

| Phase | Name | Status |
|---:|---|---|
| 1 | Project Foundation | Complete |
| 2 | Backend Foundation | Complete |
| 3 | Authentication | Complete |
| 4 | Core Backend Modules | Complete |
| 5 | Frontend Foundation | Complete |
| 6 | Frontend Modules | Complete |
| 7 | Integration and Testing | Complete |
| 8 | Final Documentation | Complete |
| P1 | Password and Profile Self-Service | Complete |
| P2 | PDF, CSV, Fees, Announcements, WebSocket Notifications | Complete |

**Status:** All planned phases and both enhancement rounds are complete. Optional endpoints initially deferred in Phase 8 (fees API, announcements API, CSV import/export, PDF export) were implemented in P2, together with live WebSocket notifications.
