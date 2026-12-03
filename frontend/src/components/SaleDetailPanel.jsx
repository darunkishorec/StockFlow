import { FiPrinter, FiTrash2, FiShoppingCart } from 'react-icons/fi';
import Button from './Button';
import Badge from './Badge';
import './SaleDetailPanel.css';

function SaleDetailPanel({ sale, onDelete }) {
  const handlePrint = () => window.print();

  const formatDate = (ds) =>
    new Date(ds).toLocaleDateString('en-IN', {
      weekday: 'long', year: 'numeric', month: 'long', day: 'numeric',
      hour: '2-digit', minute: '2-digit',
    });

  const formatCurrency = (n) =>
    '₹' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  const subtotal = sale.items.reduce(
    (sum, item) => sum + parseFloat(item.priceAtSale) * item.quantity, 0
  );

  return (
    <div className="sale-detail-panel">
      {/* ── Header ── */}
      <div className="detail-panel-header no-print">
        <div className="detail-panel-title">
          <div className="sale-id-large">
            <div className="sale-icon-wrap"><FiShoppingCart /></div>
            Sale #{sale.id}
          </div>
          <span className="sale-date-label">{formatDate(sale.saleDate)}</span>
        </div>
        <div className="detail-panel-actions">
          <Button variant="secondary" size="small" icon={FiPrinter} onClick={handlePrint}>
            Print receipt
          </Button>
          <Button variant="danger" size="small" icon={FiTrash2} onClick={() => onDelete(sale)}>
            Delete sale
          </Button>
        </div>
      </div>

      {/* ── Receipt card ── */}
      <div className="receipt-card">

        {/* Print-only header */}
        <div className="print-only receipt-print-header">
          <h1>StockFlow</h1>
          <p>Sales Receipt</p>
          <p className="receipt-print-date">{formatDate(sale.saleDate)}</p>
        </div>

        {/* Meta strip */}
        <div className="receipt-meta">
          {[
            { label: 'Sale ID',  value: `#${sale.id}` },
            { label: 'Date',     value: new Date(sale.saleDate).toLocaleDateString('en-IN', { month: 'short', day: 'numeric', year: 'numeric' }) },
            { label: 'Items',    value: `${sale.items.length} product${sale.items.length !== 1 ? 's' : ''}` },
            { label: 'Status',   value: <Badge variant="success">Completed</Badge> },
          ].map(({ label, value }) => (
            <div key={label} className="receipt-meta-item">
              <span className="meta-label">{label}</span>
              <span className="meta-value">{value}</span>
            </div>
          ))}
        </div>

        {/* Items table */}
        <div className="receipt-items">
          <div className="receipt-items-header">
            <span className="col-product">Product</span>
            <span className="col-qty">Qty</span>
            <span className="col-price">Unit price</span>
            <span className="col-total">Total</span>
          </div>

          {sale.items.map((item, i) => {
            const lineTotal = parseFloat(item.priceAtSale) * item.quantity;
            return (
              <div key={i} className="receipt-item-row">
                <div className="col-product">
                  <span className="item-product-name">{item.productName}</span>
                </div>
                <div className="col-qty">
                  <span className="item-qty-badge">×{item.quantity}</span>
                </div>
                <div className="col-price">{formatCurrency(item.priceAtSale)}</div>
                <div className="col-total item-line-total">{formatCurrency(lineTotal)}</div>
              </div>
            );
          })}
        </div>

        {/* Totals */}
        <div className="receipt-totals">
          <div className="total-row">
            <span>Subtotal ({sale.items.length} item{sale.items.length !== 1 ? 's' : ''})</span>
            <span>{formatCurrency(subtotal)}</span>
          </div>
          <div className="total-row grand-total">
            <span>Total</span>
            <span>{formatCurrency(sale.totalAmount)}</span>
          </div>
        </div>

        {/* Print footer */}
        <div className="print-only receipt-print-footer">
          <p>Thank you for your business!</p>
        </div>

      </div>
    </div>
  );
}

export default SaleDetailPanel;
