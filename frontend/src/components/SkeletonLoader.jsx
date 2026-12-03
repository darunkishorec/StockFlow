import './SkeletonLoader.css';

function SkeletonLoader({ type = 'text', count = 1 }) {
  if (type === 'table') {
    return (
      <div className="skeleton-table">
        <div className="skeleton-table-header">
          {[...Array(5)].map((_, i) => <div key={i} className="skeleton skeleton-header" />)}
        </div>
        {[...Array(count)].map((_, i) => (
          <div key={i} className="skeleton-table-row">
            {[...Array(5)].map((_, j) => <div key={j} className="skeleton skeleton-cell" />)}
          </div>
        ))}
      </div>
    );
  }

  if (type === 'card') {
    return (
      <div className="skeleton-card">
        <div className="skeleton skeleton-title" />
        <div className="skeleton skeleton-text" />
        <div className="skeleton skeleton-text short" />
      </div>
    );
  }

  if (type === 'stat') {
    return (
      <div className="skeleton-stat">
        <div className="skeleton skeleton-icon" />
        <div style={{ flex: 1 }}>
          <div className="skeleton skeleton-label" />
          <div className="skeleton skeleton-value" />
        </div>
      </div>
    );
  }

  return (
    <>
      {[...Array(count)].map((_, i) => (
        <div key={i} className="skeleton skeleton-text" />
      ))}
    </>
  );
}

export default SkeletonLoader;
