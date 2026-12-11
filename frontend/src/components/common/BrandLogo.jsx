export function RestroDeskEmblem({ size = 36 }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
      style={{ flexShrink: 0 }}
    >
      <defs>
        <linearGradient id="restroDeskBg" x1="6" y1="6" x2="58" y2="58" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#4338ca" />
          <stop offset="100%" stopColor="#1e1b4b" />
        </linearGradient>
        <linearGradient id="restroDeskCoral" x1="16" y1="14" x2="48" y2="44" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#fb923c" />
          <stop offset="100%" stopColor="#ea580c" />
        </linearGradient>
      </defs>
      <rect x="4" y="4" width="56" height="56" rx="16" fill="url(#restroDeskBg)" />
      <rect x="4.75" y="4.75" width="54.5" height="54.5" rx="15.25" stroke="#ffffff" strokeOpacity="0.22" strokeWidth="1.5" />
      <circle cx="32" cy="17" r="3.2" fill="url(#restroDeskCoral)" />
      <path d="M16 36C16 27.1634 23.1634 20 32 20C40.8366 20 48 27.1634 48 36H16Z" fill="#ffffff" fillOpacity="0.96" />
      <rect x="13" y="38.5" width="38" height="4.2" rx="2.1" fill="url(#restroDeskCoral)" />
      <path d="M21 46.5H43" stroke="#ffffff" strokeOpacity="0.88" strokeWidth="3" strokeLinecap="round" />
      <path d="M26 46.5V51.5M38 46.5V51.5" stroke="#ffffff" strokeOpacity="0.88" strokeWidth="2.6" strokeLinecap="round" />
    </svg>
  );
}

export default function BrandLogo({
  size = 38,
  showText = true,
  subtitle = 'Restaurant Operations',
  tone = 'dark',
}) {
  const titleColor = tone === 'light' ? '#ffffff' : 'var(--text-primary)';
  const accentColor = tone === 'light' ? '#fb923c' : '#ea580c';
  const subtitleColor = tone === 'light' ? 'rgba(224, 231, 255, 0.8)' : 'var(--text-muted)';

  return (
    <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.68rem' }}>
      <RestroDeskEmblem size={size} />
      {showText && (
        <div style={{ lineHeight: 1.15 }}>
          <div
            style={{
              fontWeight: 800,
              fontSize: size >= 44 ? '1.38rem' : '1.08rem',
              letterSpacing: '-0.02em',
              color: titleColor,
            }}
          >
            Restro<span style={{ color: accentColor }}>Desk</span>
          </div>
          {subtitle && (
            <div style={{ fontSize: '0.72rem', fontWeight: 500, color: subtitleColor, marginTop: '2px' }}>
              {subtitle}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
