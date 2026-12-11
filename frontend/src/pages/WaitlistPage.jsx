import { useCallback, useEffect, useState } from 'react';
import { Clock, Plus, Sparkles, XCircle } from 'lucide-react';
import { fetchActiveTables } from '../api/tableApi';
import {
  addWaitlistEntry,
  assignWaitlistTable,
  cancelWaitlistEntry,
  fetchWaitlist,
} from '../api/waitlistApi';
import {
  Alert,
  Button,
  Card,
  Loader,
  Modal,
  Pagination,
  StatusBadge,
} from '../components/ui';
import {
  formatLocalDate,
  formatTimeDisplay,
  getWaitlistStatusBadge,
} from '../utils/statusFormatters';

export default function WaitlistPage() {
  const now = new Date();
  const nowTime = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;

  const [form, setForm] = useState({
    guestName: '',
    guestPhone: '',
    requestedDate: formatLocalDate(now),
    requestedTime: nowTime,
    partySize: 2,
    preferredZone: 'Any',
    notes: '',
  });

  const [statusFilter, setStatusFilter] = useState('WAITING');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [tables, setTables] = useState([]);

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState(null);
  const [feedback, setFeedback] = useState(null);

  const [assigning, setAssigning] = useState(null);
  const [assignTableId, setAssignTableId] = useState('');
  const [seatNow, setSeatNow] = useState(true);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [wlRes, tblRes] = await Promise.all([
        fetchWaitlist({ status: statusFilter || undefined, page, size: 10 }),
        fetchActiveTables(),
      ]);
      setData(wlRes.data);
      setTables(tblRes.data || []);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [statusFilter, page]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleAddGuest = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    setFeedback(null);
    try {
      const res = await addWaitlistEntry({
        ...form,
        partySize: Number(form.partySize),
      });
      setFeedback(`Added ${res.data.guestName} to waitlist at position #${res.data.queuePosition || 1}.`);
      setForm((p) => ({ ...p, guestName: '', guestPhone: '', notes: '' }));
      await loadData();
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  const handleAssignConfirm = async (event) => {
    event.preventDefault();
    if (!assigning) return;
    setBusyId(assigning.id);
    setError(null);
    setFeedback(null);
    try {
      const res = await assignWaitlistTable(assigning.id, {
        tableId: assignTableId ? Number(assignTableId) : null,
        seatImmediately: seatNow,
      });
      setFeedback(`Assigned Table ${res.data.assignedTableNumber} to ${res.data.guestName}.`);
      setAssigning(null);
      setAssignTableId('');
      await loadData();
    } catch (err) {
      setError(err);
    } finally {
      setBusyId(null);
    }
  };

  const handleCancel = async (id) => {
    setBusyId(id);
    setError(null);
    setFeedback(null);
    try {
      await cancelWaitlistEntry(id);
      setFeedback('Waitlist entry cancelled.');
      await loadData();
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
          <span className="page-icon-badge"><Clock size={20} /></span>
          <div>
            <h1 className="page-title">Waitlist</h1>
            <p className="page-description">
              Add waiting parties, track FIFO queue positions, and assign open tables as they become available.
            </p>
          </div>
        </div>

        <select
          className="form-select"
          style={{ width: 'auto' }}
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
          aria-label="Filter waitlist status"
        >
          <option value="WAITING">Waiting Queue</option>
          <option value="NOTIFIED">Table Ready</option>
          <option value="SEATED">Seated</option>
          <option value="">All Entries</option>
        </select>
      </div>

      {feedback && <Alert variant="success" title="Updated" message={feedback} />}
      {error && <Alert variant="error" title="Error" message={error.message} />}

      <Card title="Add Guest to Waitlist" icon={Plus}>
        <form className="form-grid" onSubmit={handleAddGuest}>
          <div>
            <label htmlFor="wl-name" className="form-label">Guest Name</label>
            <input
              id="wl-name"
              type="text"
              required
              className="form-input"
              value={form.guestName}
              onChange={(e) => setForm((p) => ({ ...p, guestName: e.target.value }))}
              placeholder="Sarah Connor"
            />
          </div>

          <div>
            <label htmlFor="wl-phone" className="form-label">Phone</label>
            <input
              id="wl-phone"
              type="tel"
              className="form-input"
              value={form.guestPhone}
              onChange={(e) => setForm((p) => ({ ...p, guestPhone: e.target.value }))}
              placeholder="+1-555-0177"
            />
          </div>

          <div>
            <label htmlFor="wl-party" className="form-label">Party Size</label>
            <input
              id="wl-party"
              type="number"
              min={1}
              max={20}
              required
              className="form-input"
              value={form.partySize}
              onChange={(e) => setForm((p) => ({ ...p, partySize: e.target.value }))}
            />
          </div>

          <div>
            <label htmlFor="wl-zone" className="form-label">Zone Preference</label>
            <select
              id="wl-zone"
              className="form-select"
              value={form.preferredZone}
              onChange={(e) => setForm((p) => ({ ...p, preferredZone: e.target.value }))}
            >
              <option value="Any">Any Zone</option>
              <option value="Main Hall">Main Hall</option>
              <option value="Window">Window</option>
              <option value="Patio">Patio</option>
              <option value="Private Lounge">Private Lounge</option>
            </select>
          </div>

          <div>
            <label htmlFor="wl-notes" className="form-label">Notes</label>
            <input
              id="wl-notes"
              type="text"
              className="form-input"
              value={form.notes}
              onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))}
              placeholder="Optional notes..."
            />
          </div>

          <div>
            <Button type="submit" variant="primary" loading={submitting}>
              <Clock size={15} />
              <span>Add to Queue</span>
            </Button>
          </div>
        </form>
      </Card>

      <Card title="Waitlist Queue" icon={Clock}>
        {loading && !data ? (
          <Loader block label="Loading waitlist..." />
        ) : rows.length === 0 ? (
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>No guests matching this filter.</p>
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Queue #</th>
                    <th>Guest</th>
                    <th>Party</th>
                    <th>Time</th>
                    <th>Zone Pref</th>
                    <th>Assigned Table</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((entry) => {
                    const badge = getWaitlistStatusBadge(entry.status);
                    const canAssign = entry.status === 'WAITING' || entry.status === 'NOTIFIED';
                    return (
                      <tr key={entry.id}>
                        <td className="mono" style={{ fontWeight: 700 }}>
                          {entry.queuePosition ? `#${entry.queuePosition}` : '—'}
                        </td>
                        <td>
                          <div style={{ fontWeight: 600 }}>{entry.guestName}</div>
                          <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                            {entry.guestPhone || 'No phone'}
                          </div>
                        </td>
                        <td>{entry.partySize}</td>
                        <td>
                          {entry.requestedDate} · {formatTimeDisplay(entry.requestedTime)}
                        </td>
                        <td>{entry.preferredZone || 'Any'}</td>
                        <td>{entry.assignedTableNumber || '—'}</td>
                        <td><StatusBadge status={badge.variant} label={badge.label} /></td>
                        <td>
                          {canAssign && (
                            <div className="form-actions">
                              <Button
                                variant="primary"
                                size="sm"
                                onClick={() => {
                                  setAssigning(entry);
                                  setAssignTableId('');
                                  setSeatNow(true);
                                }}
                              >
                                <Sparkles size={13} />
                                <span>Assign Table</span>
                              </Button>
                              <Button
                                variant="danger"
                                size="sm"
                                loading={busyId === entry.id}
                                onClick={() => handleCancel(entry.id)}
                              >
                                <XCircle size={13} />
                                <span>Cancel</span>
                              </Button>
                            </div>
                          )}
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
        isOpen={Boolean(assigning)}
        title={`Assign Table to ${assigning?.guestName || ''}`}
        onClose={() => setAssigning(null)}
      >
        {assigning && (
          <form className="form-stack" onSubmit={handleAssignConfirm}>
            <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-secondary)' }}>
              Party of <strong>{assigning.partySize}</strong> · Zone preference:{' '}
              <strong>{assigning.preferredZone || 'Any'}</strong>
            </p>

            <div>
              <label htmlFor="wl-assign-tbl" className="form-label">Select Table</label>
              <select
                id="wl-assign-tbl"
                className="form-select"
                value={assignTableId}
                onChange={(e) => setAssignTableId(e.target.value)}
              >
                <option value="">Smart Auto-Pick (Smallest Suitable Available)</option>
                {tables
                  .filter((t) => t.capacity >= assigning.partySize && t.status === 'AVAILABLE')
                  .map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.tableNumber} — {t.capacity} seats ({t.zone})
                    </option>
                  ))}
              </select>
            </div>

            <label style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.88rem' }}>
              <input
                type="checkbox"
                checked={seatNow}
                onChange={(e) => setSeatNow(e.target.checked)}
              />
              <span>Seat party immediately (marks table OCCUPIED)</span>
            </label>

            <div className="form-actions">
              <Button type="submit" variant="primary" loading={busyId === assigning.id}>
                Confirm Table Assignment
              </Button>
              <Button variant="secondary" onClick={() => setAssigning(null)}>Cancel</Button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
