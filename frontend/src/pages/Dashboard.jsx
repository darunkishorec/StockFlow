import { useState, useEffect } from 'react';
import { getDashboard, getLowStockProducts, getSales } from '../services/api';
import { FiPackage, FiLayers, FiAlertTriangle, FiDollarSign, FiShoppingBag, FiTrendingUp } from 'react-icons/fi';
import { Link } from 'react-router-dom';
import StatCard from '../components/StatCard';
import Badge from '../components/Badge';
import SkeletonLoader from '../components/SkeletonLoader';
import ErrorState from '../components/ErrorState';
import './Dashboard.css';

function Dashboard() {
  const [stats, setStats]           = useState(null);
  const [lowStockItems, setLowStock] = useState([]);
  const [recentSales, setSales]      = useState([]);
  const [loading, setLoading]        = useState(true);
  const [error, setError]            = useState(null);

  useEffect(() => { loadData(); }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      setError(null);
      const [dashRes, lowRes, salesRes] = await Promise.all([
        getDashboard(),
        getLowStockProducts(),
        getSales(),
      ]);
      setStats(dashRes.data);
      setLowStock(lowRes.data || []);
      const sorted = (salesRes.data || [])
        .sort((a, b) => new Date(b.saleDate) - new Date(a.saleDate))
        .slice(0, 5);
      setSales(sorted);
    } catch (err) {
      setError(err.message || 'Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (ds) => {
    const date = new Date(ds);
    const diff = Math.floor((Date.now() - date) / 86400000);
    if (diff === 0) return 'Today';
    if (diff === 1) return 'Yesterday';
    if (diff < 7)  return `${diff}d ago`;
    return date.toLocaleDateString('en-IN', { month: 'short', day: 'numeric' });
  };

  const formatCurrency = (n) =>
    '₹' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  const today = new Date().toLocaleDateString('en-IN', {
    weekday: 'long', month: 'long', day: 'numeric', year: 'numeric',
  });

  if (loading) {
    return (
      <div className="dashboard">
        <div className="page-header">
          <div><div className="page-title">Dashboard</div><div className="page-subtitle">Overview of your inventory and sales</div></div>
        </div>
        <div className="stats-grid">
          {[...Array(4)].map((_, i) => <SkeletonLoader key={i} type="stat" />)}
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="dashboard">
        <div className="page-header">
          <div><div className="page-title">Dashboard</div></div>
        </div>
        <ErrorState title="Unable to load dashboard" message={error} onRetry={loadData} />
      </div>
    );
  }

  const sortedLow = [...lowStockItems].sort((a, b) => {
    const pa = a.stockQuantity / (a.lowStockThreshold || 1);
    const pb = b.stockQuantity / (b.lowStockThreshold || 1);
    return pa - pb;
  }).slice(0, 6);

  return (
    <div className="dashboard">
      {/* ── Header ── */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your inventory and sales</p>
        </div>
        <span className="page-date">{today}</span>
      </div>

      {/* ── KPI Cards ── */}
      <div className="stats-grid">
        <StatCard
          icon={FiPackage}
          label="Total Products"
          value={stats.totalProducts.toLocaleString()}
          colourIndex={0}
        />
        <StatCard
          icon={FiLayers}
          label="Stock Units"
          value={stats.totalStockUnits.toLocaleString()}
          colourIndex={1}
        />
        <StatCard
          icon={FiAlertTriangle}
          label="Low Stock Items"
          value={stats.lowStockCount.toLocaleString()}
          variant={stats.lowStockCount > 0 ? 'warning' : 'default'}
          colourIndex={2}
        />
        <StatCard
          icon={FiDollarSign}
          label="Total Revenue"
          value={formatCurrency(stats.totalRevenue)}
          colourIndex={3}
        />
      </div>

      {/* ── Lower panels ── */}
      <div className="dashboard-grid">

        {/* Recent Sales */}
        <div className="dashboard-section">
          <div className="section-header">
            <h2 className="section-title">Recent Sales</h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <span className="section-count">{recentSales.length} of {stats.totalSalesCount}</span>
              <Link to="/sales" className="section-link">View all →</Link>
            </div>
          </div>

          {recentSales.length > 0 ? (
            <div className="recent-sales">
              {recentSales.map(sale => (
                <div key={sale.id} className="recent-sale-item">
                  <div className="sale-left">
                    <div className="sale-icon"><FiShoppingBag /></div>
                    <div>
                      <div className="sale-id">Sale #{sale.id}</div>
                      <div className="sale-items-count">
                        {sale.items?.length ?? 0} {sale.items?.length === 1 ? 'item' : 'items'}
                      </div>
                    </div>
                  </div>
                  <div className="sale-right">
                    <div className="sale-amount">{formatCurrency(sale.totalAmount)}</div>
                    <div className="sale-date">{formatDate(sale.saleDate)}</div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="empty-section">
              <FiTrendingUp />
              <p>No sales recorded yet</p>
            </div>
          )}
        </div>

        {/* Low Stock */}
        <div className="dashboard-section">
          <div className="section-header">
            <h2 className="section-title">Low Stock Items</h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <span className="section-count">{sortedLow.length} items</span>
              <Link to="/products" className="section-link">View all →</Link>
            </div>
          </div>

          {sortedLow.length > 0 ? (
            <div className="low-stock-list">
              {sortedLow.map(product => {
                const pct = (product.stockQuantity / (product.lowStockThreshold || 1)) * 100;
                const isCritical = product.stockQuantity === 0 || pct < 50;
                return (
                  <div key={product.id} className="low-stock-item">
                    <div className="product-info">
                      <span className="product-name">{product.name}</span>
                      <span className="product-sku">{product.sku}</span>
                    </div>
                    <div className="stock-right">
                      <span className="stock-fraction">
                        {product.stockQuantity} / {product.lowStockThreshold}
                      </span>
                      <Badge variant={isCritical ? 'danger' : 'warning'}>
                        {product.stockQuantity === 0 ? 'Out' : isCritical ? 'Critical' : 'Low'}
                      </Badge>
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="empty-section">
              <FiPackage />
              <p>All products are well stocked</p>
            </div>
          )}
        </div>

      </div>
    </div>
  );
}

export default Dashboard;
