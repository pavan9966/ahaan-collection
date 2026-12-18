import React, { useState, useEffect, useRef } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import SearchBar from './SearchBar';
import MegaMenu from './MegaMenu';
import styles from './Navbar.module.css';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { itemCount, setDrawerOpen } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const isStaffDashboard = isAdmin && (location.pathname.startsWith('/dashboard') || location.pathname.startsWith('/admin'));
  const [categories, setCategories] = useState([]);
  const [announcements, setAnnouncements] = useState(['Free Shipping & Fall/Pico above Rs. 1,999 | Code: WELCOME10']);
  const [megaOpen, setMegaOpen] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const megaContainerRef = useRef(null);
  const closeTimerRef = useRef(null);

  function openMegaMenu() {
    if (closeTimerRef.current) {
      clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
    setMegaOpen(true);
  }

  function scheduleCloseMegaMenu() {
    if (closeTimerRef.current) clearTimeout(closeTimerRef.current);
    closeTimerRef.current = setTimeout(() => {
      setMegaOpen(false);
      closeTimerRef.current = null;
    }, 180);
  }

  function closeMegaMenuImmediately() {
    if (closeTimerRef.current) {
      clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
    setMegaOpen(false);
  }

  useEffect(() => {
    closeMegaMenuImmediately();
    setMobileOpen(false);
  }, [location.pathname, location.search]);

  useEffect(() => {
    function handleOutsideClick(e) {
      if (megaContainerRef.current && !megaContainerRef.current.contains(e.target)) {
        closeMegaMenuImmediately();
      }
    }
    function handleKeyDown(e) {
      if (e.key === 'Escape') {
        closeMegaMenuImmediately();
        setMobileOpen(false);
      }
    }
    document.addEventListener('mousedown', handleOutsideClick);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('mousedown', handleOutsideClick);
      document.removeEventListener('keydown', handleKeyDown);
      if (closeTimerRef.current) clearTimeout(closeTimerRef.current);
    };
  }, []);

  useEffect(() => {
    api.get('/catalog/categories').then(setCategories).catch(() => {});
    api.get('/cms/home').then((res) => {
      if (res.announcements && res.announcements.length > 0) {
        setAnnouncements(res.announcements.map((a) => a.title));
      }
    }).catch(() => {});
  }, []);

  return (
    <header className={styles.header}>
      {!isStaffDashboard && (
        <div className={styles.announcement}>
          {announcements.length > 1 ? (
            <div className={styles.marqueeTrack}>
              {announcements.map((text, idx) => (
                <span key={idx} className={styles.marqueeItem}>✦ {text}</span>
              ))}
            </div>
          ) : (
            <span>{announcements[0]}</span>
          )}
        </div>
      )}
      <div className={styles.navInner}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', minWidth: 0 }}>
          <button
            type="button"
            className={styles.mobileMenuBtn}
            aria-label="Toggle navigation menu"
            aria-expanded={mobileOpen}
            aria-controls="mobile-nav-drawer"
            onClick={() => setMobileOpen((prev) => !prev)}
          >
            {mobileOpen ? '✕' : '☰'}
          </button>
          <Link to="/" className={styles.brand} aria-label="Ahaan Collection">
            <span className={styles.brandTop}>AHAAN</span>
            <span className={styles.brandBottom}>COLLECTION</span>
          </Link>
        </div>

        <nav className={styles.navLinks} aria-label="Main Navigation">
          <div
            ref={megaContainerRef}
            className={styles.megaTriggerWrap}
            onMouseEnter={openMegaMenu}
            onMouseLeave={scheduleCloseMegaMenu}
          >
            <button
              type="button"
              className={styles.megaTriggerBtn}
              aria-expanded={megaOpen}
              aria-haspopup="true"
              onClick={() => (megaOpen ? closeMegaMenuImmediately() : openMegaMenu())}
              onFocus={openMegaMenu}
            >
              Collections ▾
            </button>
            {megaOpen && (
              <MegaMenu
                categories={categories}
                onClose={closeMegaMenuImmediately}
                onMouseEnter={openMegaMenu}
                onMouseLeave={scheduleCloseMegaMenu}
              />
            )}
          </div>
          <Link to="/shop?category=sarees" className={styles.navLink}>Sarees</Link>
          <Link to="/shop?category=dresses" className={styles.navLink}>Dresses</Link>
          <Link to="/shop?collection=wedding" className={styles.navLink}>Bridal</Link>
          <Link to="/shop?collection=sale" className={styles.navLink}>Sale</Link>
        </nav>

        <div className={styles.desktopSearch}>
          <SearchBar />
        </div>

        <div className={styles.actions}>
          {!isAdmin && (
            <Link to="/wishlist" className={styles.iconBtn} aria-label="Wishlist" title="Wishlist">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
              </svg>
            </Link>
          )}
          {user ? (
            <>
              {!isAdmin && (
                <Link to="/profile" className={styles.iconBtn} aria-label="My Account" title={user.name || 'Account'}>
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                    <circle cx="12" cy="7" r="4" />
                  </svg>
                  <span className={styles.actionText}>{user.name?.split(' ')[0] || 'Account'}</span>
                </Link>
              )}
              {isAdmin && (
                <Link to="/dashboard" className={styles.iconBtn} aria-label="Dashboard" title="Dashboard">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                    <rect x="3" y="3" width="7" height="7" />
                    <rect x="14" y="3" width="7" height="7" />
                    <rect x="14" y="14" width="7" height="7" />
                    <rect x="3" y="14" width="7" height="7" />
                  </svg>
                  <span className={styles.actionText}>Dashboard</span>
                </Link>
              )}
              <button
                type="button"
                className={styles.iconBtn}
                aria-label="Logout"
                title="Logout"
                onClick={() => { logout(); navigate('/'); }}
              >
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                  <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
                  <polyline points="16 17 21 12 16 7" />
                  <line x1="21" y1="12" x2="9" y2="12" />
                </svg>
                <span className={styles.hideMobile}>Logout</span>
              </button>
            </>
          ) : (
            <Link to="/login" className={`${styles.iconBtn} ${styles.nowrapBtn}`} aria-label="Sign In">
              Sign In
            </Link>
          )}
          {!isAdmin && (
            <button
              type="button"
              className={styles.iconBtn}
              aria-label={`Bag (${itemCount} items)`}
              title={`Bag (${itemCount})`}
              onClick={() => setDrawerOpen(true)}
            >
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z" />
                <line x1="3" y1="6" x2="21" y2="6" />
                <path d="M16 10a4 4 0 0 1-8 0" />
              </svg>
              <span className={styles.cartBadge}>{itemCount}</span>
            </button>
          )}
        </div>
      </div>

      {mobileOpen && (
        <div id="mobile-nav-drawer" className={styles.mobileDrawer}>
          <SearchBar />
          <Link to="/shop" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>All Collections</Link>
          <Link to="/shop?category=sarees" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Heritage Sarees</Link>
          <Link to="/shop?category=dresses" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Designer Dresses</Link>
          <Link to="/shop?collection=wedding" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Bridal &amp; Wedding</Link>
          <Link to="/shop?collection=sale" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Seasonal Sale</Link>
          <Link to="/track-order" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Track Order</Link>
          <Link to="/support" className={styles.mobileDrawerLink} onClick={() => setMobileOpen(false)}>Support</Link>
          <div className={styles.mobileDrawerActions}>
            {!isAdmin && (
              <Link to="/wishlist" className="btn btn-outline" onClick={() => setMobileOpen(false)}>Wishlist ♡</Link>
            )}
            {user ? (
              <>
                {!isAdmin && (
                  <Link to="/profile" className="btn btn-outline" onClick={() => setMobileOpen(false)}>
                    {user.name?.split(' ')[0] || 'Account'}
                  </Link>
                )}
                {isAdmin && (
                  <Link to="/dashboard" className="btn btn-primary" onClick={() => setMobileOpen(false)}>Dashboard</Link>
                )}
                <button type="button" className="btn btn-ghost" onClick={() => { setMobileOpen(false); logout(); navigate('/'); }}>
                  Logout
                </button>
              </>
            ) : (
              <Link to="/login" className="btn btn-primary" onClick={() => setMobileOpen(false)}>Sign In</Link>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
