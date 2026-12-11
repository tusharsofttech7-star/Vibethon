export default function StatusBadge({ status = 'neutral', label }) {
  return (
    <span className={`ui-badge ui-badge-${status}`}>
      <span className="ui-badge-dot" aria-hidden="true" />
      <span>{label}</span>
    </span>
  );
}
