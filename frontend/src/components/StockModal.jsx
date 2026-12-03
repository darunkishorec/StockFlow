import { useState } from 'react';
import { FiX, FiPlus, FiMinus } from 'react-icons/fi';
import Button from './Button';
import './Modal.css';

function StockModal({ product, onSave, onClose }) {
  const [type, setType] = useState('add');
  const [quantity, setQuantity] = useState(1);

  const handleSubmit = (e) => {
    e.preventDefault();
    onSave(type, quantity);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content small" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Adjust stock</h2>
          <button className="close-btn" onClick={onClose}>
            <FiX />
          </button>
        </div>

        <div className="stock-info-section">
          <h3>{product.name}</h3>
          <p className="sku">SKU: {product.sku}</p>
          <p className="current-stock">Current stock: <strong>{product.stockQuantity} units</strong></p>
        </div>

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="form-group">
            <label>Adjustment type</label>
            <div className="radio-group">
              <label className="radio-label">
                <input
                  type="radio"
                  name="type"
                  value="add"
                  checked={type === 'add'}
                  onChange={(e) => setType(e.target.value)}
                />
                <FiPlus /> Add stock (restock)
              </label>
              <label className="radio-label">
                <input
                  type="radio"
                  name="type"
                  value="reduce"
                  checked={type === 'reduce'}
                  onChange={(e) => setType(e.target.value)}
                />
                <FiMinus /> Reduce stock
              </label>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="quantity">Quantity</label>
            <input
              type="number"
              id="quantity"
              value={quantity}
              onChange={(e) => setQuantity(parseInt(e.target.value) || 0)}
              required
              min="1"
              max={type === 'reduce' ? product.stockQuantity : undefined}
            />
          </div>

          <div className="result-preview">
            New stock: <strong>
              {type === 'add' 
                ? product.stockQuantity + quantity 
                : Math.max(0, product.stockQuantity - quantity)
              } units
            </strong>
          </div>

          <div className="modal-actions">
            <Button type="button" variant="secondary" onClick={onClose}>
              Cancel
            </Button>
            <Button type="submit" variant="primary">
              Confirm
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default StockModal;
