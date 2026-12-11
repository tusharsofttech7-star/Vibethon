import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Armchair,
  BarChart3,
  CalendarCheck,
  CheckCircle2,
  Clock,
  LayoutGrid,
  PieChart,
  Plus,
  RefreshCw,
  UserPlus,
  Utensils,
} from 'lucide-react';
import {
  checkInReservation,
  completeReservation,
  fetchDashboardSummary,
  seatReservation,
} from '../api/reservationApi';
import { RestroDeskEmblem } from '../components/common/BrandLogo';
import {
  BookingsActivityChart,
  FloorOccupancyChart,
} from '../components/common/DashboardCharts';
import { Alert, Button, Card, Loader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import {
  formatRoleLabel,
  formatTimeDisplay,
  getReservationStatusBadge,
} from '../utils/statusFormatters';

export default function DashboardPage() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [busyId, setBusyId] = useState(null);
  const [feedback, setFeedback] = useState(null);

  const loadSummary = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await fetchDashboardSummary();
      setSummary(res.data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSummary();
  }, [loadSummary]);

  const handleQuickAction = async (id, fn, msg) => {
    setBusyId(id);
    setError(null);
    setFeedback(null);
    try {
      await fn(id);
      setFeedback(msg);
      await loadSummary();
    } catch (err) {
      setError(err);
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="page-container">
      <div className="hero-banner">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.9rem', position: 'relative', zIndex: 1 }}>
          <RestroDeskEmblem size={44} />
          <div>
            <h1 style={{ margin: 0, fontSize: '1.35rem', fontWeight: 800 }}>
              Welcome back, {user?.fullName || 'Team'}
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'rgba(224,231,255,0.88)', marginTop: '0.18rem' }}>
              RestroDesk · {formatRoleLabel(user?.role)} Shift Overview ·{' '}
              {summary
                ? `${summary.availableTables} of ${summary.totalTables} tables ready · ${summary.waitingGuests} waiting`
                : 'Loading floor status...'}
            </div>
          </div>
        </div>

        <div className="form-actions" style={{ position: 'relative', zIndex: 1 }}>
          <Button variant="secondary" onClick={loadSummary} loading={loading}>
            {!loading && <RefreshCw size={15} />}
            <span>Refresh</span>
          </Button>
          <Link
            to="/reservations"
            className="ui-btn ui-btn-secondary ui-btn-md"
            style={{ background: '#ffffff', color: '#3730a3' }}
          >
            <Plus size={15} />
            <span>New Reservation</span>
          </Link>
          <Link to="/walk-in" className="ui-btn ui-btn-primary ui-btn-md">
            <UserPlus size={15} />
            <span>Seat Walk-in</span>
          </Link>
        </div>
      </div>

      {feedback && <Alert variant="success" title="Updated" message={feedback} />}
      {error && <Alert variant="error" title="Error" message={error.message} onRetry={loadSummary} />}

      {loading && !summary ? (
        <Loader block label="Loading RestroDesk dashboard..." />
      ) : summary ? (
        <>
          <div className="grid-5">
            <div className="kpi-card kpi-card-indigo">
              <div className="kpi-header">
                <span>Total Tables</span>
                <span className="kpi-icon-box" style={{ background: '#eef2ff', color: '#4338ca' }}>
                  <LayoutGrid size={16} />
                </span>
              </div>
              <div className="kpi-value">{summary.totalTables}</div>
              <div className="kpi-sub">Active dining tables</div>
            </div>

            <div className="kpi-card kpi-card-emerald">
              <div className="kpi-header">
                <span>Available Tables</span>
                <span className="kpi-icon-box" style={{ background: '#dcfce7', color: '#15803d' }}>
                  <CheckCircle2 size={16} />
                </span>
              </div>
              <div className="kpi-value" style={{ color: '#15803d' }}>{summary.availableTables}</div>
              <div className="kpi-sub">Ready for seating</div>
            </div>

            <div className="kpi-card kpi-card-indigo">
              <div className="kpi-header">
                <span>Occupied Tables</span>
                <span className="kpi-icon-box" style={{ background: '#e0e7ff', color: '#3730a3' }}>
                  <Utensils size={16} />
                </span>
              </div>
              <div className="kpi-value" style={{ color: '#3730a3' }}>{summary.occupiedTables}</div>
              <div className="kpi-sub">Active dining parties</div>
            </div>

            <div className="kpi-card kpi-card-coral">
              <div className="kpi-header">
                <span>Today&apos;s Reservations</span>
                <span className="kpi-icon-box" style={{ background: '#fff7ed', color: '#ea580c' }}>
                  <CalendarCheck size={16} />
                </span>
              </div>
              <div className="kpi-value" style={{ color: '#ea580c' }}>{summary.todaysReservations}</div>
              <div className="kpi-sub">Booked for today</div>
            </div>

            <div className="kpi-card kpi-card-rose">
              <div className="kpi-header">
                <span>Waiting Guests</span>
                <span className="kpi-icon-box" style={{ background: '#ffe4e6', color: '#be123c' }}>
                  <Clock size={16} />
                </span>
              </div>
              <div className="kpi-value" style={{ color: '#be123c' }}>{summary.waitingGuests}</div>
              <div className="kpi-sub">Waitlist queue</div>
            </div>
          </div>

          <div className="grid-2">
            <Card
              title="Floor Status & Occupancy"
              subtitle="Real-time table breakdown across dining zones"
              icon={PieChart}
              action={
                <Link to="/seating" className="ui-btn ui-btn-secondary ui-btn-sm">
                  <Armchair size={14} />
                  <span>Live Seating</span>
                </Link>
              }
            >
              <FloorOccupancyChart
                totalTables={summary.totalTables}
                availableTables={summary.availableTables}
                occupiedTables={summary.occupiedTables}
                reservedTables={summary.reservedTables}
                cleaningTables={summary.cleaningTables}
              />
            </Card>

            <Card
              title="Bookings & Dining Activity"
              subtitle="Reservation trend & peak hours from live database"
              icon={BarChart3}
            >
              <BookingsActivityChart
                dailyBookings={summary.dailyBookings || []}
                hourlyLoad={summary.hourlyLoad || []}
              />
            </Card>
          </div>

          <Card
            title="Today's Active & Upcoming Reservations"
            subtitle="Fast check-in, seating, and dining session completion"
            icon={CalendarCheck}
            action={
              <Link to="/reservations" className="ui-btn ui-btn-secondary ui-btn-sm">
                View All
              </Link>
            }
          >
            {!summary.todaysSchedule?.length ? (
              <p style={{ margin: 0, color: 'var(--text-muted)' }}>
                No active reservations scheduled for today.
              </p>
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Time</th>
                      <th>Guest</th>
                      <th>Party</th>
                      <th>Table</th>
                      <th>Status</th>
                      <th>Quick Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {summary.todaysSchedule.map((r) => {
                      const badge = getReservationStatusBadge(r.status);
                      return (
                        <tr key={r.id}>
                          <td className="mono" style={{ fontWeight: 600 }}>{formatTimeDisplay(r.startTime)}</td>
                          <td>
                            <div style={{ fontWeight: 600 }}>{r.guestName}</div>
                            <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                              {r.guestPhone || r.confirmationCode}
                            </div>
                          </td>
                          <td>{r.partySize} guests</td>
                          <td><strong>{r.tableNumber}</strong> ({r.tableZone})</td>
                          <td><StatusBadge status={badge.variant} label={badge.label} /></td>
                          <td>
                            <div className="form-actions">
                              {r.status === 'CONFIRMED' && (
                                <Button
                                  variant="secondary"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => handleQuickAction(r.id, checkInReservation, `${r.guestName} checked in.`)}
                                >
                                  Check In
                                </Button>
                              )}
                              {(r.status === 'CONFIRMED' || r.status === 'CHECKED_IN') && (
                                <Button
                                  variant="primary"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => handleQuickAction(r.id, seatReservation, `${r.guestName} seated at ${r.tableNumber}.`)}
                                >
                                  Seat
                                </Button>
                              )}
                              {r.status === 'SEATED' && (
                                <Button
                                  variant="primary"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => handleQuickAction(r.id, completeReservation, `Session completed; ${r.tableNumber} marked CLEANING.`)}
                                >
                                  Complete
                                </Button>
                              )}
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </>
      ) : null}
    </div>
  );
}
