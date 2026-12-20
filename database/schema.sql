-- =============================================================================
-- Student Management System - Complete MySQL 8 Schema
-- Database: student_management_system
-- Requires MySQL 8.0.16+ for CHECK constraint enforcement.
--
-- This script is safe to re-run during development: it drops and recreates only
-- the tables owned by this project.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS student_management_system
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE student_management_system;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS fees;
DROP TABLE IF EXISTS marks;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS student_subjects;
DROP TABLE IF EXISTS teacher_subjects;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS teachers;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS courses;

SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------------------------------
-- 1. courses
-- -----------------------------------------------------------------------------
CREATE TABLE courses (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  code           VARCHAR(20)  NOT NULL COMMENT 'Short course code, e.g. CSE',
  name           VARCHAR(150) NOT NULL,
  description    VARCHAR(500) NULL,
  duration_years TINYINT UNSIGNED NOT NULL DEFAULT 4,
  status         ENUM('ACTIVE', 'INACTIVE', 'ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_courses_code (code),
  KEY idx_courses_name (name),
  KEY idx_courses_status (status),
  CONSTRAINT chk_courses_duration CHECK (duration_years BETWEEN 1 AND 6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 2. students
-- -----------------------------------------------------------------------------
CREATE TABLE students (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  roll_number    VARCHAR(50)  NOT NULL,
  full_name      VARCHAR(150) NOT NULL,
  email          VARCHAR(255) NOT NULL,
  date_of_birth  DATE         NOT NULL,
  gender         ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
  phone          VARCHAR(30)  NULL,
  address        VARCHAR(500) NULL,
  admission_date DATE         NOT NULL,
  status         ENUM('ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
  course_id      BIGINT       NOT NULL,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_students_roll_number (roll_number),
  UNIQUE KEY uk_students_email (email),
  KEY idx_students_full_name (full_name),
  KEY idx_students_course_id (course_id),
  KEY idx_students_status (status),
  KEY idx_students_admission_date (admission_date),
  CONSTRAINT fk_students_course
    FOREIGN KEY (course_id) REFERENCES courses (id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 3. teachers
-- -----------------------------------------------------------------------------
CREATE TABLE teachers (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  teacher_code      VARCHAR(50)  NOT NULL COMMENT 'Human-readable teacher/employee ID',
  full_name         VARCHAR(150) NOT NULL,
  email             VARCHAR(255) NOT NULL,
  phone             VARCHAR(30)  NULL,
  department        VARCHAR(150) NULL,
  employment_status ENUM('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'TERMINATED') NOT NULL DEFAULT 'ACTIVE',
  hire_date         DATE         NULL,
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_teachers_code (teacher_code),
  UNIQUE KEY uk_teachers_email (email),
  KEY idx_teachers_full_name (full_name),
  KEY idx_teachers_department (department),
  KEY idx_teachers_employment_status (employment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 4. users
--    One account is linked to exactly one profile according to its role.
--    password_hash stores a BCrypt hash, never a plaintext password.
-- -----------------------------------------------------------------------------
CREATE TABLE users (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  email         VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL COMMENT 'BCrypt hash - never plaintext',
  role          ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
  enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
  student_id    BIGINT       NULL,
  teacher_id    BIGINT       NULL,
  last_login_at DATETIME     NULL,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email),
  UNIQUE KEY uk_users_student_id (student_id),
  UNIQUE KEY uk_users_teacher_id (teacher_id),
  KEY idx_users_role (role),
  KEY idx_users_enabled (enabled),
  CONSTRAINT fk_users_student
    FOREIGN KEY (student_id) REFERENCES students (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_users_teacher
    FOREIGN KEY (teacher_id) REFERENCES teachers (id)
    ON UPDATE CASCADE ON DELETE CASCADE
  -- Note: role/profile consistency (ADMIN=no profile, STUDENT=student_id,
  -- TEACHER=teacher_id) is enforced by application logic and seed data.
  -- MySQL 8+/9+ rejects a CHECK constraint that references columns used by
  -- foreign-key referential actions, so this rule is not stored as a CHECK.
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 5. subjects
-- -----------------------------------------------------------------------------
CREATE TABLE subjects (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  code        VARCHAR(20)  NOT NULL,
  name        VARCHAR(150) NOT NULL,
  description VARCHAR(500) NULL,
  course_id   BIGINT       NOT NULL,
  semester    TINYINT UNSIGNED NOT NULL,
  credits     TINYINT UNSIGNED NOT NULL DEFAULT 3,
  status      ENUM('ACTIVE', 'INACTIVE', 'ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_subjects_code (code),
  UNIQUE KEY uk_subjects_course_code (course_id, code),
  UNIQUE KEY uk_subjects_course_semester_name (course_id, semester, name),
  KEY idx_subjects_course_id (course_id),
  KEY idx_subjects_semester (semester),
  KEY idx_subjects_status (status),
  CONSTRAINT fk_subjects_course
    FOREIGN KEY (course_id) REFERENCES courses (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_subjects_semester CHECK (semester BETWEEN 1 AND 12),
  CONSTRAINT chk_subjects_credits CHECK (credits BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 6. teacher_subjects - many-to-many assignment with academic year
-- -----------------------------------------------------------------------------
CREATE TABLE teacher_subjects (
  teacher_id    BIGINT       NOT NULL,
  subject_id    BIGINT       NOT NULL,
  academic_year VARCHAR(9)   NOT NULL COMMENT 'Format: YYYY-YYYY, e.g. 2026-2027',
  assigned_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (teacher_id, subject_id, academic_year),
  KEY idx_teacher_subjects_subject_id (subject_id),
  KEY idx_teacher_subjects_academic_year (academic_year),
  CONSTRAINT fk_teacher_subjects_teacher
    FOREIGN KEY (teacher_id) REFERENCES teachers (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_teacher_subjects_subject
    FOREIGN KEY (subject_id) REFERENCES subjects (id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 7. student_subjects - student enrollment in subjects
-- -----------------------------------------------------------------------------
CREATE TABLE student_subjects (
  student_id        BIGINT       NOT NULL,
  subject_id        BIGINT       NOT NULL,
  academic_year     VARCHAR(9)   NOT NULL,
  semester          TINYINT UNSIGNED NOT NULL,
  enrollment_status ENUM('ENROLLED', 'COMPLETED', 'DROPPED') NOT NULL DEFAULT 'ENROLLED',
  enrolled_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (student_id, subject_id, academic_year),
  UNIQUE KEY uk_student_subject (student_id, subject_id),
  KEY idx_student_subjects_subject_id (subject_id),
  KEY idx_student_subjects_academic_year (academic_year),
  KEY idx_student_subjects_status (enrollment_status),
  CONSTRAINT fk_student_subjects_student
    FOREIGN KEY (student_id) REFERENCES students (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_student_subjects_subject
    FOREIGN KEY (subject_id) REFERENCES subjects (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_student_subjects_semester CHECK (semester BETWEEN 1 AND 12)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 8. attendance
--    Unique constraint prevents duplicate records for student + subject + date.
-- -----------------------------------------------------------------------------
CREATE TABLE attendance (
  id                    BIGINT       NOT NULL AUTO_INCREMENT,
  student_id            BIGINT       NOT NULL,
  subject_id            BIGINT       NOT NULL,
  attendance_date       DATE         NOT NULL,
  status                ENUM('PRESENT', 'ABSENT', 'LATE') NOT NULL,
  remarks               VARCHAR(255) NULL,
  marked_by_teacher_id  BIGINT       NULL,
  created_at            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_attendance_once (student_id, subject_id, attendance_date),
  KEY idx_attendance_student_subject_date (student_id, subject_id, attendance_date),
  KEY idx_attendance_date (attendance_date),
  KEY idx_attendance_status (status),
  KEY idx_attendance_teacher (marked_by_teacher_id),
  CONSTRAINT fk_attendance_student
    FOREIGN KEY (student_id) REFERENCES students (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_attendance_subject
    FOREIGN KEY (subject_id) REFERENCES subjects (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_attendance_teacher
    FOREIGN KEY (marked_by_teacher_id) REFERENCES teachers (id)
    ON UPDATE CASCADE ON DELETE SET NULL
  -- Enrollment (student must be enrolled in subject) is enforced by the backend service.
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 9. marks
-- -----------------------------------------------------------------------------
CREATE TABLE marks (
  id                     BIGINT        NOT NULL AUTO_INCREMENT,
  student_id             BIGINT        NOT NULL,
  subject_id             BIGINT        NOT NULL,
  examination_type       ENUM('INTERNAL', 'ASSIGNMENT', 'MIDTERM', 'FINAL') NOT NULL,
  marks_obtained         DECIMAL(5,2)  NOT NULL,
  maximum_marks          DECIMAL(5,2)  NOT NULL DEFAULT 100.00,
  exam_date              DATE          NULL,
  academic_year          VARCHAR(9)    NOT NULL,
  semester               TINYINT UNSIGNED NULL,
  remarks                VARCHAR(255)  NULL,
  recorded_by_teacher_id BIGINT        NULL,
  created_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_marks_once (student_id, subject_id, examination_type, academic_year),
  KEY idx_marks_student_id (student_id),
  KEY idx_marks_subject_id (subject_id),
  KEY idx_marks_exam_type (examination_type),
  KEY idx_marks_academic_year (academic_year),
  KEY idx_marks_teacher (recorded_by_teacher_id),
  CONSTRAINT fk_marks_student
    FOREIGN KEY (student_id) REFERENCES students (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_marks_subject
    FOREIGN KEY (subject_id) REFERENCES subjects (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_marks_teacher
    FOREIGN KEY (recorded_by_teacher_id) REFERENCES teachers (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  -- Enrollment (student must be enrolled in subject) is enforced by the backend service.
  CONSTRAINT chk_marks_maximum_positive CHECK (maximum_marks > 0),
  CONSTRAINT chk_marks_range CHECK (marks_obtained >= 0 AND marks_obtained <= maximum_marks),
  CONSTRAINT chk_marks_semester CHECK (semester IS NULL OR semester BETWEEN 1 AND 12)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 10. fees
-- -----------------------------------------------------------------------------
CREATE TABLE fees (
  id                   BIGINT        NOT NULL AUTO_INCREMENT,
  student_id           BIGINT        NOT NULL,
  fee_type             VARCHAR(100)  NOT NULL,
  amount               DECIMAL(10,2) NOT NULL,
  due_date             DATE          NOT NULL,
  paid_date            DATE          NULL,
  status               ENUM('PENDING', 'PAID', 'OVERDUE', 'WAIVED') NOT NULL DEFAULT 'PENDING',
  invoice_number       VARCHAR(50)   NOT NULL,
  transaction_reference VARCHAR(100) NULL,
  remarks              VARCHAR(500)  NULL,
  created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  UNIQUE KEY uk_fees_invoice_number (invoice_number),
  UNIQUE KEY uk_fees_transaction_reference (transaction_reference),
  KEY idx_fees_student_id (student_id),
  KEY idx_fees_status (status),
  KEY idx_fees_due_date (due_date),
  CONSTRAINT fk_fees_student
    FOREIGN KEY (student_id) REFERENCES students (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_fees_amount_positive CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- -----------------------------------------------------------------------------
-- 11. announcements
-- -----------------------------------------------------------------------------
CREATE TABLE announcements (
  id                 BIGINT       NOT NULL AUTO_INCREMENT,
  title              VARCHAR(200) NOT NULL,
  content            TEXT         NOT NULL,
  target_role        ENUM('ALL', 'ADMIN', 'TEACHER', 'STUDENT') NOT NULL DEFAULT 'ALL',
  course_id          BIGINT       NULL COMMENT 'NULL means all courses',
  created_by_user_id BIGINT       NULL,
  published_at       DATETIME     NULL,
  expires_at         DATETIME     NULL,
  status             ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') NOT NULL DEFAULT 'DRAFT',
  created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),
  KEY idx_announcements_target_role (target_role),
  KEY idx_announcements_course_id (course_id),
  KEY idx_announcements_status (status),
  KEY idx_announcements_published_at (published_at),
  KEY idx_announcements_created_by (created_by_user_id),
  CONSTRAINT fk_announcements_course
    FOREIGN KEY (course_id) REFERENCES courses (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_announcements_user
    FOREIGN KEY (created_by_user_id) REFERENCES users (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT chk_announcements_dates CHECK (
    expires_at IS NULL OR published_at IS NULL OR expires_at > published_at
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =============================================================================
-- Schema verification queries (run manually after importing)
-- =============================================================================
-- SHOW TABLES;
-- SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
-- FROM information_schema.TABLE_CONSTRAINTS
-- WHERE TABLE_SCHEMA = 'student_management_system'
-- ORDER BY TABLE_NAME, CONSTRAINT_TYPE;
--
-- SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME, NON_UNIQUE
-- FROM information_schema.STATISTICS
-- WHERE TABLE_SCHEMA = 'student_management_system'
-- ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;
--
-- Verify duplicate attendance protection:
-- SHOW INDEX FROM attendance WHERE Key_name = 'uk_attendance_once';
-- =============================================================================
