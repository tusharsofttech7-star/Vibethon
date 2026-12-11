import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ArrowLeft, LogIn, ShieldCheck, UserCheck } from 'lucide-react';
import BrandLogo from '../components/common/BrandLogo';
import { Alert, Button } from '../components/ui';
import { useAuth } from '../context/AuthContext';

const DEMO_ACCOUNTS = [
  { label: 'Manager Demo', email: 'manager@restrodesk.com', password: 'Manager@123', icon: ShieldCheck },
  { label: 'Waiter Demo', email: 'waiter@restrodesk.com', password: 'Waiter@123', icon: UserCheck },
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const submitCredentials = async (targetEmail, targetPassword) => {
    setLoading(true);
    setError(null);
    try {
      await login({ email: targetEmail, password: targetPassword });
      const fromPath = location.state?.from?.pathname;
      navigate(fromPath && fromPath !== '/login' ? fromPath : '/dashboard', { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    submitCredentials(email, password);
  };

  return (
    <div className="auth-shell">
      <div className="auth-card">
        <div style={{ marginBottom: '1.35rem', display: 'flex', justifyContent: 'center' }}>
          <BrandLogo size={46} subtitle="Restaurant Management Portal" />
        </div>

        <p style={{ margin: '0 0 1.1rem', textAlign: 'center', fontSize: '0.86rem', color: 'var(--text-secondary)' }}>
          Sign in with your Manager or Waiter employee credentials
        </p>

        {error && (
          <div style={{ marginBottom: '1rem' }}>
            <Alert variant="error" title="Sign In Failed" message={error.message} />
          </div>
        )}

        <form className="form-stack" onSubmit={handleSubmit}>
          <div>
            <label htmlFor="login-email" className="form-label">Employee Email</label>
            <input
              id="login-email"
              type="email"
              required
              className="form-input"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="waiter@restrodesk.com"
            />
          </div>

          <div>
            <label htmlFor="login-password" className="form-label">Password</label>
            <input
              id="login-password"
              type="password"
              required
              className="form-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
            />
          </div>

          <Button type="submit" variant="primary" loading={loading}>
            <LogIn size={16} />
            <span>Sign In</span>
          </Button>
        </form>

        <div style={{ marginTop: '1.25rem', paddingTop: '1rem', borderTop: '1px solid var(--border-color)' }}>
          <p style={{ margin: '0 0 0.55rem', fontSize: '0.78rem', fontWeight: 600, color: 'var(--text-muted)', textAlign: 'center' }}>
            Quick Employee Demo Access
          </p>
          <div className="demo-login-grid">
            {DEMO_ACCOUNTS.map(({ label, email: demoEmail, password: demoPassword, icon: Icon }) => (
              <Button
                key={demoEmail}
                variant="secondary"
                size="sm"
                disabled={loading}
                onClick={() => {
                  setEmail(demoEmail);
                  setPassword(demoPassword);
                  submitCredentials(demoEmail, demoPassword);
                }}
              >
                <Icon size={14} />
                <span>{label}</span>
              </Button>
            ))}
          </div>
        </div>

        <div style={{ marginTop: '1.1rem', textAlign: 'center', fontSize: '0.84rem' }}>
          <Link to="/home" style={{ color: 'var(--accent-indigo)', fontWeight: 600, display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
            <ArrowLeft size={14} />
            <span>Back to Home Page</span>
          </Link>
        </div>
      </div>
    </div>
  );
}
