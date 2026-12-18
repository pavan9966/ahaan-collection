import React, { useEffect, useState } from 'react';
import { createPortal } from 'react-dom';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useWishlist } from '../context/WishlistContext';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './QuickViewModal.module.css';

export default function QuickViewModal({ product, onClose }) {
  const { user } = useAuth();
  const { addToCart } = useCart();
  const { isWishlisted, toggleWishlist } = useWishlist();
  const navigate = useNavigate();
  const location = useLocation();
  const [quantity, setQuantity] = useState(1);
  const [submitting, setSubmitting] = useState(false);
  const [err, setErr] = useState('');

  useEffect(() => {
    setQuantity(1);
    setErr('');
  }, [product?.id]);

  useEffect(() => {
    function handleKeyDown(e) {
      if (e.key === 'Escape') onClose();
    }
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [onClose]);

  if (!product) return null;

  const wishlisted = isWishlisted(product.id);
  const primaryImg = resolveMediaUrl(product.media?.find((m) => m.mediaType === 'IMAGE')?.url || product.media?.[0]?.url);
  const firstAvailableVariant = (product.variants || []).find((v) => (v.stock - v.reservedStock) > 0);
  const maxStock = firstAvailableVariant ? Math.max(1, firstAvailableVariant.stock - firstAvailableVariant.reservedStock) : 0;
  const discountPct = product.mrp > product.basePrice
    ? Math.round(((product.mrp - product.basePrice) / product.mrp) * 100)
    : 0;
  const summaryText = product.description?.trim()
    || [product.fabric, product.occasion, product.weaveType].filter(Boolean).join(' · ')
    || 'Handcrafted ethnic wear from Ahaan Collection.';

  async function handleAdd(goToCheckout = false) {
    if (!firstAvailableVariant) return;
    setErr('');
    setSubmitting(true);
    try {
      await addToCart({ variantId: firstAvailableVariant.id, quantity });
      if (goToCheckout) {
        onClose();
        navigate(user ? '/checkout' : '/login?redirect=/checkout');
      } else {
        onClose();
      }
    } catch (error) {
      setErr(error.message || 'Unable to add item to bag.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleWishlist() {
    setErr('');
    try {
      const res = await toggleWishlist(product.id);
      if (res?.requiresAuth) {
        onClose();
        navigate(`/login?redirect=${encodeURIComponent(location.pathname + location.search)}`);
      }
    } catch {
      // ignore transient error
    }
  }

  function handleFullDetails() {
    onClose();
    navigate(`/product/${product.slug}`);
  }

  return createPortal(
    <div
      className={styles.backdrop}
      onClick={onClose}
      role="presentation"
    >
      <div
        className={styles.modal}
        role="dialog"
        aria-modal="true"
        aria-label={product.name}
        onClick={(e) => e.stopPropagation()}
      >
        <button
          type="button"
          className={styles.closeBtn}
          aria-label="Close quick view"
          onClick={onClose}
        >
          ×
        </button>

        <div className={styles.mediaCol}>
          <img
            src={primaryImg}
            alt={product.media?.[0]?.altText || product.name}
            className={styles.image}
            onError={(e) => {
              e.currentTarget.onerror = null;
              e.currentTarget.src = defaultSareeImg;
            }}
          />
        </div>

        <div className={styles.detailsCol}>
          <h2 className={styles.title}>{product.name}</h2>

          <div className={styles.priceRow}>
            <span className={styles.price}>Rs. {Number(product.basePrice).toLocaleString('en-IN')}</span>
            {discountPct > 0 && (
              <span className={styles.mrp}>Rs. {Number(product.mrp).toLocaleString('en-IN')}</span>
            )}
          </div>

          <p className={styles.description}>{summaryText}</p>

          {err && <p className={styles.feedback} role="alert">{err}</p>}

          <div className={styles.actionsRow}>
            <div className={styles.qtyBox} aria-label="Quantity selector">
              <button
                type="button"
                className={styles.qtyBtn}
                aria-label="Decrease quantity"
                disabled={!firstAvailableVariant || quantity <= 1}
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
              >
                −
              </button>
              <span className={styles.qtyVal}>{quantity}</span>
              <button
                type="button"
                className={styles.qtyBtn}
                aria-label="Increase quantity"
                disabled={!firstAvailableVariant || quantity >= maxStock}
                onClick={() => setQuantity((q) => Math.min(maxStock, q + 1))}
              >
                +
              </button>
            </div>

            <button
              type="button"
              className={styles.addCartBtn}
              disabled={!firstAvailableVariant || submitting}
              onClick={() => handleAdd(false)}
            >
              {!firstAvailableVariant ? 'Out of Stock' : submitting ? 'Adding...' : 'Add to Cart'}
            </button>

            <button
              type="button"
              className={`${styles.wishBtn} ${wishlisted ? styles.wishBtnActive : ''}`}
              aria-label={wishlisted ? `Remove ${product.name} from wishlist` : `Add ${product.name} to wishlist`}
              aria-pressed={wishlisted}
              onClick={handleWishlist}
            >
              {wishlisted ? '♥' : '♡'}
            </button>
          </div>

          <button
            type="button"
            className={styles.buyNowBtn}
            disabled={!firstAvailableVariant || submitting}
            onClick={() => handleAdd(true)}
          >
            Buy Now
          </button>

          <button
            type="button"
            className={styles.fullDetailsLink}
            onClick={handleFullDetails}
          >
            View Full Details »
          </button>
        </div>
      </div>
    </div>,
    document.body
  );
}
