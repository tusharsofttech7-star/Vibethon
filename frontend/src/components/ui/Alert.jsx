import { AlertCircle, CheckCircle2, Info, AlertTriangle, RefreshCw } from 'lucide-react';
import Button from './Button';

const ICON_MAP = {
  error: AlertCircle,
  success: CheckCircle2,
  warning: AlertTriangle,
  info: Info,
};

export default function Alert({ variant = 'info', title, message, onRetry }) {
  const Icon = ICON_MAP[variant] || Info;

  return (
    <div className={`ui-alert ui-alert-${variant}`} role="alert">
      <div className="ui-alert-content">
        <Icon size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
        <div>
          {title && <span className="ui-alert-title">{title}</span>}
          {message && <p className="ui-alert-message">{message}</p>}
        </div>
      </div>
      {onRetry && (
        <Button variant="secondary" size="sm" onClick={onRetry}>
          <RefreshCw size={14} />
          Retry
        </Button>
      )}
    </div>
  );
}
