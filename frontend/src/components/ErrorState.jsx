import { FiAlertCircle } from 'react-icons/fi';
import Button from './Button';
import './ErrorState.css';

function ErrorState({ title = "Something went wrong", message, onRetry }) {
  return (
    <div className="error-state">
      <div className="error-icon">
        <FiAlertCircle />
      </div>
      <h3 className="error-title">{title}</h3>
      {message && <p className="error-message">{message}</p>}
      {onRetry && (
        <Button variant="secondary" onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  );
}

export default ErrorState;
