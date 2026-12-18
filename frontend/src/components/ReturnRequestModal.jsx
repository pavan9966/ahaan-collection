import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../services/api';
import styles from './Modal.module.css';

const REASONS = [
  'Size / Fit issue',
  'Damaged or defective item',
  'Colour / fabric mismatch',
  'Wrong item delivered',
  'Other'
];

export default function ReturnRequestModal({ order, onClose, onSubmitted }) {
  const items = order?.items || [];
  const isItemEligible = (i) => i.returnable && (!i.returnStatus || i.returnStatus === 'REJECTED');
  const eligibleItems = items.filter(isItemEligible);

  const isCodOrder = order?.paymentMethod === 'COD';
  const [selectedItemIds, setSelectedItemIds] = useState(() =>
    eligibleItems.length > 0 ? [eligibleItems[0].id] : []
  );
  const [requestType, setRequestType] = useState('RETURN');
  const [reason, setReason] = useState(REASONS[0]);
  const [refundMethod, setRefundMethod] = useState(isCodOrder ? 'STORE_CREDIT' : 'ORIGINAL_SOURCE');
  const [notes, setNotes] = useState('');
  const [uploadedPhotos, setUploadedPhotos] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [policyAccepted, setPolicyAccepted] = useState(false);
  const [showPolicySummary, setShowPolicySummary] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  if (!order) return null;

  const isSizeFit = reason === 'Size / Fit issue';

  const isBogoOrder = Boolean(order?.bogoOrder) || items.some((i) => i.bogoFree);
  const selectedItems = items.filter((i) => selectedItemIds.includes(i.id));
  const selectedGross = selectedItems.reduce((sum, i) => sum + Number(i.unitPrice || 0) * Number(i.quantity || 1), 0);
  const alreadyReturnedGross = items
    .filter((i) => i.returnStatus && i.returnStatus !== 'REJECTED')
    .reduce((sum, i) => sum + Number(i.grossRefundAmount ?? (Number(i.unitPrice || 0) * Number(i.returnQuantity || i.quantity || 1))), 0);
  const orderSubtotal = Number(order?.subtotal || 0);
  const retainedSubtotal = Math.max(0, orderSubtotal - alreadyReturnedGross - selectedGross);
  const minOrderVal = Number(order?.couponMinOrderValue || 0);
  const minCartBroken = minOrderVal > 0 && retainedSubtotal < minOrderVal;
  const alreadyDeductedCoupon = items
    .filter((i) => i.returnStatus && i.returnStatus !== 'REJECTED')
    .reduce((sum, i) => sum + Number(i.couponDeduction || 0), 0);

  let couponOnlyDeduction = 0;
  if (minCartBroken) {
    if (Number(order?.discountAmount || 0) > 0) {
      couponOnlyDeduction = Math.min(selectedGross, Math.max(0, Number(order.discountAmount) - alreadyDeductedCoupon));
    }
  } else if (order?.couponDiscountType === 'PERCENTAGE' && Number(order?.couponDiscountValue || 0) > 0) {
    couponOnlyDeduction = Number(((selectedGross * Number(order.couponDiscountValue)) / 100).toFixed(2));
  } else if (orderSubtotal > 0 && Number(order?.discountAmount || 0) > 0) {
    couponOnlyDeduction = Number(((Number(order.discountAmount) * selectedGross) / orderSubtotal).toFixed(2));
  }

  const loyaltyShare = orderSubtotal > 0 && Number(order?.loyaltyDiscountAmount || 0) > 0
    ? Number(((Number(order.loyaltyDiscountAmount) * selectedGross) / orderSubtotal).toFixed(2))
    : 0;
  const estimatedCouponShare = Number((couponOnlyDeduction + loyaltyShare).toFixed(2));
  const estimatedNetRefund = Math.max(0, Number((selectedGross - estimatedCouponShare).toFixed(2)));

  function toggleItem(id) {
    setSelectedItemIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
    );
  }

  async function handlePhotoUpload(fileList) {
    const files = Array.from(fileList || []);
    if (files.length === 0) return;
    setError('');
    setUploading(true);
    try {
      const urls = [];
      for (const file of files) {
        const formData = new FormData();
        formData.append('file', file);
        const res = await api.post('/orders/returns/upload-photo', formData);
        if (res?.url) urls.push(res.url);
      }
      setUploadedPhotos((prev) => [...prev, ...urls]);
    } catch (err) {
      setError(err.message || 'Failed to upload photo.');
    } finally {
      setUploading(false);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    if (selectedItemIds.length === 0) {
      setError('Please select at least one eligible item to return.');
      return;
    }
    if (!isSizeFit && uploadedPhotos.length === 0) {
      setError('Please upload at least one photo for this return reason.');
      return;
    }
    if (!policyAccepted) {
      setError('Please review and accept the 7-day Return Policy.');
      return;
    }

    setSubmitting(true);
    try {
      const fullReason = notes.trim() ? `${reason} — ${notes.trim()}` : reason;
      const photoJson = uploadedPhotos.length > 0 ? JSON.stringify(uploadedPhotos) : null;
      for (const itemId of selectedItemIds) {
        await api.post(`/orders/items/${itemId}/return`, {
          requestType,
          reason: fullReason,
          photoUrlsJson: photoJson,
          refundMethod: isCodOrder ? 'STORE_CREDIT' : refundMethod
        });
      }
      onSubmitted(order.orderNumber);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className={styles.backdrop} role="dialog" aria-modal="true" aria-labelledby="return-modal-title">
      <div className={styles.modal}>
        <div className={styles.header}>
          <h2 id="return-modal-title" style={{ margin: 0 }}>Request Return — #{order.orderNumber}</h2>
          <button type="button" className="btn btn-ghost" onClick={onClose} aria-label="Close return modal">✕</button>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Select Eligible Item(s)</label>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
              {items.map((item) => {
                const eligible = isItemEligible(item);
                const alreadyReturned = item.returnable && item.returnStatus && item.returnStatus !== 'REJECTED';
                return (
                <label
                  key={item.id}
                  style={{
                    display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem',
                    padding: '0.5rem 0.65rem', border: '1px solid var(--color-border)', borderRadius: 'var(--radius-sm)',
                    opacity: eligible ? 1 : 0.6
                  }}
                >
                  <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    <input
                      type="checkbox"
                      disabled={!eligible}
                      checked={selectedItemIds.includes(item.id)}
                      onChange={() => toggleItem(item.id)}
                    />
                    <span>
                      <strong>{item.productName}</strong> ({item.colour}, {item.size})
                      {!item.returnable && (
                        <small style={{ display: 'block', color: 'var(--color-danger)' }}>
                          Non-returnable (custom-stitched, fall/pico altered, or final sale)
                        </small>
                      )}
                      {alreadyReturned && (
                        <small style={{ display: 'block', color: 'var(--color-text-muted)' }}>
                          Return already {item.returnStatus.replaceAll('_', ' ').toLowerCase()}
                        </small>
                      )}
                    </span>
                  </span>
                  <span>₹{Number(item.unitPrice).toLocaleString('en-IN')}</span>
                </label>
                );
              })}
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
            <div className="form-group">
              <label>Request Type</label>
              <select className="select" value={requestType} onChange={(e) => setRequestType(e.target.value)}>
                <option value="RETURN">Return &amp; Refund</option>
                <option value="EXCHANGE">Exchange</option>
              </select>
            </div>
            <div className="form-group">
              <label>Return Reason</label>
              <select className="select" value={reason} onChange={(e) => setReason(e.target.value)}>
                {REASONS.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="return-refund-method">Refund Payment Method (Required)</label>
            <select
              id="return-refund-method"
              className="select"
              value={isCodOrder ? 'STORE_CREDIT' : refundMethod}
              disabled={isCodOrder}
              onChange={(e) => setRefundMethod(e.target.value)}
            >
              {!isCodOrder && (
                <option value="ORIGINAL_SOURCE">Bank (Original Payment Source)</option>
              )}
              <option value="STORE_CREDIT">Store Credit</option>
            </select>
            {isCodOrder && (
              <small style={{ display: 'block', marginTop: '0.25rem', color: 'var(--color-text-muted)' }}>
                Refunds for COD orders are issued as Store Credit.
              </small>
            )}
          </div>

          <div className="form-group">
            <label>Additional Notes (optional)</label>
            <textarea className="textarea" rows={2} value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Describe the issue..." />
          </div>

          <div className="form-group">
            <label htmlFor="return-photo-upload">
              Upload Photos {isSizeFit ? '(Optional for Size / Fit issue)' : '(Required)'}
            </label>
            <input
              id="return-photo-upload"
              type="file"
              accept="image/*"
              multiple
              disabled={uploading}
              onChange={(e) => handlePhotoUpload(e.target.files)}
            />
            {uploading && <small style={{ color: 'var(--color-text-muted)' }}>Uploading photo(s)...</small>}
            {uploadedPhotos.length > 0 && (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginTop: '0.5rem' }}>
                {uploadedPhotos.map((url, idx) => (
                  <div key={idx} style={{ position: 'relative' }}>
                    <img
                      src={url}
                      alt={`Return upload ${idx + 1}`}
                      style={{ width: 52, height: 64, objectFit: 'cover', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-border)' }}
                    />
                    <button
                      type="button"
                      aria-label="Remove uploaded photo"
                      onClick={() => setUploadedPhotos((prev) => prev.filter((_, i) => i !== idx))}
                      style={{
                        position: 'absolute', top: -6, right: -6, width: 18, height: 18,
                        borderRadius: '50%', border: 'none', background: 'var(--color-danger)',
                        color: '#fff', fontSize: '0.68rem', cursor: 'pointer', lineHeight: 1
                      }}
                    >
                      ×
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div style={{ background: 'var(--color-surface-alt)', padding: '0.75rem', borderRadius: 'var(--radius-md)', marginBottom: '1rem', fontSize: '0.85rem' }}>
            <label style={{ display: 'flex', gap: '0.5rem', alignItems: 'flex-start' }}>
              <input type="checkbox" checked={policyAccepted} onChange={(e) => setPolicyAccepted(e.target.checked)} />
              <span>
                I confirm the item is unused with original tags intact and accept the{' '}
                <button
                  type="button"
                  style={{ background: 'none', border: 'none', padding: 0, color: 'var(--color-primary)', textDecoration: 'underline', cursor: 'pointer', fontSize: 'inherit' }}
                  onClick={() => setShowPolicySummary((s) => !s)}
                >
                  7-Day Return Policy
                </button>{' '}
                (<Link to="/page/return-policy" style={{ color: 'var(--color-primary)', textDecoration: 'underline' }}>full page</Link>).
              </span>
            </label>
            {showPolicySummary && (
              <p style={{ margin: '0.5rem 0 0', color: 'var(--color-text-muted)' }}>
                Returns are accepted within 7 days of delivery for unused items with tags intact. Custom-stitched/altered or final-sale items are non-returnable. Refunds issue within 5 working days after inspection.
              </p>
            )}
          </div>

          {isBogoOrder && (
            <div className="alert alert-error" style={{ marginBottom: '0.85rem' }}>
              Buy One Get One (BOGO) offers are final sale; return and refund requests are void by default.
            </div>
          )}

          {selectedItems.length > 0 && !isBogoOrder && (
            <div style={{ padding: '0.65rem 0.85rem', borderRadius: 'var(--radius-sm)', background: '#faf7f2', border: '1px solid var(--color-border)', marginBottom: '0.85rem', fontSize: '0.86rem' }}>
              <div><strong>Estimated Refund Amount: ₹{estimatedNetRefund.toLocaleString('en-IN')}</strong></div>
              {minCartBroken && couponOnlyDeduction > 0 ? (
                <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                  Coupon {order.couponCode || ''} (₹{couponOnlyDeduction.toLocaleString('en-IN')}) deducted because retained cart ₹{retainedSubtotal.toLocaleString('en-IN')} is below ₹{minOrderVal.toLocaleString('en-IN')} minimum.
                </div>
              ) : estimatedCouponShare > 0 ? (
                <div style={{ fontSize: '0.78rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                  Returned Items: ₹{selectedGross.toLocaleString('en-IN')} − Coupon/Discount Share{order.couponCode ? ` (${order.couponCode})` : ''}: ₹{estimatedCouponShare.toLocaleString('en-IN')} = Refund: ₹{estimatedNetRefund.toLocaleString('en-IN')}
                </div>
              ) : null}
            </div>
          )}

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={submitting || uploading || eligibleItems.length === 0}>
              {submitting ? 'Submitting...' : 'Submit Return Request'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
