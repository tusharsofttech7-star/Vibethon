import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Clock, Sparkles, UserPlus } from 'lucide-react';
import { createWalkIn, suggestWalkInTable } from '../api/reservationApi';
import { addWaitlistEntry } from '../api/waitlistApi';
import { Alert, Button, Card, Loader } from '../components/ui';
import { formatLocalDate } from '../utils/statusFormatters';

export default function WalkInPage() {
  const [guestName, setGuestName] = useState('');
  const [guestPhone, setGuestPhone] = useState('');
  const [partySize, setPartySize] = useState(2);
  const [selectedTableId, setSelectedTableId] = useState('');
  const [notes, setNotes] = useState('');

  const [suggestion, setSuggestion] = useState(null);
  const [loadingSuggest, setLoadingSuggest] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [seatedRecord, setSeatedRecord] = useState(null);
  const [waitlistAdded, setWaitlistAdded] = useState(null);

  const loadSuggestion = useCallback(async (size) => {
    setLoadingSuggest(true);
    setError(null);
    try {
      const res = await suggestWalkInTable(Number(size));
      setSuggestion(res.data);
      setSelectedTableId('');
    } catch (err) {
      setSuggestion(null);
      setError(err);
    } finally {
      setLoadingSuggest(false);
    }
  }, []);

  useEffect(() => {
    loadSuggestion(partySize);
  }, [partySize, loadSuggestion]);

  const handleSeatWalkIn = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    setSeatedRecord(null);
    setWaitlistAdded(null);
    try {
      const res = await createWalkIn({
        guestName,
        guestPhone,
        partySize: Number(partySize),
        tableId: selectedTableId ? Number(selectedTableId) : null,
        notes,
      });
      setSeatedRecord(res.data);
      setGuestName('');
      setGuestPhone('');
      setNotes('');
      await loadSuggestion(partySize);
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  const handleSendToWaitlist = async () => {
    if (!guestName.trim()) {
      setError({ message: 'Please enter the guest name before adding to the waitlist.' });
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      const now = new Date();
      const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
      const res = await addWaitlistEntry({
        guestName,
        guestPhone,
        requestedDate: formatLocalDate(now),
        requestedTime: timeStr,
        partySize: Number(partySize),
        notes,
      });
      setWaitlistAdded(res.data);
      setGuestName('');
      setGuestPhone('');
      setNotes('');
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  const availableTables = (suggestion?.tables || []).filter((t) => t.availableForSlot);
  const recommended = suggestion?.recommendedTable;

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-title-group">
          <span className="page-icon-badge"><UserPlus size={20} /></span>
          <div>
            <h1 className="page-title">Walk-in Seating</h1>
            <p className="page-description">
              Quickly seat walk-in guests with automatic smallest-suitable-table recommendation.
            </p>
          </div>
        </div>
      </div>

      {seatedRecord && (
        <Alert
          variant="success"
          title={`Seated ${seatedRecord.guestName} at Table ${seatedRecord.tableNumber}`}
          message={`Table ${seatedRecord.tableNumber} (${seatedRecord.tableZone}) is now OCCUPIED for ${seatedRecord.partySize} guests.`}
        />
      )}

      {waitlistAdded && (
        <Alert
          variant="info"
          title={`Added ${waitlistAdded.guestName} to Waitlist (Position #${waitlistAdded.queuePosition || 1})`}
          message="Guest added to the waiting queue."
        />
      )}

      {error && <Alert variant="error" title="Walk-in Error" message={error.message} />}

      <div className="grid-2">
        <Card title="Guest Information" icon={UserPlus}>
          <form className="form-stack" onSubmit={handleSeatWalkIn}>
            <div>
              <label htmlFor="wi-name" className="form-label">Guest Name</label>
              <input
                id="wi-name"
                type="text"
                required
                className="form-input"
                value={guestName}
                onChange={(e) => setGuestName(e.target.value)}
                placeholder="Jane Smith"
              />
            </div>

            <div>
              <label htmlFor="wi-phone" className="form-label">Phone Number (Optional)</label>
              <input
                id="wi-phone"
                type="tel"
                className="form-input"
                value={guestPhone}
                onChange={(e) => setGuestPhone(e.target.value)}
                placeholder="+1-555-0188"
              />
            </div>

            <div>
              <label htmlFor="wi-party" className="form-label">Party Size</label>
              <div className="form-actions" style={{ marginBottom: '0.5rem' }}>
                {[1, 2, 4, 6, 8].map((n) => (
                  <Button
                    key={n}
                    variant={Number(partySize) === n ? 'primary' : 'secondary'}
                    size="sm"
                    onClick={() => setPartySize(n)}
                  >
                    {n}
                  </Button>
                ))}
              </div>
              <input
                id="wi-party"
                type="number"
                min={1}
                max={20}
                required
                className="form-input"
                value={partySize}
                onChange={(e) => setPartySize(Number(e.target.value) || 1)}
              />
            </div>

            <div>
              <label htmlFor="wi-notes" className="form-label">Notes (Optional)</label>
              <input
                id="wi-notes"
                type="text"
                className="form-input"
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Booth preference, high chair..."
              />
            </div>

            {recommended ? (
              <div className="form-actions">
                <Button type="submit" variant="primary" loading={submitting}>
                  <UserPlus size={15} />
                  <span>Assign Table Immediately</span>
                </Button>
                <Link to="/seating" className="ui-btn ui-btn-secondary ui-btn-md">
                  View Live Seating
                </Link>
              </div>
            ) : (
              <Button variant="primary" onClick={handleSendToWaitlist} loading={submitting}>
                <Clock size={15} />
                <span>Add Guest to Waitlist</span>
              </Button>
            )}
          </form>
        </Card>

        <Card title="Smart Table Suggestion" icon={Sparkles}>
          {loadingSuggest ? (
            <Loader block label="Finding best available table..." />
          ) : recommended ? (
            <div className="form-stack">
              <div className="suggestion-box">
                <div style={{ fontWeight: 700, fontSize: '1.05rem', color: '#15803d' }}>
                  Recommended: Table {recommended.tableNumber}
                </div>
                <div style={{ fontSize: '0.88rem', color: 'var(--text-secondary)', marginTop: '0.25rem' }}>
                  Zone: <strong>{recommended.zone}</strong> · Capacity: <strong>{recommended.capacity} seats</strong>
                </div>
              </div>

              <div>
                <label htmlFor="wi-table-override" className="form-label">Override Table (Optional)</label>
                <select
                  id="wi-table-override"
                  className="form-select"
                  value={selectedTableId}
                  onChange={(e) => setSelectedTableId(e.target.value)}
                >
                  <option value="">
                    Use Recommended ({recommended.tableNumber} · {recommended.capacity} seats)
                  </option>
                  {availableTables.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.tableNumber} — {t.capacity} seats ({t.zone})
                    </option>
                  ))}
                </select>
              </div>
            </div>
          ) : (
            <Alert
              variant="warning"
              title="No Suitable Table Available Right Now"
              message={`All tables that seat ${partySize} or more guests are currently occupied, cleaning, or booked. Add this party to the Waitlist on the left.`}
            />
          )}
        </Card>
      </div>
    </div>
  );
}
