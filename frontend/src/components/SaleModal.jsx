import { useState } from 'react';
import { FiX, FiPlus, FiTrash2, FiAlertCircle } from 'react-icons/fi';
import Button from './Button';
import './Modal.css';

function SaleModal({ products, onSave, onClose }) {
  const [items, setItems] = useState([{ productId: '', quantity: 1 }]);
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  const addItem = () => {
    setItems([...items, { productId: '', quantity: 1 }]);
  };

  const removeItem = (index) => {
    if (items.length === 1) return;
    const newItems = items.filter((_, i) => i !== index);
    setItems(newItems);
    // Clear errors for removed item
    const newErrors = { ...errors };
    delete newErrors[`item-${index}`];
    setErrors(newErrors);
  };

  const updateItem = (index, field, value) => {
    const newItems = [...items];
    newItems[index][field] = field === 'quantity' ? parseInt(value) || 1 : value;
    setItems(newItems);
    
    // Validate on change
    validateItem(index, newItems[index]);
  };

  const validateItem = (index, item) => {
    const newErrors = { ...errors };
    
    if (!item.productId) {
      newErrors[`item-${index}`] = 'Please select a product';
    } else {
      const product = products.find(p => p.id === parseInt(item.productId));
      if (product && item.quantity > product.stockQuantity) {
        newErrors[`item-${index}`] = `Only ${product.stockQuantity} units available`;
      } else {
        delete newErrors[`item-${index}`];
      }
    }
    
    setErrors(newErrors);
    return !newErrors[`item-${index}`];
  };

  const calculateTotal = () => {
    return items.reduce((total, item) => {
      const product = products.find(p => p.id === parseInt(item.productId));
      if (product) {
        return total + (parseFloat(product.price) * item.quantity);
      }
      return total;
    }, 0);
  };

  const getAvailableStock = (productId) => {
    const product = products.find(p => p.id === parseInt(productId));
    return product ? product.stockQuantity : 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Validate all items
    let hasErrors = false;
    items.forEach((item, index) => {
      if (!validateItem(index, item)) {
        hasErrors = true;
      }
    });

    const validItems = items.filter(item => item.productId && item.quantity > 0);
    if (validItems.length === 0) {
      setErrors({ form: 'Please add at least one item' });
      return;
    }

    if (hasErrors) {
      return;
    }

    setIsSubmitting(true);
    try {
      await onSave({ 
        items: validItems.map(item => ({
          productId: parseInt(item.productId),
          quantity: item.quantity
        }))
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Record sale</h2>
          <button className="close-btn" onClick={onClose} type="button">
            <FiX />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="sale-items-section">
            <h3>Sale items</h3>
            {items.map((item, index) => {
              const availableStock = getAvailableStock(item.productId);
              const hasError = errors[`item-${index}`];
              
              return (
                <div key={index}>
                  <div className="sale-item-row">
                    <div className="form-group flex-grow">
                      <select
                        value={item.productId}
                        onChange={(e) => updateItem(index, 'productId', e.target.value)}
                        required
                        className={hasError ? 'error' : ''}
                      >
                        <option value="">Select product</option>
                        {products.map(product => (
                          <option key={product.id} value={product.id}>
                            {product.name} - ₹{product.price} ({product.stockQuantity} in stock)
                          </option>
                        ))}
                      </select>
                    </div>

                    <div className="form-group quantity-input">
                      <input
                        type="number"
                        value={item.quantity}
                        onChange={(e) => updateItem(index, 'quantity', e.target.value)}
                        required
                        min="1"
                        max={availableStock || 999}
                        placeholder="Qty"
                        className={hasError ? 'error' : ''}
                      />
                    </div>

                    {items.length > 1 && (
                      <Button
                        type="button"
                        variant="danger"
                        size="small"
                        icon={FiTrash2}
                        iconOnly
                        onClick={() => removeItem(index)}
                        title="Remove item"
                      />
                    )}
                  </div>
                  
                  {hasError && (
                    <div className="error-message">
                      <FiAlertCircle />
                      <span>{hasError}</span>
                    </div>
                  )}
                </div>
              );
            })}

            <Button type="button" variant="secondary" icon={FiPlus} onClick={addItem}>
              Add another item
            </Button>
          </div>

          {errors.form && (
            <div className="form-error">
              <FiAlertCircle />
              <span>{errors.form}</span>
            </div>
          )}

          <div className="sale-summary">
            <div className="summary-row">
              <span>Total items:</span>
              <strong>{items.reduce((sum, item) => sum + item.quantity, 0)}</strong>
            </div>
            <div className="summary-row total">
              <span>Total amount:</span>
              <strong>₹{calculateTotal().toFixed(2)}</strong>
            </div>
          </div>

          <div className="modal-actions">
            <Button type="button" variant="secondary" onClick={onClose} disabled={isSubmitting}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" disabled={isSubmitting}>
              {isSubmitting ? 'Recording...' : 'Record sale'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default SaleModal;
