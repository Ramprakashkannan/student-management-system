import { Navigate, Outlet, useLocation } from 'react-router-dom';
import LoadingScreen from './LoadingScreen.jsx';
import { useAuth } from '../hooks/useAuth';
import { ROUTES } from '../utils/routes';

export default function PublicOnlyRoute() {
  const { status, isAuthenticated } = useAuth();
  const location = useLocation();

  if (status === 'loading') {
    return <LoadingScreen message="Checking your session..." />;
  }

  if (isAuthenticated) {
    const from = location.state?.from;
    const destination = from ? `${from.pathname}${from.search || ''}` : ROUTES.DASHBOARD;
    return <Navigate to={destination} replace />;
  }

  return <Outlet />;
}
