# Postman Collection

This folder contains the updated Postman collection for the implemented SMS API, including P1 and P2 endpoints.

## File

- `Student-Management-System.postman_collection.json`

## What it includes

Implemented endpoints only: Auth (including change-password), Users (including password reset), Profile, Students (including CSV export/import), Teachers, Courses, Subjects, Attendance, Marks and Results (including PDF report card), Fees, Announcements, and Dashboard. Native WebSocket notifications are not a Postman REST request; they are connected by the frontend at `/ws/notifications?token=<JWT>` and can be checked in a browser's network/console tools.

## Import

1. Open Postman.
2. Click **Import**.
3. Select `postman/Student-Management-System.postman_collection.json`.

## Variables

The collection already has these variables:

| Variable | Default |
|---|---|
| `baseUrl` | `http://localhost:8080/api` |
| `token` | empty (filled after login) |
| `studentId` | `1` |
| `teacherId` | `1` |
| `courseId` | `1` |
| `subjectId` | `1` |
| `feeId` | `1` |
| `announcementId` | `1` |
| `academicYear` | `2026-2027` |

## Run order

1. Make sure MySQL is running and the database was created from `database/schema.sql`.
2. Load development data from `database/seed_data.sql`.
3. Start the backend.
4. Run **Auth → Login** first. The request saves `data.accessToken` into the `token` collection variable.
5. Run other requests with the Admin token. For Student-only views (own fees, published announcements, own report card), log in again with `student@sms.local` / `Student@123`; Login overwrites `token`.
6. For **Students → Import Students CSV**, choose your own UTF-8 `.csv` file in the request's `file` field. The header is `rollNumber,fullName,email,dateOfBirth,gender,phone,address,admissionDate,status,courseId`.
7. **Export Students CSV** and **Download Report Card PDF** return raw files. Inspect them in Postman's response body/preview; they are not JSON envelopes.
8. Create Fee and Announcement requests return their new id in `data.id` if you want to update the `feeId` / `announcementId` variables for later requests.

## Development login

The login request uses:

- email: `admin@sms.local`
- password: `Admin@123`

These are development-only values. Do not use them in production. See `documentation/DEVELOPMENT_DATA.md`.
