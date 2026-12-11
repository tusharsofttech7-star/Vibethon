import { Loader2 } from 'lucide-react';

export default function Loader({ label = 'Loading...', block = false }) {
  return (
    <div className={`ui-loader ${block ? 'ui-loader-block' : ''}`.trim()} role="status" aria-live="polite">
      <Loader2 size={18} className="spin" />
      <span>{label}</span>
    </div>
  );
}
