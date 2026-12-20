# Database Design – student_management_system

## 1. Design Principles

- MySQL 8 with InnoDB engine for foreign key support.
- `utf8mb4` character set and `utf8mb4_0900_ai_ci` collation.
- Surrogate `BIGINT` primary keys for stable joins.
- Natural/business identifiers (`roll_number`, `code`, `email`) protected by unique constraints.
- Explicit indexes on foreign keys and frequently filtered columns.
- No plaintext passwords: `users.password_hash` stores BCrypt hashes only.
- CHECK constraints require MySQL 8.0.16 or newer.
- Timestamps on all mutable tables for dashboard "recent activity" queries.

## 2. Table Reference

### 2.1 `users`

Stores authentication identity and role.

| Column | Type | Notes |
|---|---|---|
| `id` | BIGINT PK | Internal user ID |
| `email` | VARCHAR(255) UNIQUE | Login identifier |
| `password_hash` | VARCHAR(255) | BCrypt hash, never plaintext |
| `role` | ENUM('ADMIN','TEACHER','STUDENT') | Authorization role |
| `enabled` | BOOLEAN | Allows disabling accounts |
| `student_id` | BIGINT UNIQUE NULL | Link to `students.id` for student accounts |
| `teacher_id` | BIGINT UNIQUE NULL | Link to `teachers.id` for teacher accounts |
| `last_login_at` | DATETIME NULL | Audit information |

Constraint `chk_users_profile` enforces:

- ADMIN: both profile IDs are `NULL`.
- STUDENT: `student_id` is set and `teacher_id` is `NULL`.
- TEACHER: `teacher_id` is set and `student_id` is `NULL`.

This prevents one user account from being attached to two profiles.

### 2.2 `students`

Student profile and admission data.

- `roll_number` and `email` are unique.
- `course_id` is a required FK to `courses.id` with `ON DELETE RESTRICT`.
- Status: `ACTIVE`, `INACTIVE`, `GRADUATED`, `SUSPENDED`.
- Indexed on name, course, and status for search/filter operations.

### 2.3 `teachers`

Teacher profile and employment data.

- `teacher_code` and `email` are unique.
- Department and phone are indexed for filtering.
- Employment status: `ACTIVE`, `INACTIVE`, `ON_LEAVE`, `TERMINATED`.

### 2.4 `courses`

Academic programs.

- Unique `code` and `name` index.
- `duration_years` constrained between 1 and 6.
- `ON DELETE RESTRICT` from students/subjects prevents accidental deletion of a course in use.

### 2.5 `subjects`

Subjects belong to one course and one semester.

- Unique global `code`.
- Unique `(course_id, code)` and `(course_id, semester, name)`.
- `credits` constrained between 1 and 10.
- FK to `courses.id` with `ON DELETE RESTRICT`.

### 2.6 `teacher_subjects`

Junction table for teacher-to-subject assignments.

- Primary key: `(teacher_id, subject_id, academic_year)`.
- Supports the same teacher/subject pair in different academic years.
- Both FKs use `ON DELETE CASCADE`.
- Indexed by `subject_id` for "teachers assigned to this subject" queries.

### 2.7 `student_subjects`

Junction table for student enrollments.

- Primary key: `(student_id, subject_id, academic_year)`.
- Additional unique key `(student_id, subject_id)` is referenced by attendance and marks.
- Enrollment status: `ENROLLED`, `COMPLETED`, `DROPPED`.
- Both FKs use `ON DELETE CASCADE`.

### 2.8 `attendance`

One record per student, subject, and date.

- Unique key `uk_attendance_once (student_id, subject_id, attendance_date)` prevents duplicates.
- Status: `PRESENT`, `ABSENT`, `LATE`.
- `marked_by_teacher_id` references `teachers.id` with `ON DELETE SET NULL`.
- Composite FK `(student_id, subject_id)` references `student_subjects`, ensuring attendance is recorded only for enrolled subjects.
- Indexes: student/subject/date, date, status, and teacher.

### 2.9 `marks`

Examination marks per student, subject, type, and academic year.

- Examination type: `INTERNAL`, `ASSIGNMENT`, `MIDTERM`, `FINAL`.
- Unique key prevents duplicate marks for the same assessment.
- CHECK constraints ensure `maximum_marks > 0` and `0 <= marks_obtained <= maximum_marks`.
- Composite FK `(student_id, subject_id)` references `student_subjects`.
- `recorded_by_teacher_id` uses `ON DELETE SET NULL`.

### 2.10 `fees`

Fee records for students.

- Unique `invoice_number` and optional unique `transaction_reference`.
- Status: `PENDING`, `PAID`, `OVERDUE`, `WAIVED`.
- Amount must be greater than zero.
- FK to `students.id` with `ON DELETE CASCADE`.

### 2.11 `announcements`

Announcements targeted by role and optionally by course.

- Target roles: `ALL`, `ADMIN`, `TEACHER`, `STUDENT`.
- Status: `DRAFT`, `PUBLISHED`, `ARCHIVED`.
- `course_id` is nullable; `NULL` means all courses.
- `created_by_user_id` uses `ON DELETE SET NULL`.
- CHECK ensures `expires_at` is after `published_at` when both are present.

## 3. Relationship Summary

| Relationship | Cardinality | Implemented by |
|---|---|---|
| Course → Students | 1:N | `students.course_id` |
| Course → Subjects | 1:N | `subjects.course_id` |
| Teacher ↔ Subjects | M:N | `teacher_subjects` |
| Student ↔ Subjects | M:N | `student_subjects` |
| Student → Attendance | 1:N | `attendance.student_id` |
| Subject → Attendance | 1:N | `attendance.subject_id` |
| Student → Marks | 1:N | `marks.student_id` |
| Subject → Marks | 1:N | `marks.subject_id` |
| Student → Fees | 1:N | `fees.student_id` |
| User → Student profile | 1:1 | `users.student_id` UNIQUE FK |
| User → Teacher profile | 1:1 | `users.teacher_id` UNIQUE FK |

## 4. Referential Integrity Decisions

| Child table | Parent | Delete behavior | Reason |
|---|---|---|---|
| `students` | `courses` | RESTRICT | Prevent deleting a course with enrolled students |
| `subjects` | `courses` | RESTRICT | Prevent deleting a course with subjects |
| `users` | `students` | CASCADE | Deleting a student removes its login identity |
| `users` | `teachers` | CASCADE | Deleting a teacher removes its login identity |
| `teacher_subjects` | teachers/subjects | CASCADE | Assignment is meaningless without either side |
| `student_subjects` | students/subjects | CASCADE | Enrollment is meaningless without either side |
| `attendance` | students/subjects/enrollment | CASCADE | Child academic records follow the student |
| `attendance` | teacher | SET NULL | Preserve history if a teacher account is removed |
| `marks` | teacher | SET NULL | Preserve history if a teacher account is removed |
| `fees` | student | CASCADE | Fee records follow the student |
| `announcements` | course/user | SET NULL | Keep announcement history |

## 5. Index Strategy

- Foreign key columns are indexed to speed joins and cascade operations.
- `roll_number`, `email`, `teacher_code`, and subject/course `code` are unique indexes.
- `name`, `status`, `date`, and `attendance_date` columns are indexed for list/search screens.
- Composite attendance unique index doubles as the most important query index.

## 6. Query Examples

### Attendance percentage for one student

```sql
SELECT
  s.id,
  s.full_name,
  SUM(a.status = 'PRESENT') AS present_days,
  SUM(a.status = 'LATE') AS late_days,
  COUNT(*) AS total_days,
  ROUND(
    (SUM(a.status = 'PRESENT') + 0.5 * SUM(a.status = 'LATE')) / COUNT(*) * 100,
    2
  ) AS attendance_percentage
FROM students s
LEFT JOIN attendance a ON a.student_id = s.id
WHERE s.id = ?
GROUP BY s.id, s.full_name;
```

### Subject-wise average performance

```sql
SELECT
  sub.name AS subject,
  ROUND(AVG(m.marks_obtained / m.maximum_marks * 100), 2) AS average_percentage
FROM marks m
JOIN subjects sub ON sub.id = m.subject_id
GROUP BY sub.id, sub.name
ORDER BY average_percentage DESC;
```

## 7. Notes for Implementation

- Hibernate `ddl-auto=update` is for development only. The canonical schema remains `database/schema.sql`.
- Java enums should use the exact uppercase names used in this document.
- Service layer must perform authorization checks before returning student or teacher academic data.
- GPA calculation belongs in a backend service, using the scale documented in `ARCHITECTURE.md`.
