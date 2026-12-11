import { NavLink } from 'react-router-dom';
import {
  Armchair,
  CalendarCheck,
  Clock,
  Home,
  LayoutDashboard,
  LayoutGrid,
  UserPlus,
  Users,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { formatRoleLabel, isManagerRole } from '../../utils/statusFormatters';

const EMPLOYEE_LINKS = [
  { to: '/home', label: 'Home', icon: Home, end: true },
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, end: true },
  { to: '/reservations', label: 'Reservations', icon: CalendarCheck, end: false },
  { to: '/tables', label: 'Table Management', icon: LayoutGrid, end: false },
  { to: '/seating', label: 'Live Seating', icon: Armchair, end: false },
  { to: '/walk-in', label: 'Walk-in', icon: UserPlus, end: false },
  { to: '/waitlist', label: 'Waitlist', icon: Clock, end: false },
];

export default function Sidebar({ isOpen, onClose }) {
  const { user } = useAuth();
  const isManager = isManagerRole(user?.role);

  return (
    <>
      {isOpen && <div className="sidebar-backdrop" onClick={onClose} aria-hidden="true" />}

      <aside className={`app-sidebar ${isOpen ? 'open' : ''}`} aria-label="Primary navigation">
        <div>
          <p className="sidebar-section-label">Operations</p>
          <nav className="sidebar-nav">
            {EMPLOYEE_LINKS.map(({ to, label, icon: Icon, end }) => (
              <NavLink
                key={to}
                to={to}
                end={end}
                onClick={onClose}
                className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={17} />
                <span>{label}</span>
              </NavLink>
            ))}
          </nav>

          {isManager && (
            <>
              <p className="sidebar-section-label">Management</p>
              <nav className="sidebar-nav">
                <NavLink
                  to="/staff"
                  onClick={onClose}
                  className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
                >
                  <Users size={17} />
                  <span>Staff Management</span>
                </NavLink>
              </nav>
            </>
          )}
        </div>

        {user && (
          <div className="sidebar-footer">
            <div style={{ fontWeight: 700, color: '#ffffff', fontSize: '0.84rem' }}>
              {user.fullName}
            </div>
            <div style={{ marginTop: '0.1rem', wordBreak: 'break-word' }}>{user.email}</div>
            <div
              style={{
                marginTop: '0.35rem',
                display: 'inline-block',
                padding: '0.14rem 0.55rem',
                borderRadius: '999px',
                background: 'rgba(249, 115, 22, 0.22)',
                color: '#fed7aa',
                fontWeight: 600,
                fontSize: '0.72rem',
              }}
            >
              {formatRoleLabel(user.role)}
            </div>
          </div>
        )}
      </aside>
    </>
  );
}
