import { useState, useEffect, useMemo } from 'react';
import {
  getSuppliers, getSupplier,
  createSupplier, updateSupplier, deleteSupplier,
} from '../services/api';
import {
  FiPlus, FiUsers, FiMail, FiPhone, FiMapPin,
  FiEdit2, FiTrash2, FiSearch, FiPackage, FiX,
} from 'react-icons/fi';
import SupplierModal  from '../components/SupplierModal';
import ConfirmDialog  from '../components/ConfirmDialog';
import Button         from '../components/Button';
import Badge          from '../components/Badge';
import EmptyState     from '../components/EmptyState';
import SkeletonLoader from '../components/SkeletonLoader';
import { useToast }   from '../components/Toast';
import './Suppliers.css';

function Suppliers() {
  const [suppliers, setSuppliers]           = useState([]);
  const [selected, setSelected]             = useState(null);
  const [detailLoading, setDetailLoading]   = useState(false);
  const [pageLoading, setPageLoading]       = useState(true);
  const [search, setSearch]                 = useState('');
  const [showModal, setShowModal]           = useState(false);
  const [showConfirm, setShowConfirm]       = useState(false);
  const [editingSupplier, setEditingSupplier] = useState(null);
  const [deletingSupplier, setDeletingSupplier] = useState(null);
  const toast = useToast();

  useEffect(() => { loadSuppliers(true); }, []);

  const loadSuppliers = async (selectFirst = false) => {
    try {
      const res = await getSuppliers();
      const list = res.data;
      setSuppliers(list);
      if (selectFirst && list.length > 0) await loadDetail(list[0].id);
    } catch {
      toast.error('Failed to load suppliers');
    } finally {
      setPageLoading(false);
    }
  };

  const loadDetail = async (id) => {
    setDetailLoading(true);
    try {
      const res = await getSupplier(id);
      setSelected(res.data);
    } catch {
      toast.error('Failed to load supplier details');
    } finally {
      setDetailLoading(false);
    }
  };

  const handleSave = async (data) => {
    try {
      if (editingSupplier) {
        await updateSupplier(editingSupplier.id, data);
        toast.success('Supplier updated');
        setShowModal(false);
        setEditingSupplier(null);
        await loadSuppliers(false);
        if (selected?.id === editingSupplier.id) await loadDetail(editingSupplier.id);
      } else {
        const created = await createSupplier(data);
        toast.success('Supplier added');
        await loadSuppliers(false);
        await loadDetail(created.data.id);
        setShowModal(false);
        setEditingSupplier(null);
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error saving supplier');
    }
  };

  const handleDeleteConfirm = async () => {
    try {
      await deleteSupplier(deletingSupplier.id);
      toast.success('Supplier deleted');
      const wasSelected = selected?.id === deletingSupplier.id;
      setShowConfirm(false);
      setDeletingSupplier(null);
      const res = await getSuppliers();
      const list = res.data;
      setSuppliers(list);
      if (wasSelected) {
        if (list.length > 0) await loadDetail(list[0].id);
        else setSelected(null);
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error deleting supplier');
      setShowConfirm(false);
      setDeletingSupplier(null);
    }
  };

  const getStockStatus = (p) => {
    if (p.stockQuantity === 0)                  return { label: 'Out',      variant: 'danger'  };
    if (p.stockQuantity <= p.lowStockThreshold) return { label: 'Low',      variant: 'warning' };
    return                                             { label: 'In stock', variant: 'success' };
  };

  const filteredSuppliers = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return suppliers;
    return suppliers.filter(s =>
      s.name.toLowerCase().includes(q) ||
      (s.email && s.email.toLowerCase().includes(q))
    );
  }, [suppliers, search]);

  if (pageLoading) {
    return (
      <div className="suppliers-page">
        <div className="page-header">
          <div>
            <h1 className="page-title">Suppliers</h1>
            <p className="page-subtitle">Manage your product suppliers</p>
          </div>
        </div>
        <SkeletonLoader type="card" count={3} />
      </div>
    );
  }

  return (
    <div className="suppliers-page">
      {/* ── Header ── */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Suppliers</h1>
          <p className="page-subtitle">
            {suppliers.length} supplier{suppliers.length !== 1 ? 's' : ''}
          </p>
        </div>
        <Button variant="primary" icon={FiPlus} onClick={() => { setEditingSupplier(null); setShowModal(true); }}>
          Add supplier
        </Button>
      </div>

      {suppliers.length === 0 ? (
        <EmptyState
          icon={FiUsers}
          title="No suppliers yet"
          description="Add your first supplier to start linking them to products"
          action={
            <Button variant="primary" icon={FiPlus} onClick={() => { setEditingSupplier(null); setShowModal(true); }}>
              Add supplier
            </Button>
          }
        />
      ) : (
        <div className="suppliers-layout">

          {/* ── Left: list ── */}
          <div className="suppliers-list-panel">
            <div className="supplier-search">
              <FiSearch />
              <input
                type="text"
                placeholder="Search suppliers…"
                value={search}
                onChange={e => setSearch(e.target.value)}
              />
              {search && (
                <button className="search-clear-btn" onClick={() => setSearch('')}>
                  <FiX size={14} />
                </button>
              )}
            </div>

            <div className="suppliers-list">
              {filteredSuppliers.length === 0 ? (
                <div className="list-empty">No results for "{search}"</div>
              ) : (
                filteredSuppliers.map(supplier => (
                  <div
                    key={supplier.id}
                    className={`supplier-item ${selected?.id === supplier.id ? 'active' : ''}`}
                    onClick={() => loadDetail(supplier.id)}
                  >
                    <div className="supplier-avatar">
                      {supplier.name.charAt(0).toUpperCase()}
                    </div>
                    <div className="supplier-info">
                      <div className="supplier-name">{supplier.name}</div>
                      {supplier.email && (
                        <div className="supplier-email">{supplier.email}</div>
                      )}
                    </div>
                    <div className="supplier-actions">
                      <Button
                        variant="ghost" size="small" icon={FiEdit2} iconOnly
                        onClick={e => { e.stopPropagation(); setEditingSupplier(supplier); setShowModal(true); }}
                        title="Edit"
                      />
                      <Button
                        variant="danger" size="small" icon={FiTrash2} iconOnly
                        onClick={e => { e.stopPropagation(); setDeletingSupplier(supplier); setShowConfirm(true); }}
                        title="Delete"
                      />
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>

          {/* ── Right: detail ── */}
          <div className="supplier-details">
            {detailLoading ? (
              <div className="detail-loading"><SkeletonLoader type="card" /></div>
            ) : selected ? (
              <>
                {/* Banner header */}
                <div className="details-header">
                  <div className="supplier-avatar-large">
                    {selected.name.charAt(0).toUpperCase()}
                  </div>
                  <div className="details-header-info">
                    <h2 className="details-title">{selected.name}</h2>
                    <div className="details-subtitle">
                      <span>ID #{selected.id}</span>
                      {selected.products?.length > 0 && (
                        <span className="product-count-badge">
                          {selected.products.length} product{selected.products.length !== 1 ? 's' : ''}
                        </span>
                      )}
                    </div>
                  </div>
                  <div className="details-header-actions">
                    <Button
                      variant="secondary" size="small" icon={FiEdit2}
                      onClick={e => { e.stopPropagation(); setEditingSupplier(selected); setShowModal(true); }}
                    >
                      Edit
                    </Button>
                    <Button
                      variant="danger" size="small" icon={FiTrash2}
                      onClick={e => { e.stopPropagation(); setDeletingSupplier(selected); setShowConfirm(true); }}
                    >
                      Delete
                    </Button>
                  </div>
                </div>

                {/* Body */}
                <div className="details-body">

                  {/* Contact */}
                  <div className="details-section">
                    <h3 className="section-heading">Contact information</h3>
                    <div className="contact-grid">
                      {[
                        { icon: FiMail,   label: 'Email',   value: selected.email,        href: `mailto:${selected.email}` },
                        { icon: FiPhone,  label: 'Phone',   value: selected.contactPhone, href: `tel:${selected.contactPhone}` },
                        { icon: FiMapPin, label: 'Address', value: selected.address,      href: null },
                      ].map(({ icon: Icon, label, value, href }) => (
                        <div key={label} className="contact-item">
                          <div className="contact-icon-wrap"><Icon /></div>
                          <div>
                            <div className="contact-label">{label}</div>
                            <div className="contact-value">
                              {value
                                ? href
                                  ? <a href={href} className="contact-link">{value}</a>
                                  : value
                                : <span style={{ color: 'var(--color-text-muted)' }}>Not provided</span>}
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Products */}
                  <div className="details-section">
                    <h3 className="section-heading">
                      Linked products
                      {selected.products?.length > 0 && (
                        <span className="section-count">({selected.products.length})</span>
                      )}
                    </h3>

                    {!selected.products?.length ? (
                      <div className="no-products">
                        <FiPackage />
                        <span>No products linked to this supplier</span>
                      </div>
                    ) : (
                      <div className="products-list">
                        {selected.products.map(product => {
                          const status = getStockStatus(product);
                          return (
                            <div key={product.id} className="product-item">
                              <div className="product-item-left">
                                <div className="product-item-name">{product.name}</div>
                                <div className="product-item-sku">{product.sku}</div>
                              </div>
                              <div className="product-item-right">
                                <span className="product-item-price">
                                  ₹{parseFloat(product.price).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                                </span>
                                <div className="product-stock-info">
                                  <span className="product-stock-qty">{product.stockQuantity} units</span>
                                  <Badge variant={status.variant}>{status.label}</Badge>
                                </div>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>

                </div>
              </>
            ) : (
              <div className="no-selection">
                <FiUsers />
                <p>Select a supplier to view details</p>
              </div>
            )}
          </div>

        </div>
      )}

      {showModal && (
        <SupplierModal
          supplier={editingSupplier}
          onSave={handleSave}
          onClose={() => { setShowModal(false); setEditingSupplier(null); }}
        />
      )}

      <ConfirmDialog
        isOpen={showConfirm}
        title="Delete supplier?"
        message={`"${deletingSupplier?.name}" will be permanently deleted. Products linked to this supplier must be reassigned first.`}
        confirmLabel="Delete"
        onConfirm={handleDeleteConfirm}
        onCancel={() => { setShowConfirm(false); setDeletingSupplier(null); }}
      />
    </div>
  );
}

export default Suppliers;
