import React, { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useWishlist } from '../context/WishlistContext';
import { useCart } from '../context/CartContext';
import { useQuickView } from '../context/QuickViewContext';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './ProductCard.module.css';

export default function ProductCard({ product, showQuickView = true }) {
  const { isWishlisted, toggleWishlist } = useWishlist();
  const { addToCart } = useCart();
  const { openQuickView } = useQuickView();
  const navigate = useNavigate();
  const location = useLocation();
  const [adding, setAdding] = useState(false);
  const wishlisted = isWishlisted(product.id);
  const primaryImg = resolveMediaUrl(product.media?.find((m) => m.mediaType === 'IMAGE')?.url || product.media?.[0]?.url);
  const firstAvailableVariant = (product.variants || []).find((v) => (v.stock - v.reservedStock) > 0);
  const totalStock = (product.variants || []).reduce((sum, v) => sum + Math.max(0, v.stock - v.reservedStock), 0);
  const discountPct = product.mrp > product.basePrice
    ? Math.round(((product.mrp - product.basePrice) / product.mrp) * 100)
    : 0;

  async function handleQuickAdd(e) {
    e.preventDefault();
    e.stopPropagation();
    if (!firstAvailableVariant) {
      navigate(`/product/${product.slug}`);
      return;
    }
    setAdding(true);
    try {
      await addToCart({ variantId: firstAvailableVariant.id, quantity: 1 });
    } finally {
      setAdding(false);
    }
  }

  async function handleWishlist(e) {
    e.preventDefault();
    e.stopPropagation();
    try {
      const res = await toggleWishlist(product.id);
      if (res?.requiresAuth) {
        navigate(`/login?redirect=${encodeURIComponent(location.pathname + location.search)}`);
      }
    } catch {
      // ignore transient error
    }
  }

  return (
    <article className={styles.card}>
      <Link to={`/product/${product.slug}`} className={styles.imageWrap}>
        <img
          src={primaryImg}
          alt={product.media?.[0]?.altText || product.name}
          loading="lazy"
          onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
          className={styles.image}
        />
        {discountPct > 0 && <span className={styles.discountBadge}>{discountPct}% OFF</span>}
        {product.newlyAdded && (
          <span className={styles.newBadge} style={discountPct === 0 ? { top: '0.7rem' } : undefined}>
            Newly Added
          </span>
        )}
        {totalStock === 0 && <span className={styles.stockBadge}>Out of Stock</span>}
        {totalStock > 0 && totalStock <= 3 && <span className={styles.stockBadge}>Only {totalStock} left</span>}
        <button
          type="button"
          className={`${styles.wishBtn} ${wishlisted ? styles.wishBtnActive : ''}`}
          aria-label={wishlisted ? `Remove ${product.name} from wishlist` : `Add ${product.name} to wishlist`}
          aria-pressed={wishlisted}
          onClick={handleWishlist}
        >
          {wishlisted ? '♥' : '♡'}
        </button>
        {showQuickView && (
          <button
            type="button"
            className={styles.quickViewBtn}
            aria-label={`Quick view for ${product.name}`}
            title="Quick View"
            onClick={(e) => {
              e.preventDefault();
              e.stopPropagation();
              openQuickView(product);
            }}
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
              <circle cx="12" cy="12" r="3" />
            </svg>
          </button>
        )}
      </Link>
      <div className={styles.body}>
        <span className={styles.meta}>{product.fabric} · {product.occasion}</span>
        <h3 className={styles.title}>
          <Link to={`/product/${product.slug}`}>{product.name}</Link>
        </h3>
        <div className={styles.priceRow}>
          <span className={styles.price}>₹{Number(product.basePrice).toLocaleString('en-IN')}</span>
          {discountPct > 0 && (
            <span className={styles.mrp}>₹{Number(product.mrp).toLocaleString('en-IN')}</span>
          )}
        </div>
        <span className={styles.taxNote}>Incl. of all taxes (GST)</span>
        <div className={styles.cardActions}>
          <button
            type="button"
            className="btn btn-primary"
            style={{ flex: 1, padding: '0.45rem 0.6rem', fontSize: '0.8rem' }}
            disabled={!firstAvailableVariant || adding}
            onClick={handleQuickAdd}
          >
            {!firstAvailableVariant ? 'Out of Stock' : adding ? 'Adding...' : 'Add to Bag'}
          </button>
          <Link
            to={`/product/${product.slug}`}
            className="btn btn-outline"
            style={{ padding: '0.45rem 0.65rem', fontSize: '0.8rem' }}
          >
            Details
          </Link>
        </div>
      </div>
    </article>
  );
}
