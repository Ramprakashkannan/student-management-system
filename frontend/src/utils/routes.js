export const ROUTES = {
  LOGIN: '/login',
  DASHBOARD: '/dashboard',
  STUDENTS: '/students',
  STUDENT_DETAILS: '/students/:id',
  TEACHERS: '/teachers',
  USERS: '/users',
  COURSES: '/courses',
  SUBJECTS: '/subjects',
  FEES: '/fees',
  ANNOUNCEMENTS: '/announcements',
  ATTENDANCE: '/attendance',
  MARKS: '/marks',
  RESULTS: '/results',
  PROFILE: '/profile',
  UNAUTHORIZED: '/unauthorized'
};

export function studentDetailsPath(id) {
  return `/students/${id}`;
}
