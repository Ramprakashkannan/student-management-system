# Deployment Guide — Live Link for LinkedIn

This guide gives one simple path to a public live link:

- **GitHub** stores the code.
- **Hosted MySQL** stores the data.
- **Render** hosts the Spring Boot backend.
- **Vercel** hosts the React frontend.

The link you share on LinkedIn is the **Vercel frontend URL**, not the backend URL.

## Very important rule

The seed data file may stay in GitHub. It is only an example file.

For the **live public database**, run only:

```text
database/schema.sql
```

Do **not** run:

```text
database/seed_data.sql
```

Known demo passwords such as `Admin@123` must never be used on a public app.

---

## Step 0 — Push the code to GitHub

If this is already done, skip this step.

Git is not installed in the workspace, so install it first:

https://git-scm.com/downloads

Then open PowerShell:

```powershell
cd "D:\Student Management\student-management-system"
git --version
```

Create an empty public GitHub repository named:

```text
student-management-system
```

Do not add a README, `.gitignore`, or license on GitHub.

Then run:

```powershell
git init
git branch -M main
git config --global user.name "Your Name"
git config --global user.email "your-email@example.com"
git add .
git status --short
git commit -m "Complete Student Management System"
git remote add origin https://github.com/YOUR_USERNAME/student-management-system.git
git push -u origin main
```

If `git status --short` shows `.env`, stop and do not commit it. Only `.env.example` files should be committed.

If GitHub asks for a password, use a **Personal Access Token**, not your normal GitHub password.

---

## Step 1 — Create hosted MySQL

Use any hosted MySQL provider, for example Aiven MySQL or Railway MySQL.

Create the MySQL database, then save these values privately:

- JDBC URL
- database username
- database password

Open the provider's SQL console and run only:

```text
database/schema.sql
```

Do not run `database/seed_data.sql`.

If the provider gives a fixed database name, use that name in the JDBC URL.

---

## Step 2 — Deploy the backend on Render

Go to Render and create a **Web Service**.

Connect the GitHub repository from Step 0.

Use these settings:

```text
Root Directory: backend
Build command: mvn -q -DskipTests clean package
Start command: java -jar target/student-management-system-0.0.1-SNAPSHOT.jar
```

Add these environment variables in Render:

| Variable | Value |
|---|---|
| `DB_URL` | The hosted MySQL JDBC URL from Step 1 |
| `DB_USERNAME` | Hosted MySQL username |
| `DB_PASSWORD` | Hosted MySQL password |
| `JPA_DDL_AUTO` | `validate` |
| `JWT_SECRET` | Your own long random secret |
| `JWT_EXPIRATION_MS` | `86400000` |
| `BOOTSTRAP_ADMIN_EMAIL` | Your own admin email |
| `BOOTSTRAP_ADMIN_PASSWORD` | Your own strong admin password |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` temporarily |
| `SHOW_SQL` | `false` |

Notes:

- Do not set `PORT`; Render provides it. The backend already reads `PORT`.
- Set the bootstrap admin variables **before the first backend start** on the empty database.
- Keep the MySQL password and JWT secret private.
- `JPA_DDL_AUTO=validate` keeps `database/schema.sql` as the source of truth.

Deploy, then open:

```text
https://YOUR-BACKEND-URL/swagger-ui.html
```

If Swagger UI opens, the backend is running.

Copy the backend URL. Example:

```text
https://sms-backend.onrender.com
```

---

## Step 3 — Deploy the frontend on Vercel

Go to Vercel and import the same GitHub repository.

Use these settings:

```text
Root Directory: frontend
Framework preset: Vite
Build command: npm run build
Output directory: dist
```

Add this environment variable:

```text
VITE_API_BASE_URL=https://YOUR-BACKEND-URL/api
```

Example:

```text
VITE_API_BASE_URL=https://sms-backend.onrender.com/api
```

Do **not** set `VITE_SHOW_DEMO_LOGINS`.

Deploy.

Vercel will give you a link like:

```text
https://student-management-system.vercel.app
```

This is the link for LinkedIn.

---

## Step 4 — Lock CORS

Go back to Render and change this environment variable:

```text
CORS_ALLOWED_ORIGINS=https://YOUR-FRONTEND-URL
```

Example:

```text
CORS_ALLOWED_ORIGINS=https://student-management-system.vercel.app
```

Use the exact Vercel URL. Do not use `*`.

Then redeploy the backend.

---

## Step 5 — Create live data

Open the Vercel link and log in using the bootstrap admin email/password from Step 2.

Create data manually from the UI:

1. Courses
2. Subjects
3. Students
4. Teachers
5. User accounts from **Users → Add Account**
6. Attendance and marks if needed for screenshots
7. One fee invoice and announcement if needed

Do not load seed data into the live database.

---

## Step 6 — Test the live app

Check these:

- Login works.
- Dashboard shows numbers.
- Students page loads.
- PDF report card downloads.
- CSV export downloads.
- Fees page opens.
- Announcements page opens.
- Notification snackbar appears after creating a fee or publishing an announcement.

If the frontend shows a CORS error, check that `CORS_ALLOWED_ORIGINS` is exactly the Vercel URL and redeploy the backend.

---

## Step 7 — Post on LinkedIn

Use the frontend URL:

```text
https://YOUR-FRONTEND-URL
```

Example post line:

```text
Live demo: https://student-management-system.vercel.app
GitHub: https://github.com/YOUR_USERNAME/student-management-system
```

Never put database passwords, JWT secrets, or demo passwords in the LinkedIn post.

---

## Common problems

| Problem | Fix |
|---|---|
| Frontend cannot call backend | Check `VITE_API_BASE_URL` ends with `/api` |
| CORS error | Set exact frontend URL in `CORS_ALLOWED_ORIGINS`, then redeploy backend |
| Backend cannot connect to DB | Check `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and SSL settings |
| Tables missing | Run `database/schema.sql` on the hosted database |
| Login fails after changing JWT secret | Log in again; old tokens are no longer valid |
| First load is slow | Free Render services may sleep; wait and refresh |
| WebSocket does not connect | Use an HTTPS backend URL so the socket becomes `wss://` |
