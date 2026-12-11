import { useCallback, useEffect, useState } from 'react';
import { CalendarCheck, Edit3, Plus, Sparkles, XCircle } from 'lucide-react';
import {
  cancelReservation,
  checkInReservation,
  completeReservation,
  createReservation,
  fetchReservations,
  markNoShow,
  seatReservation,
  updateReservation,
} from '../api/reservationApi';
import { checkAvailability } from '../api/tableApi';
import {
  Alert,
  Button,
  Card,
  Loader,
  Modal,
  Pagination,
  StatusBadge,
} from '../components/ui';
import { useDebounce } from '../hooks/useDebounce';
import {
  formatLocalDate,
  formatTimeDisplay,
  getReservationStatusBadge,
  getSuggestedBookingSlot,
} from '../utils/statusFormatters';

const STATUS_OPTIONS = ['', 'CONFIRMED', 'CHECKED_IN', 'SEATED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'];

export default function ReservationsPage() {
  const [searchInput, setSearchInput] = useState('');
  const debouncedSearch = useDebounce(searchInput, 350);
  const [dateFilter, setDateFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);

  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [feedback, setFeedback] = useState(null);
  const [busyId, setBusyId] = useState(null);

  const defaultSlot = getSuggestedBookingSlot();
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({
    guestName: '',
    guestPhone: '',
    reservationDate: defaultSlot.date,
    startTime: defaultSlot.time,
    partySize: 2,
    tableId: '',
    specialRequests: '',
  });
  const [availability, setAvailability] = useState(null);
  const [checkingAvail, setCheckingAvail] = useState(false);
  const [saving, setSaving] = useState(false);
  const [modalError, setModalError] = useState(null);

  const loadReservations = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await fetchReservations({
        date: dateFilter || undefined,
        status: statusFilter || undefined,
        search: debouncedSearch || undefined,
        page,
        size: 10,
      });
      setData(res.data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [dateFilter, statusFilter, debouncedSearch, page]);

  useEffect(() => {
    loadReservations();
  }, [loadReservations]);

  const probeTableRecommendation = async (targetDate, targetTime, targetParty) => {
    setCheckingAvail(true);
    setModalError(null);
    try {
      const res = await checkAvailability({
        date: targetDate,
        time: targetTime,
        partySize: Number(targetParty),
      });
      setAvailability(res.data);
    } catch (err) {
      setAvailability(null);
      setModalError(err);
    } finally {
      setCheckingAvail(false);
    }
  };

  const openCreateModal = () => {
    const slot = getSuggestedBookingSlot();
    setEditing(null);
    setForm({
      guestName: '',
      guestPhone: '',
      reservationDate: slot.date,
      startTime: slot.time,
      partySize: 2,
      tableId: '',
      specialRequests: '',
    });
    setModalError(null);
    setAvailability(null);
    setModalOpen(true);
    probeTableRecommendation(slot.date, slot.time, 2);
  };

  const openEditModal = (r) => {
    setEditing(r);
    setForm({
      guestName: r.guestName || '',
      guestPhone: r.guestPhone || '',
      reservationDate: r.reservationDate,
      startTime: formatTimeDisplay(r.startTime),
      partySize: r.partySize,
      tableId: r.tableId ? String(r.tableId) : '',
      specialRequests: r.specialRequests || '',
    });
    setModalError(null);
    setAvailability(null);
    setModalOpen(true);
  };

  const handleSave = async (event) => {
    event.preventDefault();
    setSaving(true);
    setModalError(null);
    setFeedback(null);

    const payload = {
      guestName: form.guestName,
      guestPhone: form.guestPhone,
      reservationDate: form.reservationDate,
      startTime: form.startTime,
      partySize: Number(form.partySize),
      tableId: form.tableId ? Number(form.tableId) : null,
      specialRequests: form.specialRequests,
    };

    try {
      if (editing) {
        const res = await updateReservation(editing.id, payload);
        setFeedback(`Updated reservation ${res.data.confirmationCode} (${res.data.tableNumber}).`);
      } else {
        const res = await createReservation(payload);
        setFeedback(`Created reservation ${res.data.confirmationCode} at Table ${res.data.tableNumber}.`);
      }
      setModalOpen(false);
      await loadReservations();
    } catch (err) {
      setModalError(err);
    } finally {
      setSaving(false);
    }
  };

  const runAction = async (id, fn, successMessage) => {
    setBusyId(id);
    setError(null);
    setFeedback(null);
    try {
      await fn(id);
      setFeedback(successMessage);
      await loadReservations();
    } catch (err) {
      setError(err);
    } finally {
      setBusyId(null);
    }
  };

  const rows = data?.content || [];

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-title-group">
          <span className="page-icon-badge"><CalendarCheck size={20} /></span>
          <div>
            <h1 className="page-title">Reservations</h1>
            <p className="page-description">
              Create, edit, search, and manage guest reservations with automatic best-fit table allocation.
            </p>
          </div>
        </div>

        <Button variant="primary" onClick={openCreateModal}>
          <Plus size={15} />
          <span>New Reservation</span>
        </Button>
      </div>

      {feedback && <Alert variant="success" title="Success" message={feedback} />}
      {error && <Alert variant="error" title="Error" message={error.message} onRetry={loadReservations} />}

      <Card>
        <div className="form-grid" style={{ marginBottom: '1rem' }}>
          <div>
            <label htmlFor="res-search" className="form-label">Search Guest Name or Phone</label>
            <input
              id="res-search"
              type="text"
              className="form-input"
              value={searchInput}
              onChange={(e) => {
                setSearchInput(e.target.value);
                setPage(0);
              }}
              placeholder="Name, phone, code, or table..."
            />
          </div>

          <div>
            <label htmlFor="res-date" className="form-label">Date</label>
            <input
              id="res-date"
              type="date"
              className="form-input"
              value={dateFilter}
              onChange={(e) => {
                setDateFilter(e.target.value);
                setPage(0);
              }}
            />
          </div>

          <div>
            <label htmlFor="res-status" className="form-label">Status</label>
            <select
              id="res-status"
              className="form-select"
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Statuses</option>
              {STATUS_OPTIONS.filter(Boolean).map((st) => (
                <option key={st} value={st}>{st}</option>
              ))}
            </select>
          </div>

          <div className="form-actions">
            <Button
              variant="secondary"
              size="sm"
              onClick={() => {
                setDateFilter(formatLocalDate(new Date()));
                setPage(0);
              }}
            >
              Today
            </Button>
            <Button
              variant="ghost"
              size="sm"
              onClick={() => {
                setSearchInput('');
                setDateFilter('');
                setStatusFilter('');
                setPage(0);
              }}
            >
              Clear
            </Button>
          </div>
        </div>

        {loading && !data ? (
          <Loader block label="Loading reservations..." />
        ) : rows.length === 0 ? (
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>No reservations found.</p>
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Guest</th>
                    <th>Date &amp; Time</th>
                    <th>Party</th>
                    <th>Table</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((r) => {
                    const badge = getReservationStatusBadge(r.status);
                    return (
                      <tr key={r.id}>
                        <td>
                          <div style={{ fontWeight: 600 }}>{r.guestName}</div>
                          <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                            {r.guestPhone || 'No phone'} · <span className="mono">{r.confirmationCode}</span>
                          </div>
                        </td>
                        <td>
                          <div>{r.reservationDate}</div>
                          <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                            {formatTimeDisplay(r.startTime)} – {formatTimeDisplay(r.endTime)}
                          </div>
                        </td>
                        <td>{r.partySize}</td>
                        <td><strong>{r.tableNumber}</strong> ({r.tableZone})</td>
                        <td><StatusBadge status={badge.variant} label={badge.label} /></td>
                        <td>
                          <div className="form-actions">
                            {r.status === 'CONFIRMED' && (
                              <>
                                <Button variant="secondary" size="sm" onClick={() => openEditModal(r)}>
                                  <Edit3 size={13} />
                                  <span>Edit</span>
                                </Button>
                                <Button
                                  variant="secondary"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => runAction(r.id, checkInReservation, `Checked in ${r.guestName}.`)}
                                >
                                  Check In
                                </Button>
                              </>
                            )}
                            {(r.status === 'CONFIRMED' || r.status === 'CHECKED_IN') && (
                              <>
                                <Button
                                  variant="primary"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => runAction(r.id, seatReservation, `Seated ${r.guestName} at ${r.tableNumber}.`)}
                                >
                                  Seat
                                </Button>
                                <Button
                                  variant="ghost"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => runAction(r.id, markNoShow, `Marked ${r.guestName} as no-show.`)}
                                >
                                  No-Show
                                </Button>
                                <Button
                                  variant="danger"
                                  size="sm"
                                  loading={busyId === r.id}
                                  onClick={() => runAction(r.id, cancelReservation, `Cancelled reservation ${r.confirmationCode}.`)}
                                >
                                  <XCircle size={13} />
                                  <span>Cancel</span>
                                </Button>
                              </>
                            )}
                            {r.status === 'SEATED' && (
                              <Button
                                variant="primary"
                                size="sm"
                                loading={busyId === r.id}
                                onClick={() => runAction(r.id, completeReservation, `Completed dining session at ${r.tableNumber}.`)}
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

            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </Card>

      <Modal
        isOpen={modalOpen}
        title={editing ? `Edit Reservation ${editing.confirmationCode}` : 'New Guest Reservation'}
        onClose={() => setModalOpen(false)}
      >
        <form className="form-stack" onSubmit={handleSave}>
          {modalError && <Alert variant="error" title="Cannot Save" message={modalError.message} />}

          <div className="grid-2">
            <div>
              <label htmlFor="form-gname" className="form-label">Guest Name</label>
              <input
                id="form-gname"
                type="text"
                required
                className="form-input"
                value={form.guestName}
                onChange={(e) => setForm((p) => ({ ...p, guestName: e.target.value }))}
                placeholder="John Doe"
              />
            </div>

            <div>
              <label htmlFor="form-gphone" className="form-label">Guest Phone</label>
              <input
                id="form-gphone"
                type="tel"
                className="form-input"
                value={form.guestPhone}
                onChange={(e) => setForm((p) => ({ ...p, guestPhone: e.target.value }))}
                placeholder="+1-555-0142"
              />
            </div>
          </div>

          <div className="form-grid">
            <div>
              <label htmlFor="form-date" className="form-label">Date</label>
              <input
                id="form-date"
                type="date"
                required
                className="form-input"
                value={form.reservationDate}
                onChange={(e) => setForm((p) => ({ ...p, reservationDate: e.target.value }))}
              />
            </div>

            <div>
              <label htmlFor="form-time" className="form-label">Start Time</label>
              <input
                id="form-time"
                type="time"
                required
                className="form-input"
                value={form.startTime}
                onChange={(e) => setForm((p) => ({ ...p, startTime: e.target.value }))}
              />
            </div>

            <div>
              <label htmlFor="form-party" className="form-label">Party Size</label>
              <input
                id="form-party"
                type="number"
                min={1}
                max={20}
                required
                className="form-input"
                value={form.partySize}
                onChange={(e) => setForm((p) => ({ ...p, partySize: e.target.value }))}
              />
            </div>
          </div>

          <div className="form-actions">
            <Button
              variant="secondary"
              size="sm"
              loading={checkingAvail}
              onClick={() => probeTableRecommendation(form.reservationDate, form.startTime, form.partySize)}
            >
              <Sparkles size={14} />
              <span>Check Best-Fit Table</span>
            </Button>
          </div>

          {availability?.recommendedTable && (
            <div className="suggestion-box">
              <strong>Recommended Table:</strong> {availability.recommendedTable.tableNumber} ({availability.recommendedTable.capacity} seats · {availability.recommendedTable.zone})
            </div>
          )}

          <div>
            <label htmlFor="form-table" className="form-label">Table Assignment</label>
            <select
              id="form-table"
              className="form-select"
              value={form.tableId}
              onChange={(e) => setForm((p) => ({ ...p, tableId: e.target.value }))}
            >
              <option value="">Smart Auto-Assign (Smallest Suitable Available)</option>
              {(availability?.tables || [])
                .filter((t) => t.availableForSlot)
                .map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.tableNumber} — {t.capacity} seats ({t.zone}){t.recommended ? ' ★ Best Fit' : ''}
                  </option>
                ))}
            </select>
          </div>

          <div>
            <label htmlFor="form-notes" className="form-label">Special Requests</label>
            <input
              id="form-notes"
              type="text"
              className="form-input"
              value={form.specialRequests}
              onChange={(e) => setForm((p) => ({ ...p, specialRequests: e.target.value }))}
              placeholder="Birthday table, allergies, high chair..."
            />
          </div>

          <div className="form-actions">
            <Button type="submit" variant="primary" loading={saving}>
              <CalendarCheck size={15} />
              <span>{editing ? 'Save Changes' : 'Create Reservation'}</span>
            </Button>
            <Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
