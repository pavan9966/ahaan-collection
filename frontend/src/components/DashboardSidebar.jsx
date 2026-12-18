import React, { useState } from 'react';
import styles from '../styles/DashboardSidebar.module.css';

export const DASHBOARD_MENU_ITEMS = [
  { id: 'overview', label: 'Dashboard Overview', roles: ['OWNER', 'CATALOGUE_MANAGER', 'ORDER_STAFF', 'MARKETING_MANAGER'] },
  { id: 'products', label: 'Products & Media', roles: ['OWNER', 'CATALOGUE_MANAGER'] },
  { id: 'categories', label: 'Categories', roles: ['OWNER', 'CATALOGUE_MANAGER'] },
  { id: 'inventory', label: 'Inventory & Stock', roles: ['OWNER', 'CATALOGUE_MANAGER'] },
  { id: 'orders', label: 'Orders & Shipments', roles: ['OWNER', 'ORDER_STAFF'] },
  { id: 'delivered', label: 'Delivered Products', roles: ['OWNER', 'ORDER_STAFF'] },
  { id: 'returns', label: 'Returns & Refunds', roles: ['OWNER', 'ORDER_STAFF'] },
  { id: 'customers', label: 'Customers', roles: ['OWNER', 'ORDER_STAFF'] },
  { id: 'coupons', label: 'Coupons & Sales', roles: ['OWNER', 'MARKETING_MANAGER'] },
  { id: 'cms', label: 'CMS & Pages', roles: ['OWNER', 'MARKETING_MANAGER'] },
  { id: 'support', label: 'Support Tickets', roles: ['OWNER', 'ORDER_STAFF'] },
  { id: 'reports', label: 'Reports', roles: ['OWNER', 'MARKETING_MANAGER'] },
  { id: 'staff-users', label: 'Staff Users', roles: ['OWNER'] },
  { id: 'audit', label: 'Roles & Audit Logs', roles: ['OWNER'] },
  { id: 'change-password', label: 'Change Password', roles: ['OWNER', 'CATALOGUE_MANAGER', 'ORDER_STAFF', 'MARKETING_MANAGER'] }
];

export default function DashboardSidebar({ user, activeTab, onSelectTab, onLogout }) {
  const [mobileOpen, setMobileOpen] = useState(false);
  const role = user?.role || '';
  const visibleItems = DASHBOARD_MENU_ITEMS.filter((item) => item.roles.includes(role));

  return (
    <aside className={styles.sidebar} aria-label="Dashboard Navigation">
      <div className={styles.mobileHeader}>
        <h2 className={styles.portalTitle}>Dashboard</h2>
        <button
          type="button"
          className={styles.toggleBtn}
          aria-expanded={mobileOpen}
          aria-controls="dashboard-sidebar-nav"
          onClick={() => setMobileOpen((prev) => !prev)}
        >
          {mobileOpen ? 'Close ✕' : 'Menu ☰'}
        </button>
      </div>

      <div className={styles.userCard}>
        <div className={styles.userName}>{user?.name || 'Staff Member'}</div>
        <span className={styles.roleBadge}>{role.replaceAll('_', ' ')}</span>
      </div>

      <ul id="dashboard-sidebar-nav" className={`${styles.navList} ${mobileOpen ? styles.navListOpen : ''}`}>
        {visibleItems.map((item) => {
          const isActive = activeTab === item.id;
          return (
            <li key={item.id}>
              <button
                type="button"
                className={`${styles.navBtn} ${isActive ? styles.navBtnActive : ''}`}
                aria-current={isActive ? 'page' : undefined}
                onClick={() => {
                  onSelectTab(item.id);
                  setMobileOpen(false);
                }}
              >
                {item.label}
              </button>
            </li>
          );
        })}
      </ul>

      <div className={styles.logoutWrap}>
        <button
          type="button"
          className="btn btn-outline"
          style={{ width: '100%', padding: '0.45rem 0.9rem', fontSize: '0.88rem' }}
          onClick={onLogout}
        >
          Logout
        </button>
      </div>
    </aside>
  );
}
