-- =============================================================================
-- Student Management System - Development Sample Data
-- Run this AFTER database/schema.sql on a fresh development database.
--
-- Security note:
--   The users.password_hash column contains BCrypt hashes only.
--   Development plaintext passwords are documented in
--   documentation/DEVELOPMENT_DATA.md. Never use these accounts in production.
-- =============================================================================

USE student_management_system;

-- -----------------------------------------------------------------------------
-- 1. Courses
-- -----------------------------------------------------------------------------
INSERT INTO courses (id, code, name, description, duration_years, status) VALUES
  (1, 'CSE', 'Computer Science and Engineering', 'Bachelor of CSE program', 4, 'ACTIVE'),
  (2, 'EEE', 'Electrical and Electronic Engineering', 'Bachelor of EEE program', 4, 'ACTIVE');

-- -----------------------------------------------------------------------------
-- 2. Students
-- -----------------------------------------------------------------------------
INSERT INTO students
  (id, roll_number, full_name, email, date_of_birth, gender, phone, address, admission_date, status, course_id)
VALUES
  (1, 'CSE-2026-001', 'Ayesha Rahman', 'student@sms.local', '2005-02-14', 'FEMALE',
   '01700000001', 'Dhaka, Bangladesh', '2026-01-10', 'ACTIVE', 1),
  (2, 'CSE-2026-002', 'Rahim Ahmed', 'student2@sms.local', '2004-11-03', 'MALE',
   '01700000002', 'Chattogram, Bangladesh', '2026-01-12', 'ACTIVE', 1),
  (3, 'EEE-2026-001', 'Karim Hassan', 'student3@sms.local', '2005-06-21', 'MALE',
   '01700000003', 'Sylhet, Bangladesh', '2026-01-15', 'ACTIVE', 2);

-- -----------------------------------------------------------------------------
-- 3. Teachers
-- -----------------------------------------------------------------------------
INSERT INTO teachers
  (id, teacher_code, full_name, email, phone, department, employment_status, hire_date)
VALUES
  (1, 'T-001', 'Dr. Md. Anwarul Islam', 'teacher@sms.local', '01800000001',
   'CSE', 'ACTIVE', '2018-08-01'),
  (2, 'T-002', 'Fatima Khan', 'teacher2@sms.local', '01800000002',
   'EEE', 'ACTIVE', '2020-03-15');

-- -----------------------------------------------------------------------------
-- 4. Login users
--    BCrypt hashes were generated with BCryptPasswordEncoder strength 10.
--    See documentation/DEVELOPMENT_DATA.md for the development passwords.
-- -----------------------------------------------------------------------------
INSERT INTO users (id, email, password_hash, role, enabled, student_id, teacher_id) VALUES
  (1, 'admin@sms.local',
   '$2a$10$hEK.XTOBz1QhJtAyFpE5V.cqmretCiXIqT3sX/3jddm75ZQbDxSX.',
   'ADMIN', TRUE, NULL, NULL),

  (2, 'teacher@sms.local',
   '$2a$10$f1sPeBTSqintPvzsugIBBeqcdg.HAhOysVdaOPJOZ4mKrpbHmXpra',
   'TEACHER', TRUE, NULL, 1),

  (3, 'teacher2@sms.local',
   '$2a$10$f1sPeBTSqintPvzsugIBBeqcdg.HAhOysVdaOPJOZ4mKrpbHmXpra',
   'TEACHER', TRUE, NULL, 2),

  (4, 'student@sms.local',
   '$2a$10$jzIFL/mWJOIr3yweHBB/KO3E5zM22/7stwQrjJED3hPhGoxJvLI5O',
   'STUDENT', TRUE, 1, NULL),

  (5, 'student2@sms.local',
   '$2a$10$jzIFL/mWJOIr3yweHBB/KO3E5zM22/7stwQrjJED3hPhGoxJvLI5O',
   'STUDENT', TRUE, 2, NULL),

  (6, 'student3@sms.local',
   '$2a$10$jzIFL/mWJOIr3yweHBB/KO3E5zM22/7stwQrjJED3hPhGoxJvLI5O',
   'STUDENT', TRUE, 3, NULL);

-- -----------------------------------------------------------------------------
-- 5. Subjects
-- -----------------------------------------------------------------------------
INSERT INTO subjects (id, code, name, description, course_id, semester, credits, status) VALUES
  (1, 'CSE-301', 'Database Systems', 'Relational databases and SQL', 1, 3, 3, 'ACTIVE'),
  (2, 'CSE-302', 'Operating Systems', 'Processes, memory, and file systems', 1, 3, 3, 'ACTIVE'),
  (3, 'EEE-201', 'Circuit Theory', 'Basic electrical circuits', 2, 2, 3, 'ACTIVE'),
  (4, 'CSE-201', 'Data Structures', 'Lists, trees, and graphs', 1, 2, 4, 'ACTIVE');

-- -----------------------------------------------------------------------------
-- 6. Teacher assignments for academic year 2026-2027
-- -----------------------------------------------------------------------------
INSERT INTO teacher_subjects (teacher_id, subject_id, academic_year) VALUES
  (1, 1, '2026-2027'),
  (1, 2, '2026-2027'),
  (1, 4, '2026-2027'),
  (2, 3, '2026-2027');

-- -----------------------------------------------------------------------------
-- 7. Student enrollments for academic year 2026-2027
-- -----------------------------------------------------------------------------
INSERT INTO student_subjects
  (student_id, subject_id, academic_year, semester, enrollment_status)
VALUES
  (1, 1, '2026-2027', 3, 'ENROLLED'),
  (1, 2, '2026-2027', 3, 'ENROLLED'),
  (1, 4, '2026-2027', 2, 'ENROLLED'),
  (2, 1, '2026-2027', 3, 'ENROLLED'),
  (2, 2, '2026-2027', 3, 'ENROLLED'),
  (2, 4, '2026-2027', 2, 'ENROLLED'),
  (3, 3, '2026-2027', 2, 'ENROLLED');

-- -----------------------------------------------------------------------------
-- 8. Attendance
-- -----------------------------------------------------------------------------
INSERT INTO attendance
  (id, student_id, subject_id, attendance_date, status, remarks, marked_by_teacher_id)
VALUES
  (1, 1, 1, '2026-09-01', 'PRESENT', 'Introduced SQL constraints', 1),
  (2, 1, 1, '2026-09-02', 'PRESENT', 'Join queries', 1),
  (3, 1, 1, '2026-09-03', 'LATE', 'Arrived 10 minutes late', 1),
  (4, 1, 1, '2026-09-04', 'ABSENT', 'No explanation submitted', 1),
  (5, 2, 1, '2026-09-01', 'PRESENT', 'Introduced SQL constraints', 1),
  (6, 2, 1, '2026-09-02', 'ABSENT', 'Sick leave', 1),
  (7, 3, 3, '2026-09-01', 'PRESENT', 'Kirchhoff laws', 2);

-- -----------------------------------------------------------------------------
-- 9. Marks
-- -----------------------------------------------------------------------------
INSERT INTO marks
  (id, student_id, subject_id, examination_type, marks_obtained, maximum_marks,
   exam_date, academic_year, semester, remarks, recorded_by_teacher_id)
VALUES
  (1, 1, 1, 'INTERNAL',   17.00, 20.00, '2026-09-20', '2026-2027', 3, 'Quiz 1', 1),
  (2, 1, 1, 'ASSIGNMENT', 18.00, 20.00, '2026-09-25', '2026-2027', 3, 'ER diagram', 1),
  (3, 1, 1, 'MIDTERM',    35.00, 40.00, '2026-10-10', '2026-2027', 3, 'Midterm test', 1),
  (4, 1, 1, 'FINAL',      78.00, 100.00,'2026-11-20', '2026-2027', 3, 'Final exam', 1),

  (5, 1, 2, 'INTERNAL',   16.00, 20.00, '2026-09-22', '2026-2027', 3, 'Quiz 1', 1),
  (6, 1, 2, 'ASSIGNMENT', 18.00, 20.00, '2026-09-28', '2026-2027', 3, 'Scheduling sheet', 1),
  (7, 1, 2, 'MIDTERM',    32.00, 40.00, '2026-10-12', '2026-2027', 3, 'Midterm test', 1),
  (8, 1, 2, 'FINAL',      70.00, 100.00,'2026-11-22', '2026-2027', 3, 'Final exam', 1),

  (9,  2, 1, 'INTERNAL',   15.00, 20.00, '2026-09-20', '2026-2027', 3, 'Quiz 1', 1),
  (10, 2, 1, 'ASSIGNMENT', 17.00, 20.00, '2026-09-25', '2026-2027', 3, 'ER diagram', 1),
  (11, 2, 1, 'MIDTERM',    30.00, 40.00, '2026-10-10', '2026-2027', 3, 'Midterm test', 1),
  (12, 2, 1, 'FINAL',      65.00, 100.00,'2026-11-20', '2026-2027', 3, 'Final exam', 1),

  (13, 3, 3, 'INTERNAL',   16.00, 20.00, '2026-09-21', '2026-2027', 2, 'Quiz 1', 2),
  (14, 3, 3, 'ASSIGNMENT', 17.00, 20.00, '2026-09-27', '2026-2027', 2, 'Circuit sheet', 2),
  (15, 3, 3, 'MIDTERM',    31.00, 40.00, '2026-10-11', '2026-2027', 2, 'Midterm test', 2),
  (16, 3, 3, 'FINAL',      68.00, 100.00,'2026-11-21', '2026-2027', 2, 'Final exam', 2);

-- -----------------------------------------------------------------------------
-- 10. Fees
-- -----------------------------------------------------------------------------
INSERT INTO fees
  (id, student_id, fee_type, amount, due_date, paid_date, status,
   invoice_number, transaction_reference, remarks)
VALUES
  (1, 1, 'TUITION', 5000.00, '2026-10-31', NULL, 'PENDING',
   'INV-2026-0001', NULL, ' semester 1 dues'),
  (2, 2, 'TUITION', 5000.00, '2026-09-30', '2026-09-28', 'PAID',
   'INV-2026-0002', 'TXN-1002', 'Paid by bank transfer'),
  (3, 3, 'LAB', 4500.00, '2026-08-31', NULL, 'OVERDUE',
   'INV-2026-0003', NULL, 'Lab fee pending');

-- -----------------------------------------------------------------------------
-- 11. Announcements
-- -----------------------------------------------------------------------------
INSERT INTO announcements
  (id, title, content, target_role, course_id, created_by_user_id,
   published_at, expires_at, status)
VALUES
  (1, 'Welcome to academic year 2026-2027',
   'Classes start on 1 September 2026. Check your subject enrollment.',
   'ALL', NULL, 1, '2026-09-01 09:00:00', '2026-12-31 23:59:59', 'PUBLISHED'),

  (2, 'CSE department seminar',
   'A seminar on database indexing will be held in the main auditorium.',
   'STUDENT', 1, 1, '2026-09-10 10:00:00', '2026-10-10 17:00:00', 'PUBLISHED'),

  (3, 'Faculty meeting agenda',
   'Draft agenda for the next faculty meeting.',
   'TEACHER', NULL, 1, NULL, NULL, 'DRAFT');

-- -----------------------------------------------------------------------------
-- Verification queries
-- -----------------------------------------------------------------------------
-- SELECT COUNT(*) AS users FROM users;                 -- expect 6
-- SELECT COUNT(*) AS students FROM students;           -- expect 3
-- SELECT COUNT(*) AS teachers FROM teachers;           -- expect 2
-- SELECT COUNT(*) AS subjects FROM subjects;           -- expect 4
-- SELECT COUNT(*) AS attendance FROM attendance;       -- expect 7
-- SELECT COUNT(*) AS marks FROM marks;                 -- expect 16
-- SELECT role, email FROM users ORDER BY id;
