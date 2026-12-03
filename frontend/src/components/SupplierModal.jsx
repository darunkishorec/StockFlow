import { useState, useEffect } from 'react';
import { FiX, FiAlertCircle } from 'react-icons/fi';
import Button from './Button';
import './Modal.css';

const EMPTY_FORM = {
  name: '',
  contactPhone: '',
  email: '',
  address: '',
};

function SupplierModal({ supplier, onSave, onClose }) {
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (supplier) {
      setFormData({
        name: supplier.name || '',
        contactPhone: supplier.contactPhone || '',
        email: supplier.email || '',
        address: supplier.address || '',
      });
    } else {
      setFormData(EMPTY_FORM);
    }
    setErrors({});
  }, [supplier]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    if (errors[name]) {
      setErrors(prev => { const n = { ...prev }; delete n[name]; return n; });
    }
  };

  const validate = () => {
    const errs = {};
    if (!formData.name.trim()) {
      errs.name = 'Supplier name is required';
    }
    if (formData.email.trim()) {
      const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRe.test(formData.email.trim())) {
        errs.email = 'Enter a valid email address';
      }
    }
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
        contactPhone: formData.contactPhone.trim() || null,
        email: formData.email.trim() || null,
        address: formData.address.trim() || null,
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content small" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{supplier ? 'Edit supplier' : 'Add supplier'}</h2>
          <button className="close-btn" onClick={onClose} type="button" aria-label="Close">
            <FiX />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="modal-form" noValidate>

          <div className="form-group">
            <label htmlFor="sup-name">Supplier name *</label>
            <input
              type="text"
              id="sup-name"
              name="name"
              value={formData.name}
              onChange={handleChange}
              placeholder="e.g., Fresh Foods Ltd"
              className={errors.name ? 'error' : ''}
              autoFocus
            />
            {errors.name && (
              <div className="field-error"><FiAlertCircle size={12} /><span>{errors.name}</span></div>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="sup-email">Email</label>
            <input
              type="email"
              id="sup-email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="orders@supplier.com"
              className={errors.email ? 'error' : ''}
            />
            {errors.email && (
              <div className="field-error"><FiAlertCircle size={12} /><span>{errors.email}</span></div>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="sup-phone">Phone</label>
            <input
              type="tel"
              id="sup-phone"
              name="contactPhone"
              value={formData.contactPhone}
              onChange={handleChange}
              placeholder="555-0100"
            />
          </div>

          <div className="form-group">
            <label htmlFor="sup-address">Address</label>
            <textarea
              id="sup-address"
              name="address"
              value={formData.address}
              onChange={handleChange}
              rows={3}
              placeholder="123 Market St, City, State"
            />
          </div>

          <div className="modal-actions">
            <Button type="button" variant="secondary" onClick={onClose} disabled={isSubmitting}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" disabled={isSubmitting}>
              {isSubmitting ? 'Saving…' : supplier ? 'Update supplier' : 'Add supplier'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default SupplierModal;
