# Database Scripts

## `schema.sql`

Complete MySQL 8 schema for `student_management_system`.

It creates:

- Core tables: `users`, `students`, `teachers`, `courses`, `subjects`, `attendance`, `marks`, `fees`, `announcements`
- Junction tables: `teacher_subjects`, `student_subjects`
- Primary keys, foreign keys, unique constraints, CHECK constraints, and indexes

The script drops existing project tables before recreating them. Use it only for development setup or controlled resets.

## `seed_data.sql`

Development-only sample data for local testing. It inserts courses, students, teachers, login users (BCrypt hashes only), subject assignments, enrollments, attendance, marks, fees, and announcements.

Run it after `schema.sql`:

```bash
mysql -u root -p < database/seed_data.sql
```

Windows PowerShell:

```powershell
Get-Content database/seed_data.sql | mysql -u root -p
```

The development login emails/passwords are documented in `documentation/DEVELOPMENT_DATA.md`.

### Run

```bash
mysql -u root -p < database/schema.sql
```

Windows PowerShell:

```powershell
Get-Content database/schema.sql | mysql -u root -p
```

### Verify

```sql
SHOW TABLES;

SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'student_management_system'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;

SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME, NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'student_management_system'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;
```

Full design notes are in `documentation/DATABASE_DESIGN.md`.
