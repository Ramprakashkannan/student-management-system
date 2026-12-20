import { Navigate, Outlet, useLocation } from 'react-router-dom';
import LoadingScreen from './LoadingScreen.jsx';
import { useAuth } from '../hooks/useAuth';
import { ROUTES } from '../utils/routes';

export default function ProtectedRoute({ allowedRoles }) {
  const { status, isAuthenticated, hasRole } = useAuth();
  const location = useLocation();

  if (status === 'loading') {
    return <LoadingScreen message="Checking your session..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} replace state={{ from: location }} />;
  }

  if (allowedRoles?.length && !hasRole(...allowedRoles)) {
    return <Navigate to={ROUTES.UNAUTHORIZED} replace />;
  }

  return <Outlet />;
}
