import './StatCard.css';

const ICON_COLOURS = ['stat-icon-indigo', 'stat-icon-violet', 'stat-icon-amber', 'stat-icon-green'];

function StatCard({ icon: Icon, label, value, variant = 'default', colourIndex = 0, className = '' }) {
  const iconColour = variant === 'warning' ? 'stat-icon-amber' : ICON_COLOURS[colourIndex % ICON_COLOURS.length];

  return (
    <div className={`stat-card ${variant === 'warning' ? 'stat-card-warning' : ''} ${className}`}>
      {Icon && (
        <div className={`stat-card-icon-wrap ${iconColour}`}>
          <Icon />
        </div>
      )}
      <div className="stat-card-body">
        <div className="stat-card-label">{label}</div>
        <div className="stat-card-value">{value}</div>
      </div>
    </div>
  );
}

export default StatCard;
