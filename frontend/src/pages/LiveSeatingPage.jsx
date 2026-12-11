import { useCallback, useEffect, useState } from 'react';
import { Armchair, CheckCircle2, RefreshCw, Sparkles, Utensils } from 'lucide-react';
import {
  completeReservation,
  createWalkIn,
  fetchReservations,
  seatReservation,
} from '../api/reservationApi';
import { fetchActiveTables, updateTableStatus } from '../api/tableApi';
import FloorPlanGrid from '../components/common/FloorPlanGrid';
import { Alert, Button, Card, Loader, StatusBadge } from '../components/ui';
import {
  formatLocalDate,
  formatTimeDisplay,
  getTableStatusBadge,
} from '../utils/statusFormatters';

const TABLE_STATUSES = ['AVAILABLE', 'RESERVED', 'OCCUPIED', 'CLEANING'];

export default function LiveSeatingPage() {
  const [tables, setTables] = useState([]);
  const [activeReservations, setActiveReservations] = useState([]);
  const [selectedTableId, setSelectedTableId] = useState(null);

  const [walkInName, setWalkInName] = useState('');
  const [walkInPhone, setWalkInPhone] = useState('');
  const [walkInParty, setWalkInParty] = useState(2);

  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [feedback, setFeedback] = useState(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const today = formatLocalDate(new Date());
      const [tablesRes, seatedRes, todayRes] = await Promise.all([
        fetchActiveTables(),
        fetchReservations({ status: 'SEATED', page: 0, size: 50 }),
        fetchReservations({ date: today, page: 0, size: 50 }),
      ]);

      const tableList = tablesRes.data || [];
      setTables(tableList);

      const merged = [
        ...(seatedRes.data?.content || []),
        ...(todayRes.data?.content || []).filter(
          (r) => r.status === 'CONFIRMED' || r.status === 'CHECKED_IN'
        ),
      ];
      setActiveReservations(merged);

      setSelectedTableId((prev) => prev || tableList[0]?.id || null);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const selectedTable = tables.find((t) => t.id === selectedTableId) || null;
  const seatedOnTable = selectedTable
    ? activeReservations.find((r) => r.tableId === selectedTable.id && r.status === 'SEATED')
    : null;
  const upcomingReservations = activeReservations.filter(
    (r) => r.status === 'CONFIRMED' || r.status === 'CHECKED_IN'
  );

  const runAction = async (fn, msg) => {
    setBusy(true);
    setError(null);
    setFeedback(null);
    try {
      await fn();
      setFeedback(msg);
      await loadData();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const handleSeatWalkInAtSelected = (event) => {
    event.preventDefault();
    if (!selectedTable) return;
    runAction(
      async () => {
        await createWalkIn({
          guestName: walkInName,
          guestPhone: walkInPhone,
          partySize: Number(walkInParty),
          tableId: selectedTable.id,
        });
        setWalkInName('');
        setWalkInPhone('');
      },
      `Seated ${walkInName} at Table ${selectedTable.tableNumber}.`
    );
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-title-group">
          <span className="page-icon-badge"><Armchair size={20} /></span>
          <div>
            <h1 className="page-title">Live Seating</h1>
            <p className="page-description">
              Click any table on the floor plan to assign guests, complete dining sessions, or mark tables ready.
            </p>
          </div>
        </div>

        <Button variant="secondary" onClick={loadData} loading={loading}>
          {!loading && <RefreshCw size={15} />}
          <span>Refresh Floor</span>
        </Button>
      </div>

      {feedback && <Alert variant="success" title="Updated" message={feedback} />}
      {error && <Alert variant="error" title="Action Failed" message={error.message} />}

      {loading && tables.length === 0 ? (
        <Loader block label="Loading floor plan..." />
      ) : (
        <div className="seating-split">
          <Card title="Floor Layout" subtitle="Select a table to manage seating" icon={Armchair}>
            <FloorPlanGrid
              tables={tables}
              selectedTableId={selectedTable?.id}
              onSelectTable={(t) => {
                setSelectedTableId(t.id);
                setWalkInParty(Math.min(2, t.capacity));
              }}
            />
          </Card>

          <Card
            title={selectedTable ? `Table ${selectedTable.tableNumber}` : 'Select a Table'}
            subtitle={selectedTable ? `${selectedTable.zone} · ${selectedTable.capacity} seats` : ''}
            icon={Utensils}
            action={
              selectedTable && (
                <StatusBadge
                  status={getTableStatusBadge(selectedTable.status).variant}
                  label={getTableStatusBadge(selectedTable.status).label}
                />
              )
            }
          >
            {!selectedTable ? (
              <p style={{ margin: 0, color: 'var(--text-muted)' }}>
                Click a table on the floor plan to begin.
              </p>
            ) : (
              <div className="form-stack">
                {seatedOnTable && (
                  <div className="suggestion-box" style={{ background: '#eff6ff', borderColor: '#bfdbfe' }}>
                    <div style={{ fontWeight: 700, color: '#1d4ed8' }}>
                      Seated Party: {seatedOnTable.guestName} ({seatedOnTable.partySize} guests)
                    </div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '0.2rem' }}>
                      Code: {seatedOnTable.confirmationCode}
                      {seatedOnTable.guestPhone ? ` · ${seatedOnTable.guestPhone}` : ''}
                    </div>
                    <div style={{ marginTop: '0.75rem' }}>
                      <Button
                        variant="primary"
                        loading={busy}
                        onClick={() =>
                          runAction(
                            () => completeReservation(seatedOnTable.id),
                            `Dining session completed; Table ${selectedTable.tableNumber} marked CLEANING.`
                          )
                        }
                      >
                        <CheckCircle2 size={15} />
                        <span>Complete Dining Session</span>
                      </Button>
                    </div>
                  </div>
                )}

                {selectedTable.status === 'CLEANING' && (
                  <Button
                    variant="primary"
                    loading={busy}
                    onClick={() =>
                      runAction(
                        () => updateTableStatus(selectedTable.id, 'AVAILABLE'),
                        `Table ${selectedTable.tableNumber} is now AVAILABLE.`
                      )
                    }
                  >
                    <Sparkles size={15} />
                    <span>Mark Table Clean &amp; Available</span>
                  </Button>
                )}

                {selectedTable.status === 'AVAILABLE' && (
                  <form className="form-stack" onSubmit={handleSeatWalkInAtSelected}>
                    <div style={{ fontWeight: 600, fontSize: '0.86rem' }}>
                      Assign Walk-in Guest to {selectedTable.tableNumber}
                    </div>
                    <input
                      type="text"
                      required
                      className="form-input"
                      placeholder="Guest name"
                      value={walkInName}
                      onChange={(e) => setWalkInName(e.target.value)}
                    />
                    <div className="grid-2">
                      <input
                        type="tel"
                        className="form-input"
                        placeholder="Phone (optional)"
                        value={walkInPhone}
                        onChange={(e) => setWalkInPhone(e.target.value)}
                      />
                      <input
                        type="number"
                        min={1}
                        max={selectedTable.capacity}
                        required
                        className="form-input"
                        value={walkInParty}
                        onChange={(e) => setWalkInParty(e.target.value)}
                      />
                    </div>
                    <Button type="submit" variant="primary" loading={busy}>
                      Assign &amp; Seat Now
                    </Button>
                  </form>
                )}

                {(selectedTable.status === 'AVAILABLE' || selectedTable.status === 'RESERVED') && (
                  <div>
                    <div className="form-label">Seat Today&apos;s Reservation</div>
                    {upcomingReservations.filter((r) => r.tableId === selectedTable.id).length === 0 ? (
                      <p style={{ margin: 0, fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                        No confirmed reservation assigned to {selectedTable.tableNumber} for today.
                      </p>
                    ) : (
                      <div className="form-stack">
                        {upcomingReservations
                          .filter((r) => r.tableId === selectedTable.id)
                          .map((r) => (
                            <div
                              key={r.id}
                              style={{
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'space-between',
                                gap: '0.5rem',
                                padding: '0.55rem 0.7rem',
                                border: '1px solid var(--border-color)',
                                borderRadius: 'var(--radius-sm)',
                              }}
                            >
                              <div>
                                <div style={{ fontWeight: 600, fontSize: '0.85rem' }}>{r.guestName}</div>
                                <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                                  {formatTimeDisplay(r.startTime)} · {r.partySize} guests
                                </div>
                              </div>
                              <Button
                                variant="primary"
                                size="sm"
                                loading={busy}
                                onClick={() =>
                                  runAction(
                                    () => seatReservation(r.id),
                                    `Seated ${r.guestName} at ${selectedTable.tableNumber}.`
                                  )
                                }
                              >
                                Seat
                              </Button>
                            </div>
                          ))}
                      </div>
                    )}
                  </div>
                )}

                <div style={{ paddingTop: '0.5rem', borderTop: '1px solid var(--border-color)' }}>
                  <div className="form-label">Set Table Status</div>
                  <div className="form-actions">
                    {TABLE_STATUSES.map((st) => (
                      <Button
                        key={st}
                        variant={selectedTable.status === st ? 'primary' : 'secondary'}
                        size="sm"
                        disabled={busy || selectedTable.status === st}
                        onClick={() =>
                          runAction(
                            () => updateTableStatus(selectedTable.id, st),
                            `Table ${selectedTable.tableNumber} updated to ${st}.`
                          )
                        }
                      >
                        {st}
                      </Button>
                    ))}
                  </div>
                </div>
              </div>
            )}
          </Card>
        </div>
      )}
    </div>
  );
}
