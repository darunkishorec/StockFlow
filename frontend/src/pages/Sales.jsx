import { useState, useEffect, useMemo } from 'react';
import { getSales, getProducts, recordSale, deleteSale } from '../services/api';
import {
  FiPlus, FiShoppingCart, FiSearch, FiX, FiCalendar,
  FiEye, FiTrash2, FiArrowLeft,
} from 'react-icons/fi';
import SaleModal       from '../components/SaleModal';
import SaleDetailPanel from '../components/SaleDetailPanel';
import ConfirmDialog   from '../components/ConfirmDialog';
import Button          from '../components/Button';
import Table           from '../components/Table';
import EmptyState      from '../components/EmptyState';
import SkeletonLoader  from '../components/SkeletonLoader';
import ErrorState      from '../components/ErrorState';
import { useToast }    from '../components/Toast';
import './Sales.css';

function Sales() {
  const [sales, setSales]           = useState([]);
  const [products, setProducts]     = useState([]);
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState(null);
  const [showModal, setShowModal]   = useState(false);
  const [selectedSale, setSelected] = useState(null);
  const [deletingSale, setDeleting] = useState(null);
  const [showConfirm, setShowConfirm] = useState(false);

  const [searchId, setSearchId] = useState('');
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo,   setDateTo]   = useState('');

  const toast = useToast();

  useEffect(() => { loadData(); }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      setError(null);
      const [salesRes, prodRes] = await Promise.all([getSales(), getProducts()]);
      const sorted = (salesRes.data || []).sort(
        (a, b) => new Date(b.saleDate) - new Date(a.saleDate)
      );
      setSales(sorted);
      setProducts(prodRes.data);
    } catch (err) {
      setError(err.message || 'Failed to load sales data');
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async (data) => {
    try {
      const res = await recordSale(data);
      toast.success('Sale recorded successfully');
      setShowModal(false);
      await loadData();
      setSelected(res.data);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error recording sale');
    }
  };

  const handleDeleteClick = (sale, e) => {
    if (e) e.stopPropagation();
    setDeleting(sale);
    setShowConfirm(true);
  };

  const handleDeleteConfirm = async () => {
    try {
      await deleteSale(deletingSale.id);
      toast.success(`Sale #${deletingSale.id} deleted — stock restored`);
      if (selectedSale?.id === deletingSale.id) setSelected(null);
      setShowConfirm(false);
      setDeleting(null);
      await loadData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error deleting sale');
      setShowConfirm(false);
      setDeleting(null);
    }
  };

  const clearFilters = () => { setSearchId(''); setDateFrom(''); setDateTo(''); };
  const hasFilters   = searchId || dateFrom || dateTo;

  const filteredSales = useMemo(() => {
    return sales.filter(sale => {
      if (searchId && !String(sale.id).includes(searchId.trim())) return false;
      if (dateFrom && new Date(sale.saleDate) < new Date(dateFrom)) return false;
      if (dateTo) {
        const end = new Date(dateTo);
        end.setHours(23, 59, 59, 999);
        if (new Date(sale.saleDate) > end) return false;
      }
      return true;
    });
  }, [sales, searchId, dateFrom, dateTo]);

  const totalFiltered = filteredSales.reduce(
    (sum, s) => sum + parseFloat(s.totalAmount), 0
  );

  const formatCurrency = (n) =>
    '₹' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  const formatDateShort = (ds) =>
    new Date(ds).toLocaleDateString('en-IN', { month: 'short', day: 'numeric', year: 'numeric' });

  /* ── Loading ── */
  if (loading) {
    return (
      <div className="sales-page">
        <div className="page-header">
          <div>
            <h1 className="page-title">Sales</h1>
            <p className="page-subtitle">View and manage sales transactions</p>
          </div>
        </div>
        <SkeletonLoader type="table" count={5} />
      </div>
    );
  }

  /* ── Error ── */
  if (error) {
    return (
      <div className="sales-page">
        <div className="page-header">
          <div><h1 className="page-title">Sales</h1></div>
        </div>
        <ErrorState title="Unable to load sales" message={error} onRetry={loadData} />
      </div>
    );
  }

  /* ── Detail view ── */
  if (selectedSale) {
    return (
      <div className="sales-page">
        <div className="detail-back">
          <button className="back-btn" onClick={() => setSelected(null)}>
            <FiArrowLeft /> Back to sales
          </button>
        </div>
        <SaleDetailPanel
          sale={selectedSale}
          onClose={() => setSelected(null)}
          onDelete={(sale) => handleDeleteClick(sale)}
        />
        <ConfirmDialog
          isOpen={showConfirm}
          title="Delete sale?"
          message={`Delete Sale #${deletingSale?.id}? This will restore stock for all items in this transaction.`}
          confirmLabel="Delete & restore stock"
          onConfirm={handleDeleteConfirm}
          onCancel={() => { setShowConfirm(false); setDeleting(null); }}
        />
      </div>
    );
  }

  /* ── List view ── */
  return (
    <div className="sales-page">
      {/* Header */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Sales</h1>
          <p className="page-subtitle">{sales.length} transaction{sales.length !== 1 ? 's' : ''}</p>
        </div>
        <Button variant="primary" icon={FiPlus} onClick={() => setShowModal(true)}>
          Record sale
        </Button>
      </div>

      {/* Toolbar */}
      <div className="sales-toolbar">
        <div className="search-bar">
          <FiSearch />
          <input
            type="text"
            placeholder="Search by sale ID…"
            value={searchId}
            onChange={e => setSearchId(e.target.value.replace(/\D/g, ''))}
          />
          {searchId && (
            <button className="search-clear" onClick={() => setSearchId('')}>
              <FiX size={14} />
            </button>
          )}
        </div>

        <div className="date-filter">
          <FiCalendar />
          <input type="date" value={dateFrom} onChange={e => setDateFrom(e.target.value)} title="From" />
          <span className="date-sep">—</span>
          <input type="date" value={dateTo}   onChange={e => setDateTo(e.target.value)}   title="To"   />
        </div>

        {hasFilters && (
          <button className="clear-filters-btn" onClick={clearFilters}>
            <FiX size={13} /> Clear
          </button>
        )}
      </div>

      {/* Summary bar */}
      {filteredSales.length > 0 && (
        <div className="sales-summary-bar">
          <span>
            {filteredSales.length} sale{filteredSales.length !== 1 ? 's' : ''}
            {hasFilters ? ' matched' : ''}
          </span>
          <span className="summary-revenue">
            Total: <strong>{formatCurrency(totalFiltered)}</strong>
          </span>
        </div>
      )}

      {/* Table or empty */}
      {filteredSales.length === 0 ? (
        <EmptyState
          icon={FiShoppingCart}
          title={hasFilters ? 'No sales match your filters' : 'No sales recorded yet'}
          description={
            hasFilters
              ? 'Try adjusting your search or date range'
              : 'Record your first sale to start tracking revenue'
          }
          action={
            !hasFilters
              ? <Button variant="primary" icon={FiPlus} onClick={() => setShowModal(true)}>Record sale</Button>
              : <Button variant="secondary" onClick={clearFilters}>Clear filters</Button>
          }
        />
      ) : (
        <Table>
          <Table.Header>
            <Table.Row>
              <Table.Head>Sale</Table.Head>
              <Table.Head>Items</Table.Head>
              <Table.Head>Total</Table.Head>
              <Table.Head>Date</Table.Head>
              <Table.Head className="actions">Actions</Table.Head>
            </Table.Row>
          </Table.Header>
          <Table.Body>
            {filteredSales.map(sale => (
              <Table.Row
                key={sale.id}
                onClick={() => setSelected(sale)}
                style={{ cursor: 'pointer' }}
              >
                <Table.Cell>
                  <span className="sale-id-badge">#{sale.id}</span>
                </Table.Cell>
                <Table.Cell>
                  <div className="sale-items-cell">
                    {(sale.items || []).slice(0, 2).map((item, i) => (
                      <div key={i} className="item-row">
                        <span className="item-name">{item.productName}</span>
                        <span className="item-quantity">×{item.quantity}</span>
                      </div>
                    ))}
                    {sale.items?.length > 2 && (
                      <span className="item-more">
                        +{sale.items.length - 2} more
                      </span>
                    )}
                  </div>
                </Table.Cell>
                <Table.Cell>
                  <span className="sale-amount">{formatCurrency(sale.totalAmount)}</span>
                </Table.Cell>
                <Table.Cell>
                  <span className="sale-date-cell">{formatDateShort(sale.saleDate)}</span>
                </Table.Cell>
                <Table.Cell className="actions" onClick={e => e.stopPropagation()}>
                  <div className="action-buttons">
                    <Button
                      variant="ghost" size="small" icon={FiEye} iconOnly
                      onClick={() => setSelected(sale)} title="View details"
                    />
                    <Button
                      variant="danger" size="small" icon={FiTrash2} iconOnly
                      onClick={e => handleDeleteClick(sale, e)} title="Delete"
                    />
                  </div>
                </Table.Cell>
              </Table.Row>
            ))}
          </Table.Body>
        </Table>
      )}

      {showModal && (
        <SaleModal
          products={products}
          onSave={handleSave}
          onClose={() => setShowModal(false)}
        />
      )}

      <ConfirmDialog
        isOpen={showConfirm}
        title="Delete sale?"
        message={`Delete Sale #${deletingSale?.id}? This will restore stock for all items.`}
        confirmLabel="Delete & restore stock"
        onConfirm={handleDeleteConfirm}
        onCancel={() => { setShowConfirm(false); setDeleting(null); }}
      />
    </div>
  );
}

export default Sales;
