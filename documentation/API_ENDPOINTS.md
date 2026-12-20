# REST API Contract

Base URL: `http://localhost:8080/api`

**Current status:** the academic endpoints below plus the Phase 1 profile/password endpoints and
Phase 2 reporting, CSV, Fees, Announcements, and live notifications are implemented. All JSON responses
use the `ApiResponse<T>` success envelope; errors use the standard `ErrorResponse` shape at the end of this file.
PDF and CSV downloads return raw binary files instead of the JSON envelope.

Example success response:

```json
{
  "success": true,
  "message": "Student created",
  "data": { "id": 1 },
  "timestamp": "2026-12-18T10:00:00"
}
```

## 1. Authentication (Phase 3)

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Login with email/password and receive a JWT |
| GET | `/api/auth/me` | Authenticated | Current user profile without password data |
| POST | `/api/auth/logout` | Authenticated | Client-side token invalidation acknowledgement |
| POST | `/api/auth/change-password` | Authenticated | Change your own password (requires current password) |

Send the token on later requests as `Authorization: Bearer <token>`.

`POST /api/auth/change-password` body:

```json
{
  "currentPassword": "OldPassword@123",
  "newPassword": "NewPassword@123"
}
```

The new password must be 8-72 characters and different from the current one. It is stored only as a BCrypt hash.

## 1a. User Accounts (Admin-only)

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/api/users` | Admin | List accounts (safe fields only; no hashes) |
| POST | `/api/users` | Admin | Create a login account |
| PUT | `/api/users/{id}/password` | Admin | Set a temporary password for another account |

`GET /api/users` accepts `search`, `page`, `size`, `sortBy`, and `direction`. Allowed sort fields are `id`, `email`, `role`, and `createdAt`.

`POST /api/users` body:

```json
{
  "email": "student@example.com",
  "password": "Student@123",
  "role": "STUDENT",
  "studentId": 3,
  "enabled": true
}
```

Rules:

- Password must be 8-72 characters and is stored only as a BCrypt hash. No API response contains it.
- `STUDENT` requires `studentId`; `TEACHER` requires `teacherId`; `ADMIN` requires neither.
- A profile can have only one account, and a login email can be used only once.
- Emails are trimmed and lowercased. Disable an account by sending `"enabled": false`.
- `PUT /api/users/{id}/password` body: `{"password": "TempPassword@123"}` (8-72 characters). Use this when a user forgets their password; give the temporary password to them privately.

## 1b. Self-service Profile

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| PUT | `/api/profile/me` | Authenticated | Update limited contact fields on your linked profile |

Students may change `phone` and `address`; teachers may change `phone` and `department`. Admin accounts have no linked profile, so this endpoint returns `400` for them. Role, email, marks, and enrollment data cannot be changed here. The response is a safe `UserResponse` (no password hash).

## 2. Students (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/students` | Admin, Teacher |
| POST | `/api/students` | Admin |
| GET | `/api/students/{id}` | Admin, assigned Teacher, owner Student |
| PUT | `/api/students/{id}` | Admin |
| DELETE | `/api/students/{id}` | Admin |
| GET | `/api/students/export` | Admin, Teacher (raw CSV download) |
| POST | `/api/students/import` | Admin (multipart file upload) |

`GET /api/students` accepts `search`, `page` (default `0`), `size` (default `10`), `sortBy`, and `direction` (`asc`/`desc`). Allowed sort fields are `id`, `rollNumber`, `fullName`, `email`, `admissionDate`, and `createdAt`. Unknown sort fields fall back to `id`.

### Student CSV (Phase 2)

`GET /api/students/export` returns `text/csv;charset=UTF-8` with the header:
`rollNumber,fullName,email,dateOfBirth,gender,phone,address,admissionDate,status,courseId`.

`POST /api/students/import` accepts one multipart field named `file` (UTF-8 `.csv`). The first row must
contain those same headers. Dates use `YYYY-MM-DD`; `gender` and `status` must match backend enum values;
`courseId` may be either the numeric id or a course code such as `CSE`. Each row is validated and saved
independently: valid rows are created, invalid rows are skipped, and at most 20 error messages are returned
in this response shape (no student data is echoed back):

```json
{
  "success": true,
  "message": "CSV import finished",
  "data": { "imported": 2, "skipped": 1, "errors": ["Row 3: Invalid status: UNKNOWN"] }
}
```

## 3. Teachers (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/teachers` | Admin |
| POST | `/api/teachers` | Admin |
| GET | `/api/teachers/{id}` | Admin, owner Teacher |
| PUT | `/api/teachers/{id}` | Admin |
| DELETE | `/api/teachers/{id}` | Admin |

The list endpoint accepts the same pagination/query parameters as students.

## 4. Courses (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/courses` | Authenticated |
| POST | `/api/courses` | Admin |
| GET | `/api/courses/{id}` | Authenticated |
| PUT | `/api/courses/{id}` | Admin |
| DELETE | `/api/courses/{id}` | Admin |

## 5. Subjects (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/subjects` | Authenticated; Admin sees all, Teacher sees assigned, Student sees enrolled |
| POST | `/api/subjects` | Admin |
| GET | `/api/subjects/{id}` | Admin, assigned Teacher, enrolled Student |
| PUT | `/api/subjects/{id}` | Admin |
| DELETE | `/api/subjects/{id}` | Admin |
| GET | `/api/subjects/{subjectId}/teachers` | Admin, assigned Teacher, enrolled Student |
| GET | `/api/subjects/{subjectId}/students` | Admin, assigned Teacher, enrolled Student |
| DELETE | `/api/subjects/{subjectId}/teachers/{teacherId}` | Admin |
| DELETE | `/api/subjects/{subjectId}/students/{studentId}` | Admin |

### Teacher assignment

`POST /api/subjects/{subjectId}/teachers/{teacherId}` — Admin only.

```json
{ "academicYear": "2026-2027" }
```

### Student enrollment

`POST /api/subjects/{subjectId}/students/{studentId}` — Admin only.

```json
{
  "academicYear": "2026-2027",
  "semester": 1,
  "enrollmentStatus": "ENROLLED"
}
```

The student and subject must belong to the same course. Academic year uses `YYYY-YYYY`.

## 6. Attendance (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/attendance` | Admin, assigned Teacher |
| PUT | `/api/attendance/{id}` | Admin, assigned Teacher |
| DELETE | `/api/attendance/{id}` | Admin, assigned Teacher |
| GET | `/api/attendance/student/{id}` | Admin, assigned Teacher, owner Student |
| GET | `/api/attendance/subject/{id}?date=YYYY-MM-DD` | Admin, assigned Teacher |
| GET | `/api/attendance/summary?studentId=1&subjectId=2&from=...&to=...` | Admin, assigned Teacher, owner Student |

`subjectId`, `from`, and `to` are optional on the summary endpoint. Teachers only see records for subjects assigned to them. Duplicate attendance is rejected per student + subject + date.

Example attendance request:

```json
{
  "studentId": 5,
  "subjectId": 6,
  "attendanceDate": "2026-01-10",
  "status": "PRESENT",
  "remarks": "Regular class"
}
```

## 7. Marks and Results (Phase 4)

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/marks` | Admin, assigned Teacher |
| PUT | `/api/marks/{id}` | Admin, assigned Teacher |
| DELETE | `/api/marks/{id}` | Admin, assigned Teacher |
| GET | `/api/marks/student/{id}` | Admin, assigned Teacher, owner Student |
| GET | `/api/marks/subject/{id}` | Admin, assigned Teacher |
| GET | `/api/results/student/{id}` | Admin, assigned Teacher, owner Student |
| GET | `/api/results/report-card/{studentId}?academicYear=2026-2027&semester=1` | Admin, owner Student |
| GET | `/api/results/report-card/{studentId}/pdf?academicYear=2026-2027&semester=1` | Admin, owner Student (raw PDF download) |

Both `academicYear` and `semester` are optional on the report-card endpoint. If the year is omitted, the latest recorded year is used. The report card combines all examination components for a subject into one line, then calculates grade, grade points, GPA, totals, and overall percentage using backend rules.

Example marks request:

```json
{
  "studentId": 5,
  "subjectId": 6,
  "examinationType": "FINAL",
  "marksObtained": 85.00,
  "maximumMarks": 100.00,
  "examDate": "2026-04-10",
  "academicYear": "2026-2027",
  "semester": 1
}
```

Duplicate marks are rejected per student + subject + examination type + academic year. Marks obtained cannot exceed maximum marks, and the student must be enrolled in the subject.

### Grade scale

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

GPA is the credit-weighted average of grade points.

## 8. Dashboards (Phase 4)

| Method | Endpoint | Access | Response |
|---|---|---|---|
| GET | `/api/dashboard/stats` | Authenticated | Counters scoped to Admin, Teacher, or Student role |

Admin sees system totals, pending fees, and published announcements. Teacher sees assigned subjects, assigned students, marks recorded, and attendance percentage. Student sees enrolled subjects, marks recorded, and own attendance percentage.

## 9. Fees (Phase 2)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/fees` | Admin (all invoices), Student (own invoices only) |
| GET | `/api/fees/{id}` | Admin, owner Student |
| POST | `/api/fees` | Admin |
| PUT | `/api/fees/{id}` | Admin |
| DELETE | `/api/fees/{id}` | Admin |

The list accepts `search`, `page`, `size`, `sortBy`, and `direction`. Admin sort fields: `id`, `feeType`,
`amount`, `dueDate`, `status`, `invoiceNumber`, `createdAt`. Students are always restricted to their own
invoices, and opening another student's fee id returns `403`.

Example request:

```json
{
  "studentId": 3,
  "feeType": "Tuition",
  "amount": 12000.00,
  "dueDate": "2026-12-31",
  "paidDate": null,
  "status": "PENDING",
  "invoiceNumber": "INV-2026-001",
  "transactionReference": null,
  "remarks": null
}
```

Invoice numbers are unique. Creating or updating a fee sends a live notification to the linked student account.

## 10. Announcements (Phase 2)

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/announcements` | Authenticated (filtered by audience, status, date, and course) |
| GET | `/api/announcements/{id}` | Authenticated, if visible to your role/course |
| POST | `/api/announcements` | Admin |
| PUT | `/api/announcements/{id}` | Admin |
| DELETE | `/api/announcements/{id}` | Admin |

The list accepts `search` (title only), `page`, `size`, `sortBy`, `direction`, and an optional `courseId`.
Admin sort fields: `id`, `title`, `targetRole`, `status`, `publishedAt`, `expiresAt`, `createdAt`.
Non-admins only see `PUBLISHED` posts whose `publishedAt` has passed, whose `expiresAt` is still in the
future, targeted to `ALL` or their own role, and either course-free or for their course (students) or a
course they teach (teachers). Admin can save `DRAFT`, `PUBLISHED`, and `ARCHIVED` posts.

Example request:

```json
{
  "title": "Midterm schedule",
  "content": "Midterm exams start on 10 January.",
  "targetRole": "ALL",
  "courseId": null,
  "status": "PUBLISHED",
  "publishedAt": null,
  "expiresAt": "2027-01-20T00:00:00"
}
```

When a published post is saved, `publishedAt` is filled with the current time if omitted, and a live
notification is sent to the matching role(s).

## 11. Live Notifications (Phase 2)

Connect to `ws://localhost:8080/ws/notifications?token=<JWT>` (use `wss://` when the API is on HTTPS).
The JWT is validated during the handshake against the same user table used by REST. Invalid or expired
tokens are rejected. Each browser tab keeps one connection and receives JSON messages like:

```json
{
  "type": "MARK",
  "title": "Marks updated",
  "message": "Marks for Database Systems were updated.",
  "entityId": 12,
  "createdAt": "2026-12-19T18:30:00"
}
```

Messages are sent when marks or attendance are recorded/updated, when a fee invoice is created, and when
an announcement is published. Delivery is best-effort and never blocks the academic operation.
The frontend shows these as a small top-right snackbar and reconnects automatically after a drop.

## 12. Standard Error Response

```json
{
  "success": false,
  "timestamp": "2026-12-18T10:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You cannot access this student record",
  "path": "/api/students/12",
  "fieldErrors": {}
}
```

Common statuses: `400` validation/business rule, `401` missing or invalid token, `403` wrong role or record ownership, `404` not found, `409` duplicate, `500` unexpected error.

Implementation details may add endpoints as long as the authorization rules above are preserved.
