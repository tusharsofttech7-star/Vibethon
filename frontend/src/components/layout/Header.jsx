import { Home, LogOut, Menu } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { formatRoleLabel, isManagerRole } from '../../utils/statusFormatters';
import BrandLogo from '../common/BrandLogo';
import { Button, StatusBadge } from '../ui';

function getInitials(name = '') {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('') || 'RD';
}

export default function Header({ onToggleSidebar }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="app-header">
      <div className="header-left">
        <button
          type="button"
          className="mobile-menu-btn"
          onClick={onToggleSidebar}
          aria-label="Toggle navigation menu"
        >
          <Menu size={18} />
        </button>

        <Link to="/home" aria-label="RestroDesk Home">
          <BrandLogo size={34} subtitle="Restaurant Operations" />
        </Link>
      </div>

      {user && (
        <div className="header-actions">
          <Link to="/home" className="ui-btn ui-btn-ghost ui-btn-sm" aria-label="Home page">
            <Home size={14} />
            <span>Home</span>
          </Link>

          <div className="header-user-chip">
            <span className="avatar-circle" aria-hidden="true">
              {getInitials(user.fullName)}
            </span>
            <span className="header-user-name">{user.fullName}</span>
            <StatusBadge
              status={isManagerRole(user.role) ? 'purple' : 'info'}
              label={formatRoleLabel(user.role)}
            />
          </div>

          <Button variant="secondary" size="sm" onClick={handleLogout}>
            <LogOut size={14} />
            <span>Sign Out</span>
          </Button>
        </div>
      )}
    </header>
  );
}
