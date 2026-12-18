import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useWishlist } from '../context/WishlistContext';
import { useCart } from '../context/CartContext';
import { useQuickView } from '../context/QuickViewContext';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';

export default function WishlistPage() {
  const { user } = useAuth();
  const { items, removeFromWishlist } = useWishlist();
  const { addToCart } = useCart();
  const { openQuickView } = useQuickView();

  if (!user) {
    return (
      <main className="container" style={{ padding: '3rem 0' }}>
        <h1>Your Wishlist</h1>
        <p>Please <Link to="/login?redirect=/wishlist" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>sign in</Link> to view your saved sarees and dresses.</p>
      </main>
    );
  }

  async function moveToBag(w) {
    const firstInStock = (w.product?.variants || []).find((v) => (v.stock - v.reservedStock) > 0);
    if (!firstInStock) return;
    await addToCart({ variantId: firstInStock.id, quantity: 1 });
    await removeFromWishlist(w.product.id);
  }

  return (
    <main className="container" style={{ marginTop: '2rem' }}>
      <h1>My Wishlist ({items.length})</h1>
      {items.length === 0 ? (
        <p style={{ color: 'var(--color-text-muted)' }}>No items saved yet.</p>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1.25rem' }}>
          {items.map((w) => {
            const thumb = resolveMediaUrl(w.product?.media?.[0]?.url);
            const inStock = (w.product?.variants || []).some((v) => (v.stock - v.reservedStock) > 0);
            return (
              <div key={w.id} className="card" style={{ padding: '1rem', display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
                <Link to={`/product/${w.product.slug}`} style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                  <img
                    src={thumb}
                    alt={w.product.name}
                    onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                    style={{ width: 68, height: 88, objectFit: 'cover', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-border)', flexShrink: 0 }}
                  />
                  <div>
                    <h3 style={{ margin: '0 0 0.25rem', fontSize: '1.05rem' }}>{w.product.name}</h3>
                    <div style={{ color: 'var(--color-primary)', fontWeight: 700 }}>
                      ₹{Number(w.product.basePrice).toLocaleString('en-IN')}
                    </div>
                    <div style={{ fontSize: '0.78rem', color: inStock ? 'var(--color-success)' : 'var(--color-danger)' }}>
                      {inStock ? 'In Stock' : 'Out of Stock'}
                    </div>
                  </div>
                </Link>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginTop: 'auto' }}>
                  {inStock && (
                    <button type="button" className="btn btn-primary" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem' }} onClick={() => moveToBag(w)}>
                      Move to Bag
                    </button>
                  )}
                  <button
                    type="button"
                    className="btn btn-outline"
                    style={{ padding: '0.4rem 0.7rem', fontSize: '0.85rem', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
                    aria-label={`Quick view for ${w.product.name}`}
                    onClick={(e) => {
                      e.preventDefault();
                      e.stopPropagation();
                      openQuickView(w.product);
                    }}
                  >
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                      <circle cx="12" cy="12" r="3" />
                    </svg>
                    Quick View
                  </button>
                  <Link to={`/product/${w.product.slug}`} className="btn btn-outline" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem' }}>View</Link>
                  <button type="button" className="btn btn-ghost" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem', color: 'var(--color-danger)' }} onClick={() => removeFromWishlist(w.product.id)}>Remove</button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </main>
  );
}
