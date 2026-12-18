import React, { useEffect, useRef } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './CartDrawer.module.css';

export default function CartDrawer() {
  const { user } = useAuth();
  const { cart, drawerOpen, setDrawerOpen, updateQuantity, removeItem, moveToWishlist } = useCart();
  const navigate = useNavigate();
  const drawerRef = useRef(null);

  useEffect(() => {
    if (!drawerOpen) return undefined;
    function handleKeyDown(e) {
      if (e.key === 'Escape') {
        setDrawerOpen(false);
      }
    }
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [drawerOpen, setDrawerOpen]);

  if (!drawerOpen) return null;

  return (
    <div
      className={styles.overlay}
      role="dialog"
      aria-modal="true"
      aria-label="Shopping Bag"
      onMouseDown={(e) => {
        if (drawerRef.current && !drawerRef.current.contains(e.target)) {
          setDrawerOpen(false);
        }
      }}
    >
      <div ref={drawerRef} className={styles.drawer}>
        <div className={styles.header}>
          <h2 style={{ margin: 0, fontSize: '1.35rem' }}>Your Shopping Bag</h2>
          <button type="button" className="btn btn-ghost" onClick={() => setDrawerOpen(false)}>✕</button>
        </div>

        <div className={styles.items}>
          {cart.notices?.length > 0 && cart.notices.map((n, i) => (
            <div key={i} className="alert alert-error">{n}</div>
          ))}

          {(!cart.items || cart.items.length === 0) ? (
            <p style={{ color: 'var(--color-text-muted)', textAlign: 'center', marginTop: '2rem' }}>
              Your bag is empty. Explore our handwoven sarees and contemporary dresses!
            </p>
          ) : (
            cart.items.map((item) => {
              const productHref = item.productSlug ? `/product/${item.productSlug}` : '/shop';
              return (
                <div key={item.id} className={styles.itemRow}>
                  <Link
                    to={productHref}
                    className={styles.thumbLink}
                    onClick={() => setDrawerOpen(false)}
                    aria-label={item.productName || item.sku}
                  >
                    <img
                      src={resolveMediaUrl(item.imageUrl)}
                      alt={item.productName || item.sku}
                      className={styles.thumb}
                      onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                    />
                  </Link>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <Link
                      to={productHref}
                      style={{ fontWeight: 600, display: 'block' }}
                      onClick={() => setDrawerOpen(false)}
                    >
                      {item.productName || item.variant?.sku}
                    </Link>
                    <div style={{ fontSize: '0.82rem', color: 'var(--color-text-muted)' }}>
                      {item.sku || item.variant?.sku} · {item.colour || item.variant?.colour} · Size {item.size || item.variant?.size}
                    </div>
                    {(item.fallPicoSelected || item.petticoatSelected || item.customStitchingSelected) && (
                      <div style={{ fontSize: '0.78rem', color: 'var(--color-primary)', marginTop: '0.2rem' }}>
                        {item.fallPicoSelected && '• Fall & Pico (+₹199) '}
                        {item.petticoatSelected && '• Matching Petticoat (+₹499) '}
                        {item.customStitchingSelected && '• Custom Stitching (+₹799)'}
                      </div>
                    )}
                    <div style={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: '0.45rem', marginTop: '0.5rem' }}>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.55rem' }} onClick={() => updateQuantity(item.id, item.quantity - 1)}>-</button>
                      <span>{item.quantity}</span>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.2rem 0.55rem' }} onClick={() => updateQuantity(item.id, item.quantity + 1)}>+</button>
                      <button type="button" className="btn btn-ghost" style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem' }} onClick={() => moveToWishlist(item.id)}>Save</button>
                      <button type="button" className="btn btn-ghost" style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem', color: 'var(--color-danger)' }} onClick={() => removeItem(item.id)}>Remove</button>
                    </div>
                  </div>
                  <div style={{ fontWeight: 700, whiteSpace: 'nowrap' }}>
                    ₹{(Number(item.variant?.price || 0) * item.quantity).toLocaleString('en-IN')}
                  </div>
                </div>
              );
            })
          )}
        </div>

        {cart.items?.length > 0 && (
          <div className={styles.footer}>
            <div className={styles.summaryLine}><span>Subtotal</span><span>₹{Number(cart.subtotal || 0).toLocaleString('en-IN')}</span></div>
            {Number(cart.discount) > 0 && (
              <div className={styles.summaryLine} style={{ color: 'var(--color-success)' }}>
                <span>Discount ({cart.couponCode})</span><span>-₹{Number(cart.discount).toLocaleString('en-IN')}</span>
              </div>
            )}
            {Number(cart.addonFee) > 0 && (
              <div className={styles.summaryLine}><span>Customisation &amp; Add-ons</span><span>₹{Number(cart.addonFee).toLocaleString('en-IN')}</span></div>
            )}
            <div className={styles.summaryLine}>
              <span>Shipping</span>
              <span>{Number(cart.shipping) === 0 ? 'FREE' : `₹${Number(cart.shipping).toLocaleString('en-IN')}`}</span>
            </div>
            <div className={styles.summaryLine} style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)' }}>
              <span>GST Included (5%)</span><span>₹{Number(cart.gstIncluded || 0).toLocaleString('en-IN')}</span>
            </div>
            <div className={styles.totalLine}>
              <span>Total</span><span>₹{Number(cart.total || 0).toLocaleString('en-IN')}</span>
            </div>
            <button
              type="button"
              className="btn btn-primary"
              style={{ width: '100%' }}
              onClick={() => {
                setDrawerOpen(false);
                navigate(user ? '/checkout' : '/login?redirect=/checkout');
              }}
            >
              Proceed to Checkout
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
