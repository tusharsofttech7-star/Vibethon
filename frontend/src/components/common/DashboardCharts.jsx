import { useState } from 'react';

export function FloorOccupancyChart({
  totalTables = 0,
  availableTables = 0,
  occupiedTables = 0,
  reservedTables = 0,
  cleaningTables = 0,
}) {
  const safeTotal = Math.max(1, totalTables);
  const segments = [
    { key: 'Available', count: availableTables, color: '#10b981' },
    { key: 'Occupied', count: occupiedTables, color: '#4f46e5' },
    { key: 'Reserved', count: reservedTables, color: '#f97316' },
    { key: 'Cleaning', count: cleaningTables, color: '#a855f7' },
  ];

  const radius = 50;
  const circumference = 2 * Math.PI * radius;
  let runningOffset = 0;

  const busyCount = occupiedTables + reservedTables;
  const occupancyPct = totalTables > 0 ? Math.round((busyCount / totalTables) * 100) : 0;

  return (
    <div className="chart-donut-wrap">
      <div style={{ position: 'relative', width: 144, height: 144, flexShrink: 0 }}>
        <svg width="144" height="144" viewBox="0 0 144 144" aria-label="Floor occupancy chart">
          <circle
            cx="72"
            cy="72"
            r={radius}
            fill="none"
            stroke="#e6e5f0"
            strokeWidth="15"
          />
          {segments.map((seg) => {
            if (seg.count <= 0) return null;
            const segLength = (seg.count / safeTotal) * circumference;
            const dashArray = `${segLength} ${circumference - segLength}`;
            const dashOffset = -runningOffset;
            runningOffset += segLength;
            return (
              <circle
                key={seg.key}
                cx="72"
                cy="72"
                r={radius}
                fill="none"
                stroke={seg.color}
                strokeWidth="15"
                strokeDasharray={dashArray}
                strokeDashoffset={dashOffset}
                transform="rotate(-90 72 72)"
              />
            );
          })}
          <text
            x="72"
            y="68"
            textAnchor="middle"
            fontSize="22"
            fontWeight="800"
            fill="#14132a"
          >
            {occupancyPct}%
          </text>
          <text
            x="72"
            y="86"
            textAnchor="middle"
            fontSize="11"
            fontWeight="600"
            fill="#6b6e8a"
          >
            IN USE
          </text>
        </svg>
      </div>

      <div className="chart-legend-list">
        {segments.map((seg) => {
          const pct = totalTables > 0 ? Math.round((seg.count / totalTables) * 100) : 0;
          return (
            <div key={seg.key} className="chart-legend-item">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span
                  style={{
                    width: 10,
                    height: 10,
                    borderRadius: '50%',
                    background: seg.color,
                    display: 'inline-block',
                  }}
                />
                <span style={{ fontWeight: 600, fontSize: '0.86rem' }}>{seg.key}</span>
              </div>
              <span className="mono" style={{ fontSize: '0.84rem', color: 'var(--text-secondary)' }}>
                <strong>{seg.count}</strong> ({pct}%)
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export function BookingsActivityChart({ dailyBookings = [], hourlyLoad = [] }) {
  const [mode, setMode] = useState('daily');

  const dailyMax = Math.max(1, ...dailyBookings.map((d) => d.total || 0));
  const hourlyMax = Math.max(1, ...hourlyLoad.map((h) => h.bookings || 0));

  return (
    <div>
      <div className="chart-mode-bar">
        <div className="chart-tabs">
          <button
            type="button"
            className={`chart-tab-btn ${mode === 'daily' ? 'active' : ''}`}
            onClick={() => setMode('daily')}
          >
            7-Day Trend
          </button>
          <button
            type="button"
            className={`chart-tab-btn ${mode === 'hourly' ? 'active' : ''}`}
            onClick={() => setMode('hourly')}
          >
            Peak Hours
          </button>
        </div>

        {mode === 'daily' && (
          <div style={{ display: 'flex', gap: '0.75rem', fontSize: '0.74rem', color: 'var(--text-muted)' }}>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
              <span style={{ width: 8, height: 8, borderRadius: 2, background: '#4f46e5' }} />
              Active/Done
            </span>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
              <span style={{ width: 8, height: 8, borderRadius: 2, background: '#f97316' }} />
              Cancelled/No-Show
            </span>
          </div>
        )}
      </div>

      {mode === 'daily' ? (
        dailyBookings.length === 0 ? (
          <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.86rem' }}>
            No reservation trend data yet.
          </p>
        ) : (
          <div className="bar-chart" role="img" aria-label="7-Day Reservation Volume">
            {dailyBookings.map((item) => {
              const total = item.total || 0;
              const okCount = (item.completed || 0) + (item.active || 0);
              const cancelCount = item.cancelledOrNoShow || 0;
              const totalPct = Math.round((total / dailyMax) * 100);
              const okRatio = total > 0 ? Math.round((okCount / total) * 100) : 100;
              const cancelRatio = total > 0 ? 100 - okRatio : 0;

              return (
                <div
                  key={item.date}
                  className="bar-col"
                  title={`${item.date}: ${total} total (${okCount} active/completed, ${cancelCount} cancelled/no-show)`}
                >
                  <span className="bar-val">{total}</span>
                  <div className="bar-track">
                    <div
                      className="bar-fill-stack"
                      style={{ height: `${Math.max(totalPct, total > 0 ? 12 : 0)}%` }}
                    >
                      {cancelRatio > 0 && (
                        <div style={{ height: `${cancelRatio}%`, background: '#f97316', width: '100%' }} />
                      )}
                      {okRatio > 0 && (
                        <div style={{ height: `${okRatio}%`, background: 'linear-gradient(180deg, #6366f1, #4338ca)', width: '100%' }} />
                      )}
                    </div>
                  </div>
                  <span className="bar-label">{item.date.slice(5)}</span>
                </div>
              );
            })}
          </div>
        )
      ) : hourlyLoad.length === 0 ? (
        <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.86rem' }}>
          No hourly distribution data yet.
        </p>
      ) : (
        <div className="bar-chart" role="img" aria-label="Peak Dining Hours">
          {hourlyLoad.map((slot) => {
            const pct = Math.round(((slot.bookings || 0) / hourlyMax) * 100);
            return (
              <div
                key={slot.hour}
                className="bar-col"
                title={`${slot.hour}: ${slot.bookings} bookings`}
              >
                <span className="bar-val">{slot.bookings}</span>
                <div className="bar-track">
                  <div
                    className="bar-fill-hourly"
                    style={{ height: `${Math.max(pct, slot.bookings > 0 ? 12 : 0)}%` }}
                  />
                </div>
                <span className="bar-label">{slot.hour.slice(0, 2)}h</span>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
