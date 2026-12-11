import { Sparkles, Users } from 'lucide-react';
import { getTableStatusBadge } from '../../utils/statusFormatters';
import { StatusBadge } from '../ui';

export default function FloorPlanGrid({
  tables = [],
  recommendedTableId = null,
  selectedTableId = null,
  onSelectTable,
}) {
  if (!tables.length) {
    return (
      <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.88rem' }}>
        No dining tables configured yet.
      </p>
    );
  }

  const maxCol = Math.max(3, ...tables.map((t) => Number(t.posX) || 1));

  return (
    <div>
      <div className="floor-plan-legend">
        <StatusBadge status="success" label="Available" />
        <StatusBadge status="warning" label="Reserved" />
        <StatusBadge status="info" label="Occupied" />
        <StatusBadge status="purple" label="Cleaning" />
      </div>

      <div
        className="floor-plan-grid"
        style={{
          gridTemplateColumns: `repeat(${maxCol}, minmax(135px, 1fr))`,
        }}
      >
        {tables.map((table) => {
          const badge = getTableStatusBadge(table.status);
          const isRecommended = recommendedTableId === table.id;
          const isSelected = selectedTableId === table.id;

          const tileClasses = [
            'floor-table-tile',
            `floor-table-shape-${table.shape || 'SQUARE'}`,
            `floor-table-status-${table.status || 'AVAILABLE'}`,
            isRecommended ? 'floor-table-recommended' : '',
            isSelected ? 'floor-table-selected' : '',
          ]
            .filter(Boolean)
            .join(' ');

          return (
            <button
              key={table.id}
              type="button"
              className={tileClasses}
              onClick={() => onSelectTable?.(table)}
              style={{
                gridColumn: table.posX || undefined,
                gridRow: table.posY || undefined,
              }}
            >
              <div className="floor-table-top">
                <span className="floor-table-number">
                  {table.tableNumber}
                  {isRecommended && (
                    <Sparkles
                      size={14}
                      style={{ marginLeft: '5px', color: '#15803d', verticalAlign: 'middle' }}
                    />
                  )}
                </span>
                <StatusBadge status={badge.variant} label={badge.label} />
              </div>

              <div className="floor-table-meta">
                <span>{table.zone}</span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '3px', fontWeight: 600 }}>
                  <Users size={13} />
                  {table.capacity}
                </span>
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
}
