export default function Card({ title, subtitle, icon: Icon, action, children, className = '' }) {
  return (
    <section className={`ui-card ${className}`.trim()}>
      {(title || subtitle || action) && (
        <header className="ui-card-header">
          <div>
            {title && (
              <h2 className="ui-card-title">
                {Icon && <Icon size={18} />}
                <span>{title}</span>
              </h2>
            )}
            {subtitle && <p className="ui-card-subtitle">{subtitle}</p>}
          </div>
          {action && <div>{action}</div>}
        </header>
      )}
      <div className="ui-card-body">{children}</div>
    </section>
  );
}
