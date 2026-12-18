import React, { useState } from 'react';
import styles from './CustomerSidebar.module.css';

const MENU_ITEMS = [
  { id: 'profile', label: 'Profile & Preferences' },
  { id: 'addresses', label: 'Saved Addresses' },
  { id: 'measurements', label: 'Measurements & Sizes' },
  { id: 'orders', label: 'Order History' },
  { id: 'wishlist', label: 'Wishlist' },
  { id: 'loyalty', label: 'Loyalty & Referrals' },
  { id: 'return-policy', label: 'Return Policy' },
  { id: 'support', label: 'Support & Help' }
];

export default function CustomerSidebar({ activeSection, onSelect }) {
  const [mobileOpen, setMobileOpen] = useState(false);
  const currentLabel = MENU_ITEMS.find((m) => m.id === activeSection)?.label || 'Account Menu';

  return (
    <aside className={styles.sidebar} aria-label="Customer Dashboard Navigation">
      <button
        type="button"
        className={styles.mobileToggle}
        aria-expanded={mobileOpen}
        onClick={() => setMobileOpen((prev) => !prev)}
      >
        <span>{currentLabel}</span>
        <span>{mobileOpen ? '▲' : '▼'}</span>
      </button>

      <ul className={`${styles.navList} ${mobileOpen ? styles.navListOpen : ''}`}>
        {MENU_ITEMS.map((item) => {
          const isActive = activeSection === item.id;
          return (
            <li key={item.id}>
              <button
                type="button"
                className={`${styles.navBtn} ${isActive ? styles.active : ''}`}
                aria-current={isActive ? 'page' : undefined}
                onClick={() => {
                  onSelect(item.id);
                  setMobileOpen(false);
                }}
              >
                {item.label}
              </button>
            </li>
          );
        })}
      </ul>
    </aside>
  );
}
