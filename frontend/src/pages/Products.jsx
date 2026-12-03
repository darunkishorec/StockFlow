import { useState, useEffect, useCallback, useRef } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  getProducts, getSuppliers,
  createProduct, updateProduct, deleteProduct,
  addStock, reduceStock,
} from '../services/api';
import {
  FiPlus, FiEdit2, FiTrash2,
  FiSearch, FiPackage, FiSliders, FiX,
} from 'react-icons/fi';
import ProductModal   from '../components/ProductModal';
import StockModal     from '../components/StockModal';
import ConfirmDialog  from '../components/ConfirmDialog';
import Table          from '../components/Table';
import Button         from '../components/Button';
import Badge          from '../components/Badge';
import EmptyState     from '../components/EmptyState';
import SkeletonLoader from '../components/SkeletonLoader';
import { useToast }   from '../components/Toast';
import './Products.css';

function Products() {
  const [searchParams, setSearchParams] = useSearchParams();

  const [products, setProducts]               = useState([]);
  const [suppliers, setSuppliers]             = useState([]);
  const [search, setSearch]                   = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [categoryFilter, setCategoryFilter]   = useState('all');
  const [statusFilter, setStatusFilter]       = useState(() => searchParams.get('filter') || 'all');
  const [loading, setLoading]                 = useState(true);
  const [showModal, setShowModal]             = useState(false);
  const [showStockModal, setShowStockModal]   = useState(false);
  const [showConfirm, setShowConfirm]         = useState(false);
  const [editingProduct, setEditingProduct]   = useState(null);
  const [stockProduct, setStockProduct]       = useState(null);
  const [deletingProduct, setDeletingProduct] = useState(null);
  const toast = useToast();
  const debounceTimer = useRef(null);

  // Debounce search
  useEffect(() => {
    clearTimeout(debounceTimer.current);
    debounceTimer.current = setTimeout(() => setDebouncedSearch(search), 400);
    return () => clearTimeout(debounceTimer.current);
  }, [search]);

  useEffect(() => { loadData(); }, [debouncedSearch]);

  useEffect(() => {
    const param = searchParams.get('filter');
    if (param === 'low' || param === 'out') setStatusFilter(param);
  }, []);

  const loadData = async () => {
    try {
      const [prodRes, supRes] = await Promise.all([
        getProducts(debouncedSearch),
        getSuppliers(),
      ]);
      setProducts(prodRes.data);
      setSuppliers(supRes.data);
    } catch {
      // silent — backend may not be running in preview
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async (data) => {
    try {
      if (editingProduct) {
        await updateProduct(editingProduct.id, data);
        toast.success('Product updated');
      } else {
        await createProduct(data);
        toast.success('Product added');
      }
      setShowModal(false);
      setEditingProduct(null);
      loadData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error saving product');
    }
  };

  const handleDeleteConfirm = async () => {
    try {
      await deleteProduct(deletingProduct.id);
      toast.success('Product deleted');
      setShowConfirm(false);
      setDeletingProduct(null);
      loadData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error deleting product');
    }
  };

  const handleStockSave = async (type, quantity) => {
    try {
      if (type === 'add') {
        await addStock(stockProduct.id, quantity);
        toast.success(`Added ${quantity} units to ${stockProduct.name}`);
      } else {
        await reduceStock(stockProduct.id, quantity);
        toast.success(`Reduced ${stockProduct.name} by ${quantity} units`);
      }
      setShowStockModal(false);
      setStockProduct(null);
      loadData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error adjusting stock');
    }
  };

  const getStockStatus = (p) => {
    if (p.stockQuantity === 0)                       return { label: 'Out of stock', variant: 'danger'  };
    if (p.stockQuantity <= p.lowStockThreshold)      return { label: 'Low stock',    variant: 'warning' };
    return                                                  { label: 'In stock',     variant: 'success' };
  };

  const categories = [
    'all',
    ...Array.from(new Set(products.map(p => p.category).filter(Boolean))).sort(),
  ];

  const filteredProducts = products.filter(p => {
    const byStatus =
      statusFilter === 'low' ? p.stockQuantity <= p.lowStockThreshold :
      statusFilter === 'out' ? p.stockQuantity === 0 : true;
    const byCat = categoryFilter === 'all' || p.category === categoryFilter;
    return byStatus && byCat;
  });

  const handleStatusFilter = (value) => {
    setStatusFilter(value);
    if (value === 'all') searchParams.delete('filter');
    else searchParams.set('filter', value);
    setSearchParams(searchParams, { replace: true });
  };

  const clearAllFilters = () => {
    setSearch('');
    setDebouncedSearch('');
    setCategoryFilter('all');
    handleStatusFilter('all');
  };

  const hasFilters = statusFilter !== 'all' || categoryFilter !== 'all' || search;

  if (loading) {
    return (
      <div className="products-page">
        <div className="page-header">
          <div>
            <h1 className="page-title">Products</h1>
            <p className="page-subtitle">Manage your inventory</p>
          </div>
        </div>
        <SkeletonLoader type="table" count={5} />
      </div>
    );
  }

  return (
    <div className="products-page">
      {/* ── Header ── */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Products</h1>
          <p className="page-subtitle">{products.length} product{products.length !== 1 ? 's' : ''} total</p>
        </div>
        <Button variant="primary" icon={FiPlus} onClick={() => { setEditingProduct(null); setShowModal(true); }}>
          Add product
        </Button>
      </div>

      {/* ── Toolbar ── */}
      <div className="products-toolbar">
        <div className="search-bar">
          <FiSearch />
          <input
            type="text"
            placeholder="Search by name, SKU or category…"
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
          {search && (
            <button className="search-clear" onClick={() => { setSearch(''); setDebouncedSearch(''); }}>
              <FiX />
            </button>
          )}
        </div>

        <select
          className="category-select"
          value={categoryFilter}
          onChange={e => setCategoryFilter(e.target.value)}
        >
          {categories.map(cat => (
            <option key={cat} value={cat}>
              {cat === 'all' ? 'All categories' : cat}
            </option>
          ))}
        </select>

        <div className="status-filters">
          {[
            { value: 'all', label: 'All'          },
            { value: 'low', label: 'Low stock'     },
            { value: 'out', label: 'Out of stock'  },
          ].map(f => (
            <button
              key={f.value}
              className={`filter-btn ${statusFilter === f.value ? 'active' : ''}`}
              onClick={() => handleStatusFilter(f.value)}
            >
              {f.label}
            </button>
          ))}
        </div>
      </div>

      {/* Active filter info */}
      {hasFilters && (
        <div className="active-filters">
          <span>Showing {filteredProducts.length} result{filteredProducts.length !== 1 ? 's' : ''}</span>
          <button className="clear-all-btn" onClick={clearAllFilters}>Clear filters</button>
        </div>
      )}

      {/* Table or empty */}
      {filteredProducts.length === 0 ? (
        <EmptyState
          icon={FiPackage}
          title="No products found"
          description={
            hasFilters
              ? 'Try adjusting your search or filters'
              : 'Add your first product to get started'
          }
          action={
            !hasFilters &&
            <Button variant="primary" icon={FiPlus} onClick={() => { setEditingProduct(null); setShowModal(true); }}>
              Add product
            </Button>
          }
        />
      ) : (
        <Table>
          <Table.Header>
            <Table.Row>
              <Table.Head>Product</Table.Head>
              <Table.Head>Category</Table.Head>
              <Table.Head>Supplier</Table.Head>
              <Table.Head>Price</Table.Head>
              <Table.Head>Stock</Table.Head>
              <Table.Head>Status</Table.Head>
              <Table.Head className="actions">Actions</Table.Head>
            </Table.Row>
          </Table.Header>
          <Table.Body>
            {filteredProducts.map(product => {
              const status = getStockStatus(product);
              return (
                <Table.Row key={product.id}>
                  <Table.Cell>
                    <div className="product-name-cell">
                      <span className="product-name">{product.name}</span>
                      <span className="product-sku">{product.sku}</span>
                    </div>
                  </Table.Cell>
                  <Table.Cell>
                    {product.category
                      ? <span className="category-tag">{product.category}</span>
                      : <span className="text-muted">—</span>}
                  </Table.Cell>
                  <Table.Cell>
                    <span className="supplier-label">{product.supplierName || '—'}</span>
                  </Table.Cell>
                  <Table.Cell>
                    <span className="product-price">
                      ₹{parseFloat(product.price).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                    </span>
                  </Table.Cell>
                  <Table.Cell>
                    <div className="stock-cell">
                      <span className={`stock-qty ${product.stockQuantity === 0 ? 'zero' : product.stockQuantity <= product.lowStockThreshold ? 'low' : ''}`}>
                        {product.stockQuantity}
                      </span>
                      <span className="stock-threshold">/ {product.lowStockThreshold}</span>
                    </div>
                  </Table.Cell>
                  <Table.Cell>
                    <Badge variant={status.variant}>{status.label}</Badge>
                  </Table.Cell>
                  <Table.Cell className="actions">
                    <div className="action-buttons">
                      <Button
                        variant="ghost" size="small" icon={FiSliders} iconOnly
                        onClick={() => { setStockProduct(product); setShowStockModal(true); }}
                        title="Adjust stock"
                      />
                      <Button
                        variant="ghost" size="small" icon={FiEdit2} iconOnly
                        onClick={() => { setEditingProduct(product); setShowModal(true); }}
                        title="Edit"
                      />
                      <Button
                        variant="danger" size="small" icon={FiTrash2} iconOnly
                        onClick={() => { setDeletingProduct(product); setShowConfirm(true); }}
                        title="Delete"
                      />
                    </div>
                  </Table.Cell>
                </Table.Row>
              );
            })}
          </Table.Body>
        </Table>
      )}

      {showModal && (
        <ProductModal
          product={editingProduct}
          suppliers={suppliers}
          onSave={handleSave}
          onClose={() => { setShowModal(false); setEditingProduct(null); }}
        />
      )}

      {showStockModal && (
        <StockModal
          product={stockProduct}
          onSave={handleStockSave}
          onClose={() => { setShowStockModal(false); setStockProduct(null); }}
        />
      )}

      <ConfirmDialog
        isOpen={showConfirm}
        title="Delete product?"
        message={`"${deletingProduct?.name}" will be permanently deleted. This cannot be undone.`}
        confirmLabel="Delete"
        onConfirm={handleDeleteConfirm}
        onCancel={() => { setShowConfirm(false); setDeletingProduct(null); }}
      />
    </div>
  );
}

export default Products;
