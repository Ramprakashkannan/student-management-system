import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from '../components/AppLayout.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import ProtectedRoute from '../components/ProtectedRoute.jsx';
import PublicOnlyRoute from '../components/PublicOnlyRoute.jsx';
import { ROLES } from '../utils/constants';
import { ROUTES } from '../utils/routes';

function PageFallback() {
  return <LoadingScreen message="Loading page..." minHeight={240} />;
}

function Page({ children }) {
  return <Suspense fallback={<PageFallback />}>{children}</Suspense>;
}

const AttendancePage = lazy(() => import('../pages/AttendancePage.jsx'));
const CoursesPage = lazy(() => import('../pages/CoursesPage.jsx'));
const AnnouncementsPage = lazy(() => import('../pages/AnnouncementsPage.jsx'));
const DashboardPage = lazy(() => import('../pages/DashboardPage.jsx'));
const FeesPage = lazy(() => import('../pages/FeesPage.jsx'));
const LoginPage = lazy(() => import('../pages/LoginPage.jsx'));
const MarksPage = lazy(() => import('../pages/MarksPage.jsx'));
const NotFoundPage = lazy(() => import('../pages/NotFoundPage.jsx'));
const ProfilePage = lazy(() => import('../pages/ProfilePage.jsx'));
const ResultsPage = lazy(() => import('../pages/ResultsPage.jsx'));
const StudentDetailsPage = lazy(() => import('../pages/StudentDetailsPage.jsx'));
const StudentsPage = lazy(() => import('../pages/StudentsPage.jsx'));
const SubjectsPage = lazy(() => import('../pages/SubjectsPage.jsx'));
const TeachersPage = lazy(() => import('../pages/TeachersPage.jsx'));
const UsersPage = lazy(() => import('../pages/UsersPage.jsx'));
const UnauthorizedPage = lazy(() => import('../pages/UnauthorizedPage.jsx'));

const ALL_ROLES = [ROLES.ADMIN, ROLES.TEACHER, ROLES.STUDENT];

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicOnlyRoute />}>
        <Route
          path={ROUTES.LOGIN}
          element={
            <Page>
              <LoginPage />
            </Page>
          }
        />
      </Route>

      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<Navigate to={ROUTES.DASHBOARD} replace />} />
          <Route
            path={ROUTES.DASHBOARD}
            element={
              <Page>
                <DashboardPage />
              </Page>
            }
          />

          <Route element={<ProtectedRoute allowedRoles={[ROLES.ADMIN, ROLES.TEACHER]} />}>
            <Route
              path={ROUTES.STUDENTS}
              element={
                <Page>
                  <StudentsPage />
                </Page>
              }
            />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]} />}>
            <Route
              path={ROUTES.TEACHERS}
              element={
                <Page>
                  <TeachersPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.USERS}
              element={
                <Page>
                  <UsersPage />
                </Page>
              }
            />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={[ROLES.ADMIN, ROLES.STUDENT]} />}>
            <Route
              path={ROUTES.FEES}
              element={
                <Page>
                  <FeesPage />
                </Page>
              }
            />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={ALL_ROLES} />}>
            <Route
              path={ROUTES.ANNOUNCEMENTS}
              element={
                <Page>
                  <AnnouncementsPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.STUDENT_DETAILS}
              element={
                <Page>
                  <StudentDetailsPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.COURSES}
              element={
                <Page>
                  <CoursesPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.SUBJECTS}
              element={
                <Page>
                  <SubjectsPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.ATTENDANCE}
              element={
                <Page>
                  <AttendancePage />
                </Page>
              }
            />
            <Route
              path={ROUTES.MARKS}
              element={
                <Page>
                  <MarksPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.RESULTS}
              element={
                <Page>
                  <ResultsPage />
                </Page>
              }
            />
            <Route
              path={ROUTES.PROFILE}
              element={
                <Page>
                  <ProfilePage />
                </Page>
              }
            />
            <Route
              path={ROUTES.UNAUTHORIZED}
              element={
                <Page>
                  <UnauthorizedPage />
                </Page>
              }
            />
          </Route>
        </Route>
      </Route>

      <Route
        path="*"
        element={
          <Page>
            <NotFoundPage />
          </Page>
        }
      />
    </Routes>
  );
}
