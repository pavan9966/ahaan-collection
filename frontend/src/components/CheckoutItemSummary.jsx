import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './CheckoutItemSummary.module.css';

export default function CheckoutItemSummary({ preview, giftWrap, giftMessage, onRemoveItem, onUpdateQuantity }) {
  const items = preview?.items || [];
  const notices = preview?.notices || [];
  const [updatingId, setUpdatingId] = useState(null);

  async function handleQty(itemId, nextQty) {
    if (!onUpdateQuantity || updatingId === itemId) return;
    setUpdatingId(itemId);
    try {
      await onUpdateQuantity(itemId, nextQty);
    } finally {
      setUpdatingId(null);
    }
  }

  return (
    <section className={styles.panel} aria-label="Order Summary">
      <h2 style={{ marginTop: 0 }}>Order Items ({items.reduce((s, i) => s + i.quantity, 0)})</h2>

      {notices.length > 0 && notices.map((n, idx) => (
        <div key={idx} className="alert alert-error">{n}</div>
      ))}

      {items.length === 0 ? (
        <p style={{ color: 'var(--color-text-muted)' }}>
          Your bag is empty. <Link to="/shop" style={{ color: 'var(--color-primary)', textDecoration: 'underline' }}>Browse Sarees &amp; Dresses</Link>
        </p>
      ) : (
        <div className={styles.itemList}>
          {items.map((item) => {
            const imgSrc = resolveMediaUrl(item.imageUrl);
            return (
              <div key={item.id} className={styles.itemCard}>
                <img
                  src={imgSrc}
                  alt={item.productName || item.sku}
                  className={styles.thumb}
                  onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                />
                <div className={styles.details}>
                  <Link to={`/product/${item.productSlug}`} className={styles.titleLink}>
                    {item.productName || item.sku}
                  </Link>
                  <div className={styles.meta}>
                    {item.categoryName} {item.fabric ? `· ${item.fabric}` : ''}
                  </div>
                  <div className={styles.meta}>
                    SKU: {item.sku} · Size: {item.size} · Colour: {item.colour}
                  </div>
                  {item.productType === 'SAREE' && item.sareeLengthMeters && (
                    <div className={styles.meta}>
                      Saree {item.sareeLengthMeters}m · {item.blousePieceIncluded ? `Blouse ${item.blouseLengthMeters || 0.8}m` : 'No blouse piece'}
                    </div>
                  )}
                  {item.productType === 'DRESS' && (item.fitType || item.dressLength) && (
                    <div className={styles.meta}>
                      {[item.fitType, item.dressLength].filter(Boolean).join(' · ')}
                    </div>
                  )}
                  {(item.fallPicoSelected || item.petticoatSelected || item.customStitchingSelected) && (
                    <div className={styles.addons}>
                      {item.fallPicoSelected && '• Fall & Pico (+₹199) '}
                      {item.petticoatSelected && '• Petticoat (+₹499) '}
                      {item.customStitchingSelected && '• Custom Stitching (+₹799) '}
                      {item.stitchingNotes && <div>Measurements: {item.stitchingNotes}</div>}
                    </div>
                  )}
                  <div className={styles.meta}>
                    Qty: {item.quantity} × ₹{Number(item.unitPrice || 0).toLocaleString('en-IN')} · 5% GST incl.: ₹{Number(item.gstAmount || 0).toLocaleString('en-IN')}
                  </div>
                </div>
                <div className={styles.priceCol}>
                  <strong>₹{Number((item.lineTotal || 0) + (item.addonTotal || 0)).toLocaleString('en-IN')}</strong>
                  {(onUpdateQuantity || onRemoveItem) && (
                    <div className={styles.qtyRow}>
                      {onUpdateQuantity && (
                        <div className={styles.qtyStepper}>
                          <button
                            type="button"
                            className={styles.qtyBtn}
                            aria-label={`Decrease quantity for ${item.productName || item.sku}`}
                            disabled={item.quantity <= 1 || updatingId === item.id}
                            onClick={() => handleQty(item.id, item.quantity - 1)}
                          >
                            −
                          </button>
                          <span className={styles.qtyVal}>{item.quantity}</span>
                          <button
                            type="button"
                            className={styles.qtyBtn}
                            aria-label={`Increase quantity for ${item.productName || item.sku}`}
                            title={item.availableStock != null && item.quantity >= item.availableStock
                              ? `Only ${item.availableStock} in stock`
                              : 'Increase quantity'}
                            disabled={(item.availableStock != null && item.quantity >= item.availableStock) || updatingId === item.id}
                            onClick={() => handleQty(item.id, item.quantity + 1)}
                          >
                            +
                          </button>
                        </div>
                      )}
                      {onRemoveItem && (
                        <button
                          type="button"
                          className="btn btn-ghost"
                          style={{ padding: '0.2rem 0.45rem', fontSize: '0.75rem', color: 'var(--color-danger)' }}
                          disabled={updatingId === item.id}
                          onClick={() => onRemoveItem(item.id)}
                        >
                          Remove
                        </button>
                      )}
                    </div>
                  )}
                  {item.availableStock != null && item.quantity >= item.availableStock && (
                    <span className={styles.stockHint}>Max stock ({item.availableStock})</span>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}

      {giftWrap && (
        <div className={styles.meta} style={{ marginBottom: '0.75rem', color: 'var(--color-primary)' }}>
          • Heritage Gift Wrap (+₹75){giftMessage ? ` — "${giftMessage}"` : ''}
        </div>
      )}

      <div style={{ borderTop: '1px solid var(--color-border)', paddingTop: '0.75rem' }}>
        <div className={styles.summaryRow}>
          <span>Items Subtotal</span>
          <span>₹{Number(preview?.subtotal || 0).toLocaleString('en-IN')}</span>
        </div>
        {Number(preview?.discount || 0) > 0 && (
          <div className={styles.summaryRow} style={{ color: 'var(--color-success)' }}>
            <span>Discount ({preview.couponCode})</span>
            <span>-₹{Number(preview.discount).toLocaleString('en-IN')}</span>
          </div>
        )}
        {Number(preview?.addonFee || 0) > 0 && (
          <div className={styles.summaryRow}>
            <span>Customisation &amp; Add-ons</span>
            <span>₹{Number(preview.addonFee).toLocaleString('en-IN')}</span>
          </div>
        )}
        {Number(preview?.giftWrapFee || 0) > 0 && (
          <div className={styles.summaryRow}>
            <span>Gift Wrapping</span>
            <span>₹{Number(preview.giftWrapFee).toLocaleString('en-IN')}</span>
          </div>
        )}
        <div className={styles.summaryRow}>
          <span>Shipping</span>
          <span>{Number(preview?.shipping || 0) === 0 ? 'FREE' : `₹${Number(preview.shipping).toLocaleString('en-IN')}`}</span>
        </div>
        {Number(preview?.expressFee || 0) > 0 && (
          <div className={styles.summaryRow}>
            <span>Express Priority Fee</span>
            <span>₹{Number(preview.expressFee).toLocaleString('en-IN')}</span>
          </div>
        )}
        {Number(preview?.codFee || 0) > 0 && (
          <div className={styles.summaryRow}>
            <span>COD Handling Fee</span>
            <span>₹{Number(preview.codFee).toLocaleString('en-IN')}</span>
          </div>
        )}
        {Number(preview?.loyaltyDiscount || 0) > 0 && (
          <div className={styles.summaryRow} style={{ color: 'var(--color-success)' }}>
            <span>Loyalty Points ({preview.loyaltyPointsUsed} pts)</span>
            <span>-₹{Number(preview.loyaltyDiscount).toLocaleString('en-IN')}</span>
          </div>
        )}
        {Number(preview?.storeCreditDiscount || 0) > 0 && (
          <div className={styles.summaryRow} style={{ color: 'var(--color-success)' }}>
            <span>Store Credit Applied</span>
            <span>-₹{Number(preview.storeCreditDiscount).toLocaleString('en-IN')}</span>
          </div>
        )}
        <div className={styles.summaryRow} style={{ fontSize: '0.84rem', color: 'var(--color-text-muted)' }}>
          <span>GST Included (5%)</span>
          <span>₹{Number(preview?.gstIncluded || 0).toLocaleString('en-IN')}</span>
        </div>
        <div className={styles.totalRow}>
          <span>Total Payable</span>
          <span>₹{Number(preview?.total || 0).toLocaleString('en-IN')}</span>
        </div>
      </div>
    </section>
  );
}
