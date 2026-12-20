# Frontend Foundation (Phase 5)

> Historical phase document. The placeholder pages described here were replaced in Phase 6. P1 and P2 added more pages and services afterwards. See `FRONTEND_MODULES.md` and `API_ENDPOINTS.md` for the current system.

## 1. Purpose

Phase 5 turns the React starter shell into the frontend foundation used by the rest of the project.

It adds:

- React Router navigation
- Public-only and role-based protected routes
- Axios API client
- JWT request header handling
- Expired-session (`401`) handling
- Authentication state shared by the whole app
- Reusable layout and UI components
- A basic login page and dashboard shell
- Placeholder pages for future feature modules

It does **not** add the real feature pages. Those were completed in Phase 6; see `FRONTEND_MODULES.md` for the current pages.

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

You do **not** need MySQL or the backend just to open the login screen and navigate the frontend shell. However, a real login needs all of these:

1. MySQL database created from `database/schema.sql`
2. Backend running on `http://localhost:8080`
3. A user row in the database with a BCrypt password hash

Development accounts are planned for Phase 8. This phase does not include passwords in the code or documentation.

## 3. Provider order

`frontend/src/main.jsx` wraps the app in this order:

```text
ThemeProvider
  CssBaseline
  AuthProvider
    BrowserRouter
      App
```

Why this order matters:

- `ThemeProvider` makes the shared MUI theme available everywhere.
- `AuthProvider` must be outside the router pages so every page can call `useAuth()`.
- `BrowserRouter` enables links and route navigation.
- `App` renders the route tree and an error boundary.

## 4. Route map

All route path strings live in `frontend/src/utils/routes.js`.

| Path | Who can open it | Page |
|---|---|---|
| `/login` | Not signed in only | `LoginPage` |
| `/dashboard` | Admin, Teacher, Student | `DashboardPage` |
| `/students` | Admin, Teacher | Placeholder |
| `/teachers` | Admin | Placeholder |
| `/courses` | Admin, Teacher, Student | Placeholder |
| `/subjects` | Admin, Teacher, Student | Placeholder |
| `/attendance` | Admin, Teacher, Student | Placeholder |
| `/marks` | Admin, Teacher, Student | Placeholder |
| `/results` | Admin, Teacher, Student | Placeholder |
| `/profile` | Admin, Teacher, Student | Placeholder |
| `/unauthorized` | Signed-in users | Access denied page |
| `*` | Anyone | Not found page |

The root path `/` redirects signed-in users to `/dashboard`. Visitors who are not signed in are sent to `/login`.

## 5. Route guards

### `PublicOnlyRoute`

`PublicOnlyRoute` wraps `/login`.

- A signed-out user can see the login form.
- A signed-in user is redirected away.
- If the user originally tried to open a protected page, login sends them back to that page after success.

### `ProtectedRoute`

`ProtectedRoute` has two jobs:

1. With no roles passed, it only requires a valid saved session.
2. With roles passed, it also checks the user's role.

Example:

```jsx
<Route element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]} />}>
  <Route path={ROUTES.TEACHERS} element={<PlaceholderPage title="Teachers" />} />
</Route>
```

A signed-in Student who opens `/teachers` is sent to `/unauthorized`.

Frontend guards are for user experience only. They do not protect data. The backend must still enforce every role and record-level rule.

## 6. Authentication state

`frontend/src/context/AuthContext.jsx` owns the app-wide login state.

It exposes:

| Value | Purpose |
|---|---|
| `token` | Saved JWT, or `null` |
| `user` | Safe profile summary: id, email, role, studentId, teacherId |
| `status` | `loading`, `authenticated`, or `unauthenticated` |
| `error` | Last login error message |
| `notice` | Session notice shown in a snackbar |
| `isAuthenticated` | Easy true/false check |
| `hasRole(...roles)` | Role check for navigation and pages |
| `login(email, password)` | Calls login API and saves the session |
| `logout()` | Calls logout API, clears local state, works even if server is offline |
| `refresh()` | Calls `/auth/me` and updates the saved user |
| `clearNotice()` | Hides the snackbar |

Any page can read it:

```jsx
import { useAuth } from '../hooks/useAuth';

const { user, hasRole, logout } = useAuth();
```

`useAuth()` throws a clear error if it is used outside `AuthProvider`.

## 7. Saved session storage

`frontend/src/utils/authStorage.js` uses browser `localStorage`.

| Key | Contents |
|---|---|
| `sms.token` | JWT access token |
| `sms.user` | JSON profile summary from the login response |

Passwords are never saved in the browser.

`login()` saves both keys after a successful response. `logout()` and expired-session handling remove both keys. If only one key exists at app startup, both are cleared so the app does not keep a broken half-session.

The backend remains the source of truth. A saved token can still expire or be rejected.

## 8. Axios client and JWT header

`frontend/src/api/axiosClient.js` creates one shared Axios instance.

Base URL:

```text
VITE_API_BASE_URL, or http://localhost:8080/api by default
```

Every request automatically receives:

```text
Authorization: Bearer <saved token>
```

Auth calls are grouped in `frontend/src/api/authApi.js`:

- `POST /auth/login`
- `GET /auth/me`
- `POST /auth/logout`

`frontend/src/vite.config.js` also contains a development proxy for `/api`. The Axios base URL is the primary configuration path.

## 9. What happens on `401`

The response interceptor checks the HTTP status and request URL.

### Failed login

A `401` from `/auth/login` is left alone. `LoginPage` displays the server message and stays on the form.

### Expired or invalid saved session

Any other `401`:

1. Removes `sms.token` and `sms.user`
2. Emits a browser event named `sms:unauthorized`
3. `AuthProvider` receives the event
4. Auth state becomes unauthenticated
5. The user sees a snackbar and is sent to the login page by the route guard

The event name is defined in `frontend/src/utils/constants.js`.

## 10. Reusable components

| Component | Purpose |
|---|---|
| `AppLayout` | Top bar, role-filtered navigation drawer, logout button, snackbar |
| `ProtectedRoute` | Authentication and role guard |
| `PublicOnlyRoute` | Keeps signed-in users away from login |
| `LoadingScreen` | Simple loading state |
| `PageHeader` | Consistent page title, subtitle, and actions |
| `RoleChip` | Colored role label |
| `ConfirmDialog` | Reusable confirmation popup |
| `ErrorBoundary` | Prevents a blank page after an unexpected render error |

`frontend/src/routes/navigation.js` defines the navigation labels, icons, paths, and allowed roles. `AppLayout` filters this list with `hasRole(...)`.

## 11. Placeholder pages (Phase 5 only)

These routes existed as guarded placeholders in Phase 5, with content saying “Coming in Phase 6”. Phase 6 has now replaced them with real pages:

- Students
- Teachers
- Courses
- Subjects
- Attendance
- Marks
- Results
- Profile

`DashboardPage` was also a shell in Phase 5. It greeted the user and showed role-aware quick links. Phase 6 added the Recharts cards and real statistics from the Phase 4 backend endpoint.

## 12. Verification completed

The following commands were run successfully:

```bash
npm install --no-audit --no-fund
npm run build
```

The install added 181 packages. The Vite production build transformed 633 modules and completed in about 1.45 seconds.

No backend or MySQL connection was required for the build. Login remains unavailable until the database, backend, and user accounts are ready.

## 13. History

Phase 6 replaced these placeholders with real data and forms. See `FRONTEND_MODULES.md` for the page-by-page details and `INTEGRATION_TESTING.md` for the Phase 7 verification record.
