import { useState, useEffect } from 'react';
import { FiX, FiAlertCircle } from 'react-icons/fi';
import Button from './Button';
import './Modal.css';

const EMPTY_FORM = {
  name: '',
  sku: '',
  category: '',
  price: '',
  stockQuantity: 0,
  lowStockThreshold: 10,
  supplierId: '',
};

function ProductModal({ product, suppliers, onSave, onClose }) {
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Populate form when editing an existing product
  useEffect(() => {
    if (product) {
      setFormData({
        name: product.name || '',
        sku: product.sku || '',
        category: product.category || '',
        price: product.price !== undefined ? String(product.price) : '',
        stockQuantity: product.stockQuantity ?? 0,
        lowStockThreshold: product.lowStockThreshold ?? 10,
        supplierId: product.supplierId ?? '',
      });
    } else {
      setFormData(EMPTY_FORM);
    }
    setErrors({});
  }, [product]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    // Clear individual field error on change
    if (errors[name]) {
      setErrors(prev => { const n = { ...prev }; delete n[name]; return n; });
    }
  };

  const validate = () => {
    const errs = {};
    if (!formData.name.trim()) errs.name = 'Product name is required';
    if (!formData.sku.trim()) errs.sku = 'SKU is required';
    const price = parseFloat(formData.price);
    if (!formData.price || isNaN(price) || price <= 0) errs.price = 'Price must be greater than 0';
    const stock = parseInt(formData.stockQuantity);
    if (isNaN(stock) || stock < 0) errs.stockQuantity = 'Stock cannot be negative';
    const threshold = parseInt(formData.lowStockThreshold);
    if (isNaN(threshold) || threshold < 0) errs.lowStockThreshold = 'Threshold cannot be negative';
    return errs;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length > 0) {
      setErrors(errs);
      return;
    }

    setIsSubmitting(true);
    try {
      await onSave({
        name: formData.name.trim(),
        sku: formData.sku.trim().toUpperCase(),
        category: formData.category.trim() || null,
        price: parseFloat(formData.price),
        stockQuantity: parseInt(formData.stockQuantity),
        lowStockThreshold: parseInt(formData.lowStockThreshold),
        supplierId: formData.supplierId ? parseInt(formData.supplierId) : null,
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  const Field = ({ id, label, error, children }) => (
    <div className="form-group">
      <label htmlFor={id}>{label}</label>
      {children}
      {error && (
        <div className="field-error">
          <FiAlertCircle size={12} />
          <span>{error}</span>
        </div>
      )}
    </div>
  );

  // Build category datalist from existing suppliers — also allow free text
  const knownCategories = ['Dairy', 'Bakery', 'Produce', 'Beverages', 'Snacks', 'Frozen', 'Meat', 'Pantry'];

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{product ? 'Edit product' : 'Add product'}</h2>
          <button className="close-btn" onClick={onClose} type="button" aria-label="Close">
            <FiX />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="modal-form" noValidate>

          <Field id="name" label="Product name *" error={errors.name}>
            <input
              type="text"
              id="name"
              name="name"
              value={formData.name}
              onChange={handleChange}
              placeholder="e.g., Whole Milk 1L"
              className={errors.name ? 'error' : ''}
              autoFocus
            />
          </Field>

          <Field id="sku" label="SKU *" error={errors.sku}>
            <input
              type="text"
              id="sku"
              name="sku"
              value={formData.sku}
              onChange={handleChange}
              placeholder="e.g., MILK-001"
              className={errors.sku ? 'error' : ''}
            />
          </Field>

          <div className="form-row">
            <Field id="category" label="Category" error={errors.category}>
              <input
                type="text"
                id="category"
                name="category"
                value={formData.category}
                onChange={handleChange}
                placeholder="e.g., Dairy"
                list="category-suggestions"
              />
              <datalist id="category-suggestions">
                {knownCategories.map(c => <option key={c} value={c} />)}
              </datalist>
            </Field>

            <Field id="supplierId" label="Supplier" error={errors.supplierId}>
              <select
                id="supplierId"
                name="supplierId"
                value={formData.supplierId}
                onChange={handleChange}
              >
                <option value="">No supplier</option>
                {suppliers.map(s => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
            </Field>
          </div>

          <div className="form-row">
            <Field id="price" label="Price (₹) *" error={errors.price}>
              <input
                type="number"
                id="price"
                name="price"
                value={formData.price}
                onChange={handleChange}
                step="0.01"
                min="0.01"
                placeholder="0.00"
                className={errors.price ? 'error' : ''}
              />
            </Field>

            <Field id="stockQuantity" label="Stock quantity" error={errors.stockQuantity}>
              <input
                type="number"
                id="stockQuantity"
                name="stockQuantity"
                value={formData.stockQuantity}
                onChange={handleChange}
                min="0"
                className={errors.stockQuantity ? 'error' : ''}
              />
            </Field>
          </div>

          <Field id="lowStockThreshold" label="Low stock alert threshold" error={errors.lowStockThreshold}>
            <input
              type="number"
              id="lowStockThreshold"
              name="lowStockThreshold"
              value={formData.lowStockThreshold}
              onChange={handleChange}
              min="0"
              className={errors.lowStockThreshold ? 'error' : ''}
            />
            <span className="field-hint">Alert triggers when stock falls to or below this number</span>
          </Field>

          <div className="modal-actions">
            <Button type="button" variant="secondary" onClick={onClose} disabled={isSubmitting}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" disabled={isSubmitting}>
              {isSubmitting ? 'Saving…' : product ? 'Update product' : 'Add product'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default ProductModal;
