import { useCallback, useEffect, useState } from 'react';
import { Edit3, LayoutGrid, Plus, Trash2, Users } from 'lucide-react';
import {
  createTable,
  deleteOrRetireTable,
  fetchActiveTables,
  fetchAllTablesManager,
  updateTable,
  updateTableStatus,
} from '../api/tableApi';
import { Alert, Button, Card, Loader, Modal, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { getTableStatusBadge, isManagerRole } from '../utils/statusFormatters';

const TABLE_STATUSES = ['AVAILABLE', 'RESERVED', 'OCCUPIED', 'CLEANING'];

const EMPTY_TABLE = {
  tableNumber: '',
  capacity: 4,
  zone: 'Main Hall',
  posX: 1,
  posY: 1,
  shape: 'SQUARE',
  active: true,
};

export default function TablesPage() {
  const { user } = useAuth();
  const isManager = isManagerRole(user?.role);

  const [tables, setTables] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [feedback, setFeedback] = useState(null);
  const [busyId, setBusyId] = useState(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_TABLE);
  const [saving, setSaving] = useState(false);

  const loadTables = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = isManager ? await fetchAllTablesManager() : await fetchActiveTables();
      setTables(res.data || []);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [isManager]);

  useEffect(() => {
    loadTables();
  }, [loadTables]);

  const handleStatusChange = async (tableId, status) => {
    setBusyId(tableId);
    setError(null);
    setFeedback(null);
    try {
      const res = await updateTableStatus(tableId, status);
      setFeedback(`Table ${res.data.tableNumber} marked as ${status}.`);
      await loadTables();
    } catch (err) {
      setError(err);
    } finally {
      setBusyId(null);
    }
  };

  const openAddModal = () => {
    setEditing(null);
    setForm(EMPTY_TABLE);
    setModalOpen(true);
  };

  const openEditModal = (t) => {
    setEditing(t);
    setForm({
      tableNumber: t.tableNumber,
      capacity: t.capacity,
      zone: t.zone,
      posX: t.posX,
      posY: t.posY,
      shape: t.shape,
      active: t.active,
    });
    setModalOpen(true);
  };

  const handleSaveTable = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError(null);
    setFeedback(null);
    const payload = {
      ...form,
      capacity: Number(form.capacity),
      posX: Number(form.posX),
      posY: Number(form.posY),
    };
    try {
      if (editing) {
        await updateTable(editing.id, payload);
        setFeedback(`Updated table ${payload.tableNumber}.`);
      } else {
        await createTable(payload);
        setFeedback(`Added table ${payload.tableNumber}.`);
      }
      setModalOpen(false);
      await loadTables();
    } catch (err) {
      setError(err);
    } finally {
      setSaving(false);
    }
  };

  const handleRetire = async (t) => {
    setBusyId(t.id);
    setError(null);
    try {
      await deleteOrRetireTable(t.id);
      setFeedback(`Table ${t.tableNumber} retired.`);
      await loadTables();
    } catch (err) {
      setError(err);
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-title-group">
          <span className="page-icon-badge"><LayoutGrid size={20} /></span>
          <div>
            <h1 className="page-title">Table Management</h1>
            <p className="page-description">
              View seating capacities, update real-time table statuses{isManager ? ', and add or edit tables' : ''}.
            </p>
          </div>
        </div>

        {isManager && (
          <Button variant="primary" onClick={openAddModal}>
            <Plus size={15} />
            <span>Add Table</span>
          </Button>
        )}
      </div>

      {feedback && <Alert variant="success" title="Updated" message={feedback} />}
      {error && <Alert variant="error" title="Error" message={error.message} onRetry={loadTables} />}

      <Card title="Restaurant Tables" icon={LayoutGrid}>
        {loading ? (
          <Loader block label="Loading tables..." />
        ) : tables.length === 0 ? (
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>No tables configured.</p>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Table</th>
                  <th>Capacity</th>
                  <th>Zone</th>
                  <th>Layout (X, Y)</th>
                  <th>Status</th>
                  <th>Update Status</th>
                  {isManager && <th>Manage</th>}
                </tr>
              </thead>
              <tbody>
                {tables.map((t) => {
                  const badge = getTableStatusBadge(t.status);
                  return (
                    <tr key={t.id} style={{ opacity: t.active ? 1 : 0.6 }}>
                      <td className="mono" style={{ fontWeight: 700 }}>
                        {t.tableNumber}
                        {!t.active && (
                          <span style={{ marginLeft: '6px', fontSize: '0.72rem', color: 'var(--text-muted)' }}>
                            (Retired)
                          </span>
                        )}
                      </td>
                      <td>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
                          <Users size={14} />
                          {t.capacity} seats
                        </span>
                      </td>
                      <td>{t.zone}</td>
                      <td className="mono">({t.posX}, {t.posY}) · {t.shape}</td>
                      <td><StatusBadge status={badge.variant} label={badge.label} /></td>
                      <td>
                        <select
                          className="form-select"
                          style={{ width: 'auto' }}
                          value={t.status}
                          disabled={!t.active || busyId === t.id}
                          onChange={(e) => handleStatusChange(t.id, e.target.value)}
                          aria-label={`Status for table ${t.tableNumber}`}
                        >
                          {TABLE_STATUSES.map((st) => (
                            <option key={st} value={st}>{st}</option>
                          ))}
                        </select>
                      </td>
                      {isManager && (
                        <td>
                          <div className="form-actions">
                            <Button variant="secondary" size="sm" onClick={() => openEditModal(t)}>
                              <Edit3 size={13} />
                              <span>Edit</span>
                            </Button>
                            {t.active && (
                              <Button
                                variant="danger"
                                size="sm"
                                loading={busyId === t.id}
                                onClick={() => handleRetire(t)}
                              >
                                <Trash2 size={13} />
                                <span>Retire</span>
                              </Button>
                            )}
                          </div>
                        </td>
                      )}
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <Modal
        isOpen={modalOpen}
        title={editing ? `Edit Table ${editing.tableNumber}` : 'Add New Table'}
        onClose={() => setModalOpen(false)}
      >
        <form className="form-stack" onSubmit={handleSaveTable}>
          <div className="grid-2">
            <div>
              <label htmlFor="tm-num" className="form-label">Table Number</label>
              <input
                id="tm-num"
                type="text"
                required
                className="form-input"
                value={form.tableNumber}
                onChange={(e) => setForm((p) => ({ ...p, tableNumber: e.target.value }))}
                placeholder="T10"
              />
            </div>

            <div>
              <label htmlFor="tm-cap" className="form-label">Seating Capacity</label>
              <input
                id="tm-cap"
                type="number"
                min={1}
                max={30}
                required
                className="form-input"
                value={form.capacity}
                onChange={(e) => setForm((p) => ({ ...p, capacity: e.target.value }))}
              />
            </div>
          </div>

          <div className="grid-2">
            <div>
              <label htmlFor="tm-zone" className="form-label">Zone</label>
              <input
                id="tm-zone"
                type="text"
                required
                className="form-input"
                value={form.zone}
                onChange={(e) => setForm((p) => ({ ...p, zone: e.target.value }))}
              />
            </div>

            <div>
              <label htmlFor="tm-shape" className="form-label">Shape</label>
              <select
                id="tm-shape"
                className="form-select"
                value={form.shape}
                onChange={(e) => setForm((p) => ({ ...p, shape: e.target.value }))}
              >
                <option value="ROUND">ROUND</option>
                <option value="SQUARE">SQUARE</option>
                <option value="RECTANGLE">RECTANGLE</option>
              </select>
            </div>
          </div>

          <div className="grid-2">
            <div>
              <label htmlFor="tm-x" className="form-label">Floor Column (X: 1–12)</label>
              <input
                id="tm-x"
                type="number"
                min={1}
                max={12}
                required
                className="form-input"
                value={form.posX}
                onChange={(e) => setForm((p) => ({ ...p, posX: e.target.value }))}
              />
            </div>

            <div>
              <label htmlFor="tm-y" className="form-label">Floor Row (Y: 1–12)</label>
              <input
                id="tm-y"
                type="number"
                min={1}
                max={12}
                required
                className="form-input"
                value={form.posY}
                onChange={(e) => setForm((p) => ({ ...p, posY: e.target.value }))}
              />
            </div>
          </div>

          <div className="form-actions">
            <Button type="submit" variant="primary" loading={saving}>Save Table</Button>
            <Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
