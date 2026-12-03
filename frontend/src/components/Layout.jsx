import { useState } from 'react';
import { Outlet, NavLink, useLocation } from 'react-router-dom';
import { FiHome, FiPackage, FiUsers, FiShoppingCart, FiLogOut, FiMenu, FiX } from 'react-icons/fi';
import './Layout.css';

const NAV_ITEMS = [
  { to: '/dashboard', icon: FiHome,         label: 'Dashboard' },
  { to: '/products',  icon: FiPackage,      label: 'Products'  },
  { to: '/suppliers', icon: FiUsers,        label: 'Suppliers' },
  { to: '/sales',     icon: FiShoppingCart, label: 'Sales'     },
];

const PAGE_TITLES = {
  '/dashboard': 'Dashboard',
  '/products':  'Products',
  '/suppliers': 'Suppliers',
  '/sales':     'Sales',
};

function Layout({ onLogout }) {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const username  = localStorage.getItem('stockflow_user') || 'User';
  const initials  = username.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2);
  const location  = useLocation();
  const pageTitle = PAGE_TITLES[location.pathname] || 'StockFlow';

  const closeSidebar = () => setSidebarOpen(false);

  return (
    <div className="layout">
      {/* ── Sidebar overlay (mobile tap-to-close) ── */}
      <div
        className={`sidebar-overlay ${sidebarOpen ? 'visible' : ''}`}
        onClick={closeSidebar}
      />

      {/* ── Sidebar ── */}
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-header">
          <div className="logo-row">
            <div className="logo-icon">📦</div>
            <div>
              <h1 className="logo">StockFlow</h1>
              <p className="subtitle">Inventory Management</p>
            </div>
          </div>
        </div>

        <nav className="nav">
          <span className="nav-section-label">Menu</span>
          {NAV_ITEMS.map(({ to, icon: Icon, label }) => (
            <NavLink key={to} to={to} className="nav-link" onClick={closeSidebar}>
              <span className="nav-link-icon"><Icon /></span>
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="user-card">
            <div className="user-avatar">{initials}</div>
            <div className="user-details">
              <span className="user-name">{username}</span>
              <span className="user-role">Owner</span>
            </div>
          </div>
          <button onClick={onLogout} className="logout-btn">
            <FiLogOut /> Sign out
          </button>
        </div>
      </aside>

      {/* ── Main ── */}
      <div className="main-content">
        <header className="topbar">
          {/* Hamburger — mobile only */}
          <button
            className="topbar-hamburger"
            onClick={() => setSidebarOpen(o => !o)}
            aria-label="Toggle menu"
          >
            {sidebarOpen ? <FiX /> : <FiMenu />}
          </button>

          <span className="topbar-title">{pageTitle}</span>

          <div className="topbar-right">
            <span className="topbar-badge">
              <span className="status-dot" />
              Connected
            </span>
          </div>
        </header>

        <div className="page-wrapper">
          <Outlet />
        </div>
      </div>
    </div>
  );
}

export default Layout;
