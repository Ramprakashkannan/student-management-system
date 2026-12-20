# Student Management System (SMS)

## 1. Project Overview

A production-quality, full-stack Student Management System built for a final-year CSE project and professional portfolio. The system supports three roles — **Admin**, **Teacher**, and **Student** — with role-based access control enforced on both the backend and frontend.

**Highlights:** JWT login, role-aware dashboards, student/teacher/course/subject management, attendance and marks, report cards with PDF download, CSV student import/export, fee invoices, announcements, and live in-app notifications.

This repository is being developed in explicit phases. **Phases 1–8 are complete**, followed by two enhancement rounds: **P1** (password/profile self-service) and **P2** (PDF report cards, CSV import/export, Fees, Announcements, and live WebSocket notifications). The app is ready for local setup and testing with MySQL, the Spring Boot backend, and the React frontend.

## 2. Technology Stack

### Frontend
- React.js (Vite)
- JavaScript
- React Router DOM
- Axios
- Material UI (MUI)
- React Hook Form
- Recharts

### Backend
- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- JWT authentication
- BCrypt password hashing
- Jakarta Bean Validation
- Lombok
- JUnit 5 and Mockito
- Springdoc OpenAPI / Swagger UI

### Database
- MySQL 8
- Normalized InnoDB schema with primary keys, foreign keys, unique constraints, and indexes

## 3. Current Project Structure

```text
student-management-system/
├── backend/
│   ├── pom.xml
│   ├── .env.example
│   └── src/main/
│       ├── java/com/cse/sms/
│       │   ├── StudentManagementSystemApplication.java
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       └── resources/
│           └── application.properties
├── database/
│   ├── schema.sql
│   └── README.md
├── documentation/
│   ├── API_ENDPOINTS.md
│   ├── AUTHENTICATION.md
│   ├── BACKEND_FOUNDATION.md
│   ├── BACKEND_MODULES.md
│   ├── DATABASE_DESIGN.md
│   ├── DEVELOPMENT_CHECKLIST.md
│   ├── FRONTEND_FOUNDATION.md
│   ├── FRONTEND_MODULES.md
│   └── INTEGRATION_TESTING.md
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   ├── .env.example
│   ├── public/
│   │   └── favicon.svg
│   └── src/
│       ├── api/
│       ├── components/
│       ├── context/
│       ├── hooks/
│       ├── pages/
│       ├── routes/
│       ├── theme/
│       ├── utils/
│       ├── App.jsx
│       ├── main.jsx
│       └── index.css
├── postman/
│   └── .gitkeep
├── ARCHITECTURE.md
├── PROJECT_REQUIREMENTS.md
└── README.md
```

## 4. Phases 1–8 + P1/P2 – What Exists Now

- Complete folder structure.
- Spring Boot 3 Maven project with Java 17 and required dependencies.
- Spring Boot application configuration using environment variables.
- JPA entities for all 11 tables, including composite keys for junction tables.
- Spring Data JPA repositories with uniqueness, search, and role-relevant lookups.
- Validated request DTOs and safe response DTOs.
- Manual entity/DTO mappers.
- Global exception handling with a consistent error response.
- CORS and OpenAPI configuration beans.
- JWT authentication with BCrypt, signed access tokens, and stateless Spring Security.
- Role-based URL rules and JSON 401/403 responses.
- Login, current-user, logout, change-password, Admin-only account creation/password reset, and self-service profile endpoints.
- First-admin bootstrap for a fresh database via `BOOTSTRAP_ADMIN_EMAIL` / `BOOTSTRAP_ADMIN_PASSWORD` env vars.
- JUnit 5 + Mockito service, authentication, URL-role, JPA relationship, PDF, CSV, Fees, and Announcements tests (92 passing).
- Postman collection for implemented endpoints.
- Development seed data SQL with BCrypt-hashed passwords.
- React + Vite project with an extracted MUI theme.
- React Router routes with public-only, authenticated, and role-based guards.
- Axios client with JWT request header and expired-session handling.
- Auth context, saved-session helpers, reusable components, and a validated login form.
- Role-aware dashboard with statistics cards and a Recharts chart.
- Real Students, Student Details, Teachers, Users (Admin), Courses, Subjects, Attendance, Marks, Results, and Profile pages.
- Change-password and limited self-service profile editing on the Profile page; Admin password reset on the Users page.
- Server-backed search, pagination, sorting, add/edit/delete dialogs, and confirmation prompts.
- Subject teacher assignment and student enrollment screens.
- Read-only student attendance, marks, and report-card views, plus downloadable PDF report cards.
- Admin/Teacher CSV export and Admin CSV import on the Students page.
- Admin-managed fee invoices with a read-only Student view and live student notifications.
- Role-aware Announcements page with admin publishing and filtered notices for other roles.
- Live notification snackbar over native WebSocket, with automatic reconnect and configurable API host.
- Central frontend API layer, shared form/formatting helpers, and reusable data-loading hook.
- Lazy-loaded routes so each page is downloaded only when needed.
- Complete MySQL 8 schema creation script and relationship documentation.
- API endpoint contract and development phase checklist.

Academic feature controllers and business services are implemented in Phase 4. The frontend foundation is implemented in Phase 5, and all planned feature pages are implemented in Phase 6 using the existing backend APIs. Integration testing is complete in Phase 7. Phase 8 adds development seed data, a Postman collection, Swagger enrichment, and final setup notes. P1 adds password/profile self-service. P2 adds PDF report cards, CSV import/export, Fees, Announcements, and native WebSocket notifications.

## 5. Prerequisites

- JDK 17 or newer
- Maven 3.9+
- MySQL 8.0.16+ (CHECK constraints are used)
- Node.js 18+ and npm 9+
- Git (recommended)

## 6. Database Setup

Create the database and all tables:

```bash
mysql -u root -p < database/schema.sql
```

On Windows PowerShell:

```powershell
Get-Content database/schema.sql | mysql -u root -p
```

The script creates a database named `student_management_system`. It is safe to re-run during development because it drops and recreates the project tables.

## 7. Backend Setup

```bash
cd backend
copy .env.example .env
mvn spring-boot:run
```

The backend starts on `http://localhost:8080`.

Swagger UI will be available at:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON will be available at:

```text
http://localhost:8080/api-docs
```

## 8. Frontend Setup

```bash
cd frontend
copy .env.example .env
npm install
npm run dev
```

The frontend starts on `http://localhost:5173`.

## 9. Environment Configuration

### Backend (`backend/.env`)

Spring Boot does not load `.env` files automatically. Export the variables in your shell or configure your IDE run profile. A `.env.example` file is included as documentation.

| Variable | Default | Purpose |
|---|---|---|
| `PORT` / `SERVER_PORT` | `8080` | HTTP port (hosting platforms inject `PORT`) |
| `DB_URL` | `jdbc:mysql://localhost:3306/student_management_system?...` | JDBC connection URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | empty | MySQL password |
| `JPA_DDL_AUTO` | `update` | Hibernate schema mode for development only; use `validate` with `database/schema.sql` in production |
| `JWT_SECRET` | development placeholder | JWT signing secret; must be overridden |
| `JWT_EXPIRATION_MS` | `86400000` | Access-token lifetime |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Allowed frontend origin |
| `BOOTSTRAP_ADMIN_EMAIL` / `BOOTSTRAP_ADMIN_PASSWORD` | unset | Creates the first Admin only when the `users` table is empty |

Windows PowerShell example:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-password"
$env:JWT_SECRET="replace-with-a-long-random-development-secret"
mvn spring-boot:run
```

Never commit real credentials, production passwords, or JWT secrets.

### Frontend (`frontend/.env`)

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8080/api` | Backend API base URL; the WebSocket URL is derived from it |
| `VITE_SHOW_DEMO_LOGINS` | unset | Optional. Set to `true` only for local/demo builds to show login quick-fill buttons. Leave unset for public deployments. |

Only `VITE_` variables are exposed by Vite, so never put secrets in frontend environment files. The browser WebSocket connects to `<API host>/ws/notifications?token=<JWT>`; use an `https://` API base in production so the socket uses `wss://`.

## 10. Default Development Login Credentials

Development-only accounts are created by `database/seed_data.sql`. Load `schema.sql` first, then `seed_data.sql`.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@sms.local` | `Admin@123` |
| Teacher | `teacher@sms.local` | `Teacher@123` |
| Student | `student@sms.local` | `Student@123` |

The database stores BCrypt hashes only. These passwords are for local development only. Full details are in `documentation/DEVELOPMENT_DATA.md`.

To add more people, sign in as Admin and open **Users → Add Account**. Create the student or teacher record first in **Students** or **Teachers**, then link it to a new login email/password there. Admin accounts need no linked profile.

**Passwords:** any user can open **Profile → Change password**. If someone forgets their password, Admin can open **Users → Reset password** (key icon) and set a temporary one. For a fresh database without seed data, set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` before the first backend start to create the first Admin automatically. See `documentation/DEVELOPMENT_DATA.md`.

## 11. Development Workflow

Development proceeded one phase at a time. All planned phases and both enhancement rounds are complete.

1. Phase 1 – Project Foundation **(complete)**
2. Phase 2 – Backend Foundation **(complete)**
3. Phase 3 – Authentication **(complete)**
4. Phase 4 – Core Backend Modules **(complete)**
5. Phase 5 – Frontend Foundation **(complete)**
6. Phase 6 – Frontend Modules **(complete)**
7. Phase 7 – Integration and Testing **(complete)**
8. Phase 8 – Final Documentation **(complete)**
9. P1 – Password and Profile Self-Service **(complete)**
10. P2 – PDF, CSV, Fees, Announcements, WebSocket Notifications **(complete)**

## 12. Useful Commands

### Backend

```bash
cd backend
mvn clean compile
mvn test
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
npm run build
```

### Database

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed_data.sql
```

### Before public deployment

- Remove or disable the development seed accounts (`admin@sms.local`, `teacher@sms.local`, `student@sms.local`) and load only production data.
- Set a strong, random `JWT_SECRET` in the hosting environment; never reuse the placeholder.
- Set `CORS_ALLOWED_ORIGINS` to the exact production frontend origin only.
- Use a hosted MySQL instance with SSL in `DB_URL`, a dedicated least-privilege database user, and `JPA_DDL_AUTO=validate`.
- Set `VITE_API_BASE_URL` to the HTTPS API URL so the WebSocket uses `wss://`.

## 13. Documentation

- `ARCHITECTURE.md` – system and code architecture
- `PROJECT_REQUIREMENTS.md` – requirement baseline and phase status
- `documentation/BACKEND_FOUNDATION.md` – entities, repositories, DTOs, mappers, exception flow
- `documentation/BACKEND_MODULES.md` – Phase 4 services, permissions, grading, and report cards
- `documentation/AUTHENTICATION.md` – JWT, Spring Security, roles, and auth endpoints
- `documentation/DATABASE_DESIGN.md` – schema and relationship explanation
- `documentation/API_ENDPOINTS.md` – implemented REST API contract
- `documentation/DEPLOYMENT_GUIDE.md` – GitHub + hosted MySQL + Render + Vercel live-link steps
- `documentation/DEVELOPMENT_CHECKLIST.md` – phase-by-phase progress
- `documentation/FRONTEND_FOUNDATION.md` – Phase 5 routes, auth state, API client, storage keys, and placeholder pages
- `documentation/FRONTEND_MODULES.md` – Phase 6 API layer, role-aware pages, forms, charts, and verification
- `documentation/INTEGRATION_TESTING.md` – Phase 7 role, relationship, build, and responsive-layout checks
- `documentation/DEVELOPMENT_DATA.md` – development login accounts and sample data
- `postman/Student-Management-System.postman_collection.json` – Postman requests for implemented endpoints
