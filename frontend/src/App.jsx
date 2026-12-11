import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/common/ProtectedRoute';
import AppLayout from './components/layout/AppLayout';
import { AuthProvider, useAuth } from './context/AuthContext';
import DashboardPage from './pages/DashboardPage';
import HomePage from './pages/HomePage';
import LiveSeatingPage from './pages/LiveSeatingPage';
import LoginPage from './pages/LoginPage';
import NotFoundPage from './pages/NotFoundPage';
import ReservationsPage from './pages/ReservationsPage';
import StaffManagementPage from './pages/StaffManagementPage';
import TablesPage from './pages/TablesPage';
import WaitlistPage from './pages/WaitlistPage';
import WalkInPage from './pages/WalkInPage';
import { isEmployeeRole } from './utils/statusFormatters';

function RootIndex() {
  const { user, isAuthenticated } = useAuth();
  if (isAuthenticated && user && isEmployeeRole(user.role)) {
    return <Navigate to="/dashboard" replace />;
  }
  return <HomePage />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<RootIndex />} />
          <Route path="/home" element={<HomePage />} />
          <Route path="/login" element={<LoginPage />} />

          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/reservations" element={<ReservationsPage />} />
              <Route path="/tables" element={<TablesPage />} />
              <Route path="/seating" element={<LiveSeatingPage />} />
              <Route path="/walk-in" element={<WalkInPage />} />
              <Route path="/waitlist" element={<WaitlistPage />} />

              <Route element={<ProtectedRoute managerOnly />}>
                <Route path="/staff" element={<StaffManagementPage />} />
              </Route>

              <Route path="*" element={<NotFoundPage />} />
            </Route>
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
