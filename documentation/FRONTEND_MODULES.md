# Frontend Modules (Phase 6)

> Phase 6 document with P1/P2 additions listed in Section 9. The current API contract is in `API_ENDPOINTS.md`.

## 1. Purpose

Phase 6 replaces the Phase 5 placeholder screens with real, API-backed pages.

It adds:

- A polished login form with validation and a show/hide password button
- Role-aware dashboards with statistics cards and a Recharts chart
- Student list, add, edit, delete, search, sort, pagination, and details
- Teacher list, add, edit, delete, search, sort, and pagination
- Course and subject management
- Teacher assignment and student enrollment for subjects
- Attendance and marks screens
- Report-card / results screens
- A profile screen; P1 later added limited contact editing and password change
- Shared API, form, formatting, and loading helpers

Phase 6 only called the APIs created in Phases 3 and 4. Later P1/P2 work added profile/password endpoints, PDF, CSV, Fees, Announcements, and WebSocket notifications.

## 2. Beginner-friendly run instructions

Open a terminal in this folder:

```text
D:\Student Management\student-management-system\frontend
```

Run these commands:

```bash
copy .env.example .env
npm install
npm run dev
```

Then open:

```text
http://localhost:5173
```

You do **not** need MySQL or the backend to build the frontend or see the login screen.

To actually log in and load data, you need all of these:

1. MySQL database created from `database/schema.sql`
2. Backend running on `http://localhost:8080`
3. A user row in the database with a BCrypt password hash

Development accounts are still planned for Phase 8. No real passwords are stored in this frontend.

## 3. What changed from Phase 5

| Area | Phase 5 | Phase 6 |
|---|---|---|
| Login | Basic form | Validated form with show/hide password and clear error messages |
| Dashboard | Shell with quick links | Real statistics cards and chart from `/dashboard/stats` |
| Feature pages | Placeholders | Real tables, dialogs, filters, and forms |
| API calls | Auth only | One shared file for every resource API |
| Forms | Simple inputs | React Hook Form with field validation |
| Data loading | Repeated page logic | Shared `useRequest` helper with loading, error, and retry |
| Page loading | All pages in one bundle | Pages are lazy-loaded to keep the first screen small |

## 4. Central API layer

All resource calls live in `frontend/src/api/resources.js`.

| API group | Used by | Main calls |
|---|---|---|
| `dashboardApi` | Dashboard | `stats()` |
| `studentApi` | Students, details, references | list, get, create, update, delete |
| `teacherApi` | Teachers, subject assignments, references | list, get, create, update, delete |
| `courseApi` | Courses, subject form options | list, get, create, update, delete |
| `subjectApi` | Subjects and assignments | list, get, create, update, delete, teachers, students, assign, enroll, unassign, unenroll |
| `attendanceApi` | Attendance | by student, by subject, summary, create, update, delete |
| `markApi` | Marks | by student, by subject, create, update, delete |
| `resultApi` | Results | report card |

The helper `unwrap()` reads the backend `ApiResponse<T>` envelope and returns only `data`. If `success` is false, it throws a useful error message.

Authentication calls remain in `frontend/src/api/authApi.js`:

- `POST /auth/login`
- `GET /auth/me`
- `POST /auth/logout`

No new endpoints were invented in Phase 6.

## 5. Shared helpers and components

### Helpers

| File | Purpose |
|---|---|
| `utils/academic.js` | Status, gender, exam type, semester, and academic-year options |
| `utils/form.js` | Converts form strings into safe request values |
| `utils/formatters.js` | Date, date-time, number, and currency display formatting |
| `utils/api.js` | Turns Axios and backend errors into readable messages |
| `hooks/useRequest.js` | Handles loading, error, data, and retry for API-backed pages |

### Reusable UI

| Component | Purpose |
|---|---|
| `DataTable` | Table with controlled pagination and sorting hooks |
| `FormDialog` | Consistent add/edit popup |
| `ConfirmDialog` | Delete and remove confirmation popup |
| `ErrorAlert` | Error message with retry button |
| `EmptyState` | Friendly empty result message |
| `StatCard` | Dashboard statistic card |
| `StatusChip` | Colored status label |
| `PageHeader` | Consistent page title, subtitle, and actions |
| `LoadingScreen` | Loading indicator used by pages and lazy routes |

## 6. Route and page map

All paths are defined in `frontend/src/utils/routes.js`.

| Path | Who can open it | What it does |
|---|---|---|
| `/login` | Signed-out users only | Validated login form |
| `/dashboard` | Admin, Teacher, Student | Role-specific statistics and chart |
| `/students` | Admin, Teacher | Student list with CRUD |
| `/students/:id` | Admin, Teacher, Student | Student details; students can open their own record |
| `/teachers` | Admin | Teacher list with CRUD |
| `/courses` | Admin, Teacher, Student | Course list; Admin manages courses |
| `/subjects` | Admin, Teacher, Student | Subject list; Admin manages subjects and assignments |
| `/attendance` | Admin, Teacher, Student | Attendance management or own read-only records |
| `/marks` | Admin, Teacher, Student | Marks management or own read-only records |
| `/results` | Admin, Student | Report card lookup and PDF download; Teacher sees an explanation instead |
| `/fees` | Admin, Student | Admin invoice management; Student read-only own invoices |
| `/announcements` | Admin, Teacher, Student | Admin publishing; role/course-filtered notices for others |
| `/profile` | Admin, Teacher, Student | Current-user details, contact editing, and password change |
| `/unauthorized` | Signed-in users | Access denied page |
| `*` | Anyone | Not found page |

`AppRoutes.jsx` lazy-loads each page with `React.lazy` and shows `LoadingScreen` while the page file is downloading.

## 7. Page guide

### Login page

- Uses React Hook Form.
- Checks that email and password are present.
- Checks the email format.
- Has a show/hide password button.
- Shows server errors on the form without logging the user out.
- Sends the user back to the page they originally requested after a successful login.

### Dashboard

Calls `/dashboard/stats` and shows different cards for each role:

- **Admin:** users, students, teachers, courses, subjects, pending fees, announcements
- **Teacher:** assigned subjects, assigned students, marks recorded, attendance percentage
- **Student:** enrolled subjects, marks recorded, attendance percentage

The chart is built with Recharts. If there is no chart data, the page shows a friendly empty state.

### Students

- Server-backed search, pagination, and sorting.
- Columns: roll number, name, email, course, status, and admission date.
- Admin and Teacher can add, edit, and delete.
- Add/edit uses exact `StudentRequest` field names.
- Delete asks for confirmation first.
- The detail page shows safe response fields only.

### Teachers

- Admin-only page.
- Server-backed search, pagination, and sorting.
- Add/edit form validates teacher code, name, email, department, employment status, and hire date.

### Courses

- Everyone can view the list.
- Only Admin sees Add, Edit, and Delete.
- Form validates code, name, description, duration, and status.

### Subjects

- Everyone can view a list scoped by the backend to their role.
- Only Admin sees Add, Edit, Delete, and Assignments.
- The form loads course options from the course API.
- The Assignments dialog has two tabs:
  - Assigned Teachers
  - Enrolled Students

Assigning a teacher sends only `academicYear`. Enrolling a student sends `academicYear`, `semester`, and `enrollmentStatus`. Removing an assignment or enrollment asks for confirmation.

### Attendance

- Admin and Teacher choose a subject and can filter by date.
- Admin and Teacher can add, edit, and delete attendance records.
- Students see only their own records without action buttons.
- The summary panel calls the attendance summary API and shows totals and percentage.
- The form uses exact request fields: `studentId`, `subjectId`, `attendanceDate`, `status`, and `remarks`.

### Marks

- Admin and Teacher choose a subject and manage marks.
- Students see only their own marks.
- The form uses exact request fields such as `examinationType`, `marksObtained`, `maximumMarks`, `examDate`, `academicYear`, `semester`, and `remarks`.
- Percentages and grades shown in the UI come from backend data. The frontend does not invent grading rules.

### Results

- Admin selects a student, academic year, and semester.
- Students automatically use their own linked student ID.
- Teachers do not call the report-card endpoint. They see a short explanation because backend rules allow Admin and the record owner only.
- The page shows subject rows, grades, GPA, totals, and overall percentage from the backend response.

### Profile

- Calls `/auth/me` for identity and `/api/profile/me` for editable contact fields.
- Shows role, email, account status, linked student/teacher IDs, and timestamps.
- Students edit phone/address; teachers edit phone/department; Admins get the read-only identity view.
- The Change password dialog calls `/api/auth/change-password`.

## 8. Security notes

- Frontend role checks hide buttons and routes. They improve user experience but are **not** the security boundary.
- Backend role and record-level authorization remain mandatory.
- Students can only see their own attendance, marks, and report card because the backend enforces ownership.
- Teachers can only work with assigned subjects and their enrolled students because the backend enforces that rule.
- No JWT secret, database password, or user password is stored in the frontend.
- The browser stores only `sms.token` and `sms.user` in `localStorage`.

## 9. P1/P2 additions

These features were intentionally absent in Phase 6 and were added after the backend endpoints existed:

- P1: Profile contact editing and change-password dialog; Admin password reset on the Users page.
- P2: Admin-managed Fees page with Student read-only view.
- P2: Announcements page with Admin create/edit/delete and role/course-filtered lists for other roles.
- P2: CSV export for Admin/Teacher and CSV import for Admin on the Students page.
- P2: PDF report-card download on the Results page.
- P2: Live notification snackbar from `/ws/notifications?token=<JWT>`, with automatic reconnect.

The WebSocket URL is built from `VITE_API_BASE_URL`, so only one frontend environment variable needs to change when the API is deployed.

## 10. Verification completed

The following command was run successfully:

```bash
npm run build
```

Vite 5.4.21 transformed 1379 modules, produced the production bundle, and completed without the previous large-chunk warning. Pages are split into smaller files with `React.lazy`.

The built app was also opened in the in-app preview browser:

- The login screen rendered correctly.
- The email, password, show/hide, and sign-in controls were visible.
- No React runtime error appeared.
- The custom `favicon.svg` loaded successfully.

A login request is expected to fail while the backend and MySQL are not running. That does not affect the frontend build.

## 11. What came next

Phase 7 verified the full system where a real database was not required:

- Role rules were checked with MockMvc
- Database relationships were checked with an in-memory H2 test database
- The production frontend build and responsive login layout were checked
- One role-path mismatch was found and fixed

See `INTEGRATION_TESTING.md` for the full Phase 7 record.

Real MySQL login with development user records is still planned for Phase 8. Stop after Phase 7 and wait for the explicit instruction `NEXT`.
