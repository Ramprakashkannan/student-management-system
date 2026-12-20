# Authentication – Phase 3

## 1. Purpose

Phase 3 added stateless JWT authentication and role-based authorization to the backend. It did **not** add academic feature controllers; those were added in Phase 4.

Passwords are verified with BCrypt. Access tokens are signed with HS256 using a secret supplied through the `JWT_SECRET` environment variable. No plaintext password, password hash, or signing secret is returned by any API.

## 2. Components

| Class | Responsibility |
|---|---|
| `LoginRequest` | Validated email/payload DTO |
| `LoginResponse` | Safe token + profile identifiers DTO |
| `CustomUserDetails` | Spring Security view of a `User`; carries `ROLE_*` authority |
| `CustomUserDetailsService` | Loads a user by email from `UserRepository` |
| `JwtService` | Signs, parses, and validates tokens; reads `jwt.secret` and `jwt.expiration-ms` |
| `JwtAuthenticationFilter` | Reads `Authorization: Bearer <token>` and populates `SecurityContextHolder` |
| `RestAuthenticationEntryPoint` | JSON `401` when authentication is missing or invalid |
| `RestAccessDeniedHandler` | JSON `403` when the authenticated role is not allowed |
| `SecurityConfig` | Stateless filter chain, BCrypt encoder, provider, and `AuthenticationManager` |
| `AuthService` | Login, last-login timestamp update, and current-user lookup |
| `AuthController` | `/api/auth/login`, `/api/auth/me`, `/api/auth/logout` |

## 3. Request Flow

```text
POST /api/auth/login
  -> LoginRequest validation
  -> AuthenticationManager (DaoAuthenticationProvider + BCryptPasswordEncoder)
  -> CustomUserDetails loaded by email
  -> JwtService.generateToken(...)
  -> users.last_login_at updated
  -> ApiResponse<LoginResponse>

Later request with Authorization: Bearer <token>
  -> JwtAuthenticationFilter
  -> JwtService validates signature and expiry
  -> CustomUserDetailsService loads the user
  -> SecurityContextHolder populated with ROLE_*
  -> SecurityConfig applies URL role rules
```

Invalid tokens never produce a `500`. The filter clears the security context, and protected endpoints return the JSON `401` from `RestAuthenticationEntryPoint`.

## 4. Endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Verify credentials and receive a JWT |
| GET | `/api/auth/me` | Authenticated | Return the current user profile (no password hash) |
| POST | `/api/auth/logout` | Authenticated | Acknowledge client-side token removal |

Example request:

```json
{
  "email": "admin@sms.local",
  "password": "<development-password>"
}
```

Example success response shape:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "<signed-jwt>",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "userId": 1,
    "email": "admin@sms.local",
    "role": "ADMIN",
    "studentId": null,
    "teacherId": null
  },
  "timestamp": "2026-12-18T12:00:00"
}
```

Use the token as:

```text
Authorization: Bearer <signed-jwt>
```

## 5. JWT Details

- Algorithm: HS256 (`signWith(signingKey)`)
- Subject: user email
- Claims: `userId` (string), `role` (enum name)
- Issued-at and expiration are set from the server clock.
- `JWT_SECRET` must be **at least 32 characters** because HS256 requires a 256-bit key.
- `JWT_EXPIRATION_MS` defaults to `86400000` (24 hours).

## 6. Role Rules

| Path pattern | Required role |
|---|---|
| `/api/auth/login`, docs, Swagger, `/error`, `OPTIONS` | Public |
| `/api/admin/**` | `ADMIN` |
| `GET /api/students/{id}` | `ADMIN`, `TEACHER`, or `STUDENT` |
| Other `/api/students` requests | `ADMIN` or `TEACHER` |
| `GET /api/teachers/{id}` | `ADMIN` or `TEACHER` |
| Other `/api/teachers` requests | `ADMIN` |
| All other endpoints | Authenticated |

Ownership checks for student and teacher records are implemented by `AccessControlService`. Frontend route guards exist, but backend checks remain the security boundary. These URL rules were verified with MockMvc in Phase 7.

## 7. Error Responses

Both security handlers return the same `ErrorResponse` structure used by `GlobalExceptionHandler`:

```json
{
  "success": false,
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication is required to access this resource",
  "path": "/api/students",
  "timestamp": "2026-12-18T12:00:00"
}
```

A forbidden request returns `status: 403` and `error: "Forbidden"`.

`AuthService` throws `UnauthorizedException` with the deliberately generic message `Invalid email or password`, so callers cannot discover whether an email exists.

## 8. Testing

Tests added in Phase 3:

| Test | Covers |
|---|---|
| `JwtServiceTest` | token creation, claims, matching user, malformed token, expired token |
| `AuthServiceTest` | successful login, last-login update, bad credentials, safe current-user DTO |
| `CustomUserDetailsServiceTest` | user lookup, `ROLE_*` authority, missing user |
| `SecurityResponseHandlersTest` | JSON shape and status of 401/403 responses |

Run:

```bash
cd backend
mvn clean test
```

Verification result: **14 tests passed**.

`pom.xml` configures Surefire with `-Dnet.bytebuddy.experimental=true` so Mockito can instrument classes when tests run on a newer JDK than the project target (Java 17).

## 9. Running the Application

Authentication code does not require a database to compile or test. Starting the application **does** require a working MySQL connection and at least one user row with a BCrypt hash.

Default development accounts are provided by `database/seed_data.sql` (load after `schema.sql`). The SQL stores BCrypt hashes only; the local development passwords are documented in `DEVELOPMENT_DATA.md`. Do not use these accounts or passwords in production.
