# Development Sample Data

This file explains the sample data in `database/seed_data.sql`.

## Important

- These are **development-only** accounts.
- Passwords are shown here only so you can log in locally.
- The database stores **BCrypt hashes only** in `users.password_hash`.
- Never use these passwords in a real system.

## Load the data

Run the schema first, then the seed script:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed_data.sql
```

Windows PowerShell:

```powershell
Get-Content database/schema.sql | & "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe" -u root -p
Get-Content database/seed_data.sql | & "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe" -u root -p
```

## Login accounts

| Role | Email | Password | Linked profile |
|---|---|---|---|
| Admin | `admin@sms.local` | `Admin@123` | none |
| Teacher | `teacher@sms.local` | `Teacher@123` | T-001 Dr. Md. Anwarul Islam |
| Teacher | `teacher2@sms.local` | `Teacher@123` | T-002 Fatima Khan |
| Student | `student@sms.local` | `Student@123` | CSE-2026-001 Ayesha Rahman |
| Student | `student2@sms.local` | `Student@123` | CSE-2026-002 Rahim Ahmed |
| Student | `student3@sms.local` | `Student@123` | EEE-2026-001 Karim Hassan |

To add more accounts without SQL: sign in as Admin, open **Users → Add Account**, choose the role, pick an unlinked student/teacher profile, and set a temporary password. The backend stores a BCrypt hash and never returns it. Create the profile first in **Students** or **Teachers** if it is not listed.

The login page's quick-fill chips are local-development only (`npm run dev`). They are hidden in production builds unless `VITE_SHOW_DEMO_LOGINS=true` is set explicitly, so a public deployment does not advertise demo credentials.

Password help:

- **Change your own password:** open **Profile → Change password** and enter your current password plus a new one (8-72 characters).
- **Forgot password:** Admin opens **Users → Reset password** (key icon) and sets a temporary password. Give it to the user privately; they can change it afterwards.
- **Fresh database without seed data:** set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` before the first backend start. This creates the first Admin only when the `users` table is empty. Do not use this together with `seed_data.sql`.
- **Limited profile editing:** students can update phone/address and teachers can update phone/department in **Profile → Edit contact details**. Academic data stays Admin-only.

## Sample records

- Courses: CSE, EEE
- Subjects: CSE-301 Database Systems, CSE-302 Operating Systems, CSE-201 Data Structures, EEE-201 Circuit Theory
- Teacher assignments and student enrollments use academic year `2026-2027`
- Attendance rows exist for September 2026
- Marks exist for midterm/internal/assignment/final components
- Three fee invoices: one pending (student 1), one paid (student 2), one overdue (student 3). Admin sees all; each student sees only their own.
- Three announcements: an all-role published notice (expires 2026-12-31), a CSE-student notice that has already expired, and a teacher-only draft that non-admins cannot see.
- CSV export includes all three students. Import uses the header `rollNumber,fullName,email,dateOfBirth,gender,phone,address,admissionDate,status,courseId`; it creates students through the same validation rules as the Add Student form.
- The PDF button on Results downloads the report card shown on screen. WebSocket notifications appear in the top-right snackbar for marks/attendance changes and new fee invoices or published announcements.

## Quick SQL checks

```sql
USE student_management_system;
SELECT role, email, student_id, teacher_id FROM users ORDER BY id;
SELECT id, roll_number, full_name, email FROM students;
SELECT id, teacher_code, full_name, email FROM teachers;
SELECT id, student_id, invoice_number, status FROM fees;
SELECT id, title, target_role, status FROM announcements;
```
