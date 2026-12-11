import {
  Armchair,
  ArrowRight,
  CalendarCheck,
  Clock,
  LayoutDashboard,
  LayoutGrid,
  LogIn,
  ShieldCheck,
  Sparkles,
  UserCheck,
  UserPlus,
  Users,
} from 'lucide-react';
import { Link } from 'react-router-dom';
import BrandLogo, { RestroDeskEmblem } from '../components/common/BrandLogo';
import { useAuth } from '../context/AuthContext';
import { formatRoleLabel } from '../utils/statusFormatters';

const MODULES = [
  {
    title: 'Live Dashboard & Charts',
    desc: 'Instant floor occupancy, 7-day booking trends, peak hours, and today’s schedule.',
    icon: LayoutDashboard,
    tint: '#eef2ff',
    color: '#4338ca',
  },
  {
    title: 'Smart Reservations',
    desc: 'Book, edit, search by guest name or phone, and prevent overlapping table conflicts.',
    icon: CalendarCheck,
    tint: '#fff7ed',
    color: '#ea580c',
  },
  {
    title: 'Visual Live Seating',
    desc: 'Interactive floor layout for Available, Reserved, Occupied, and Cleaning transitions.',
    icon: Armchair,
    tint: '#dcfce7',
    color: '#15803d',
  },
  {
    title: 'Fast Walk-in Desk',
    desc: 'Auto-suggests the smallest suitable open table to seat walk-in guests immediately.',
    icon: UserPlus,
    tint: '#f3e8ff',
    color: '#7e22ce',
  },
  {
    title: 'FIFO Waitlist Queue',
    desc: 'Track waiting parties by queue position and assign tables in one click.',
    icon: Clock,
    tint: '#fef3c7',
    color: '#b45309',
  },
  {
    title: 'Tables & Staff Control',
    desc: 'Manage seating capacities, zones, and Manager-controlled Waiter accounts.',
    icon: Users,
    tint: '#ffe4e6',
    color: '#be123c',
  },
];

export default function HomePage() {
  const { user, isAuthenticated } = useAuth();

  return (
    <div className="home-shell">
      <header className="home-nav">
        <Link to="/home" aria-label="RestroDesk Home">
          <BrandLogo size={36} subtitle="Restaurant Operations" />
        </Link>

        <div className="form-actions">
          {isAuthenticated && user ? (
            <Link to="/dashboard" className="ui-btn ui-btn-primary ui-btn-md">
              <LayoutDashboard size={15} />
              <span>Open Dashboard</span>
            </Link>
          ) : (
            <Link to="/login" className="ui-btn ui-btn-primary ui-btn-md">
              <LogIn size={15} />
              <span>Employee Sign In</span>
            </Link>
          )}
        </div>
      </header>

      <main className="home-content">
        <section className="home-hero">
          <div style={{ position: 'relative', zIndex: 1 }}>
            <span className="home-hero-badge">
              <Sparkles size={14} />
              <span>Employee Operations Platform</span>
            </span>

            <h1 style={{ margin: '0 0 0.85rem', fontSize: '2.15rem', lineHeight: 1.15, fontWeight: 800 }}>
              Run Your Dining Floor Faster with <span style={{ color: '#fb923c' }}>RestroDesk</span>
            </h1>

            <p style={{ margin: '0 0 1.5rem', fontSize: '1rem', color: 'rgba(224, 231, 255, 0.9)', maxWidth: '580px' }}>
              A unified workspace built for restaurant Managers and Waiters to manage reservations,
              smart smallest-table allocation, walk-ins, live seating, and waitlists without friction.
            </p>

            <div className="form-actions">
              {isAuthenticated && user ? (
                <Link to="/dashboard" className="ui-btn ui-btn-primary ui-btn-md">
                  <span>Go to {formatRoleLabel(user.role)} Dashboard</span>
                  <ArrowRight size={16} />
                </Link>
              ) : (
                <Link to="/login" className="ui-btn ui-btn-primary ui-btn-md">
                  <LogIn size={16} />
                  <span>Sign In to RestroDesk</span>
                </Link>
              )}
            </div>
          </div>

          <div className="home-hero-panel">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
              <RestroDeskEmblem size={44} />
              <div>
                <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>RestroDesk Bistro</div>
                <div style={{ fontSize: '0.78rem', color: 'rgba(224, 231, 255, 0.78)' }}>
                  Manager &amp; Waiter Operations Suite
                </div>
              </div>
            </div>

            <div className="home-stat-row">
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem' }}>
                <ShieldCheck size={16} color="#fb923c" />
                Manager Controls
              </span>
              <strong>Tables, Staff &amp; Floor</strong>
            </div>

            <div className="home-stat-row">
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem' }}>
                <UserCheck size={16} color="#a5b4fc" />
                Waiter Desk
              </span>
              <strong>Bookings, Walk-ins &amp; Seating</strong>
            </div>

            <div className="home-stat-row">
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem' }}>
                <LayoutGrid size={16} color="#34d399" />
                Smart Allocation
              </span>
              <strong>Zero Double-Booking</strong>
            </div>
          </div>
        </section>

        <section>
          <div style={{ marginBottom: '1rem' }}>
            <h2 style={{ margin: 0, fontSize: '1.28rem', fontWeight: 700 }}>
              Built for Fast Service on the Floor
            </h2>
            <p style={{ margin: '0.2rem 0 0', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
              Seven streamlined operational screens tailored to restaurant staff workflows.
            </p>
          </div>

          <div className="grid-3">
            {MODULES.map(({ title, desc, icon: Icon, tint, color }) => (
              <div key={title} className="home-feature-card">
                <span className="kpi-icon-box" style={{ background: tint, color, width: 38, height: 38 }}>
                  <Icon size={19} />
                </span>
                <h3 style={{ margin: '0.2rem 0 0', fontSize: '1rem', fontWeight: 700 }}>{title}</h3>
                <p style={{ margin: 0, fontSize: '0.86rem', color: 'var(--text-secondary)' }}>{desc}</p>
              </div>
            ))}
          </div>
        </section>
      </main>

      <footer className="home-footer">
        RestroDesk · Smart Restaurant Reservation &amp; Seating Operations
      </footer>
    </div>
  );
}
