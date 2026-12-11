import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { isEmployeeRole, isManagerRole } from '../../utils/statusFormatters';
import { Loader } from '../ui';

export default function ProtectedRoute({ managerOnly = false }) {
  const { user, isAuthenticated, initializing } = useAuth();
  const location = useLocation();

  if (initializing) {
    return <Loader block label="Verifying employee session..." />;
  }

  if (!isAuthenticated || !user || !isEmployeeRole(user.role)) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  if (managerOnly && !isManagerRole(user.role)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Outlet />;
}
