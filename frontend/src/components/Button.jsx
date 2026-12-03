import './Button.css';

function Button({ 
  children, 
  variant = 'primary', 
  size = 'medium',
  icon: Icon,
  iconOnly = false,
  onClick,
  type = 'button',
  disabled = false,
  className = ''
}) {
  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`btn btn-${variant} btn-${size} ${iconOnly ? 'btn-icon-only' : ''} ${className}`}
    >
      {Icon && <Icon />}
      {!iconOnly && children}
    </button>
  );
}

export default Button;
