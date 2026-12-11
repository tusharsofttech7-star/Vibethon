import { useCallback, useEffect, useState } from 'react';
import { UserPlus, Users } from 'lucide-react';
import {
  createStaffAccount,
  fetchStaffAccounts,
  updateStaffAccountRole,
  updateStaffAccountStatus,
} from '../api/adminApi';
import {
  Alert,
  Button,
  Card,
  Loader,
  Modal,
  Pagination,
  StatusBadge,
} from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useDebounce } from '../hooks/useDebounce';
import { formatRoleLabel } from '../utils/statusFormatters';

const INITIAL_FORM = {
  fullName: '',
  email: '',
  phone: '',
  password: '',
  role: 'WAITER',
};

export default function StaffManagementPage() {
  const { user: currentManager } = useAuth();
  const [searchInput, setSearchInput] = useState('');
  const debouncedSearch = useDebounce(searchInput, 350);
  const [roleFilter, setRoleFilter] = useState('');
  const [page, setPage] = useState(0);

  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [feedback, setFeedback] = useState(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState(INITIAL_FORM);
  const [creating, setCreating] = useState(false);

  const loadStaff = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await fetchStaffAccounts({
        search: debouncedSearch || undefined,
        role: roleFilter || undefined,
        page,
        size: 10,
      });
      setData(res.data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [debouncedSearch, roleFilter, page]);

  useEffect(() => {
    loadStaff();
  }, [loadStaff]);

  const handleCreate = async (event) => {
    event.preventDefault();
    setCreating(true);
    setError(null);
    setFeedback(null);
    try {
      await createStaffAccount(form);
      setFeedback(`Created ${formatRoleLabel(form.role)} account for ${form.email}.`);
      setForm(INITIAL_FORM);
      setModalOpen(false);
      await loadStaff();
    } catch (err) {
      setError(err);
    } finally {
      setCreating(false);
    }
  };

  const handleToggleActive = async (targetUser) => {
    setError(null);
    setFeedback(null);
    try {
      await updateStaffAccountStatus(targetUser.id, !targetUser.active);
      setFeedback(`${targetUser.fullName} is now ${!targetUser.active ? 'active' : 'disabled'}.`);
      await loadStaff();
    } catch (err) {
      setError(err);
    }
  };

  const handleChangeRole = async (targetUser, nextRole) => {
    setError(null);
    setFeedback(null);
    try {
      await updateStaffAccountRole(targetUser.id, nextRole);
      setFeedback(`Updated ${targetUser.fullName}'s role to ${formatRoleLabel(nextRole)}.`);
      await loadStaff();
    } catch (err) {
      setError(err);
    }
  };

  const rows = data?.content || [];

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-title-group">
          <span className="page-icon-badge"><Users size={20} /></span>
          <div>
            <h1 className="page-title">Staff Management</h1>
            <p className="page-description">
              Manager-only directory to create waiter accounts and manage employee access.
            </p>
          </div>
        </div>

        <Button variant="primary" onClick={() => setModalOpen(true)}>
          <UserPlus size={15} />
          <span>Add Waiter / Staff</span>
        </Button>
      </div>

      {feedback && <Alert variant="success" title="Updated" message={feedback} />}
      {error && <Alert variant="error" title="Error" message={error.message} />}

      <Card title="Employees" icon={Users}>
        <div className="form-grid" style={{ marginBottom: '1rem' }}>
          <div>
            <label htmlFor="sm-search" className="form-label">Search Name or Email</label>
            <input
              id="sm-search"
              type="text"
              className="form-input"
              value={searchInput}
              onChange={(e) => {
                setSearchInput(e.target.value);
                setPage(0);
              }}
              placeholder="Search employees..."
            />
          </div>

          <div>
            <label htmlFor="sm-role" className="form-label">Role Filter</label>
            <select
              id="sm-role"
              className="form-select"
              value={roleFilter}
              onChange={(e) => {
                setRoleFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Employees</option>
              <option value="WAITER">Waiter</option>
              <option value="MANAGER">Manager</option>
            </select>
          </div>
        </div>

        {loading && !data ? (
          <Loader block label="Loading employees..." />
        ) : rows.length === 0 ? (
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>No employee accounts found.</p>
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((u) => {
                    const isSelf = u.id === currentManager?.id;
                    return (
                      <tr key={u.id}>
                        <td style={{ fontWeight: 600 }}>{u.fullName}</td>
                        <td>{u.email}</td>
                        <td>{u.phone || '—'}</td>
                        <td>
                          <select
                            className="form-select"
                            style={{ width: 'auto' }}
                            value={u.role === 'ADMIN' ? 'MANAGER' : u.role === 'STAFF' ? 'WAITER' : u.role}
                            disabled={isSelf}
                            onChange={(e) => handleChangeRole(u, e.target.value)}
                            aria-label={`Role for ${u.email}`}
                          >
                            <option value="WAITER">Waiter</option>
                            <option value="MANAGER">Manager</option>
                          </select>
                        </td>
                        <td>
                          <StatusBadge
                            status={u.active ? 'success' : 'error'}
                            label={u.active ? 'Active' : 'Disabled'}
                          />
                        </td>
                        <td>
                          <Button
                            variant={u.active ? 'danger' : 'secondary'}
                            size="sm"
                            disabled={isSelf}
                            onClick={() => handleToggleActive(u)}
                          >
                            {u.active ? 'Deactivate' : 'Activate'}
                          </Button>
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

      <Modal isOpen={modalOpen} title="Add Employee Account" onClose={() => setModalOpen(false)}>
        <form className="form-stack" onSubmit={handleCreate}>
          <div>
            <label htmlFor="sm-name" className="form-label">Full Name</label>
            <input
              id="sm-name"
              type="text"
              required
              minLength={2}
              className="form-input"
              value={form.fullName}
              onChange={(e) => setForm((p) => ({ ...p, fullName: e.target.value }))}
            />
          </div>

          <div>
            <label htmlFor="sm-email" className="form-label">Email</label>
            <input
              id="sm-email"
              type="email"
              required
              className="form-input"
              value={form.email}
              onChange={(e) => setForm((p) => ({ ...p, email: e.target.value }))}
            />
          </div>

          <div>
            <label htmlFor="sm-phone" className="form-label">Phone</label>
            <input
              id="sm-phone"
              type="tel"
              className="form-input"
              value={form.phone}
              onChange={(e) => setForm((p) => ({ ...p, phone: e.target.value }))}
            />
          </div>

          <div>
            <label htmlFor="sm-pass" className="form-label">Temporary Password</label>
            <input
              id="sm-pass"
              type="password"
              required
              minLength={6}
              className="form-input"
              value={form.password}
              onChange={(e) => setForm((p) => ({ ...p, password: e.target.value }))}
            />
          </div>

          <div>
            <label htmlFor="sm-new-role" className="form-label">Role</label>
            <select
              id="sm-new-role"
              className="form-select"
              value={form.role}
              onChange={(e) => setForm((p) => ({ ...p, role: e.target.value }))}
            >
              <option value="WAITER">Waiter</option>
              <option value="MANAGER">Manager</option>
            </select>
          </div>

          <div className="form-actions">
            <Button type="submit" variant="primary" loading={creating}>Create Account</Button>
            <Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
