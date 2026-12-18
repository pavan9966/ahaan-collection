import React, { useState } from 'react';
import styles from './RazorpayDummyModal.module.css';

const METHODS = [
  { id: 'UPI', label: 'UPI' },
  { id: 'CARD', label: 'Card' },
  { id: 'NET_BANKING', label: 'Netbanking' },
  { id: 'WALLET', label: 'Wallet' }
];

export default function RazorpayDummyModal({
  razorpayOrder,
  initialMethod = 'UPI',
  loading = false,
  onVerify,
  onCancel
}) {
  const [selectedTab, setSelectedTab] = useState(
    METHODS.some((m) => m.id === initialMethod) ? initialMethod : 'UPI'
  );

  if (!razorpayOrder) return null;

  const amountInr = Number(razorpayOrder.amountInr ?? (razorpayOrder.amount || 0) / 100);

  return (
    <div className={styles.backdrop} role="dialog" aria-modal="true" aria-labelledby="rzp-modal-title">
      <div className={styles.modal}>
        <div className={styles.header}>
          <div>
            <h2 id="rzp-modal-title" className={styles.brandName}>Ahaan Collection</h2>
            <span className={styles.modeBadge}>Razorpay Test Checkout (Dummy Mode)</span>
          </div>
          <div className={styles.amountBox}>
            <div className={styles.amountLabel}>Payable</div>
            <div className={styles.amountValue}>₹{amountInr.toLocaleString('en-IN')}</div>
          </div>
        </div>

        <div className={styles.body}>
          <div className={styles.orderMeta}>
            <span><strong>Order #:</strong> {razorpayOrder.appOrderNumber}</span>
            <span><strong>Razorpay Order ID:</strong> <code>{razorpayOrder.orderId}</code></span>
            <span><strong>Key ID:</strong> <code>{razorpayOrder.keyId}</code></span>
          </div>

          <div className={styles.methodTabs} role="tablist" aria-label="Razorpay payment methods">
            {METHODS.map((m) => (
              <button
                key={m.id}
                type="button"
                role="tab"
                aria-selected={selectedTab === m.id}
                className={`${styles.methodTab} ${selectedTab === m.id ? styles.methodTabActive : ''}`}
                onClick={() => setSelectedTab(m.id)}
              >
                {m.label}
              </button>
            ))}
          </div>

          <p style={{ margin: '0 0 0.75rem', fontSize: '0.82rem', color: '#475569' }}>
            Dummy payment token <code>{razorpayOrder.dummyPaymentId}</code> with server-verified HMAC-SHA256 signature will be submitted.
          </p>

          <div className={styles.actions}>
            <button
              type="button"
              className={styles.payBtn}
              disabled={loading}
              onClick={() => onVerify({
                orderId: razorpayOrder.appOrderNumber,
                razorpay_order_id: razorpayOrder.orderId,
                razorpay_payment_id: razorpayOrder.dummyPaymentId,
                razorpay_signature: razorpayOrder.dummySignature,
                simulateFailure: false
              })}
            >
              {loading ? 'Verifying Payment...' : `Pay ₹${amountInr.toLocaleString('en-IN')} (Simulate Success)`}
            </button>

            <button
              type="button"
              className="btn btn-outline"
              style={{ color: 'var(--color-danger)', borderColor: 'var(--color-danger)' }}
              disabled={loading}
              onClick={() => onVerify({
                orderId: razorpayOrder.appOrderNumber,
                razorpay_order_id: razorpayOrder.orderId,
                razorpay_payment_id: razorpayOrder.dummyPaymentId,
                razorpay_signature: 'invalid_dummy_signature',
                simulateFailure: true
              })}
            >
              Simulate Failure
            </button>

            <button
              type="button"
              className="btn btn-ghost"
              disabled={loading}
              onClick={onCancel}
            >
              ← Close / Change Payment Method
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
