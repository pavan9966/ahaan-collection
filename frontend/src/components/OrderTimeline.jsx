import React from 'react';
import styles from './OrderTimeline.module.css';

const STEPS = ['PLACED', 'CONFIRMED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED'];

export function formatReturnStatusLabel(returnStatus) {
  switch (returnStatus) {
    case 'PENDING':
    case 'REQUESTED':
      return 'Pending';
    case 'APPROVED':
      return 'Approved';
    case 'APPROVED_REFUNDED_TO_SOURCE':
      return 'Approved - Refunded to Source';
    case 'APPROVED_REFUNDED_TO_STORE_CREDIT':
      return 'Approved - Refunded to Store Credit';
    case 'REJECTED':
      return 'Rejected';
    default:
      return returnStatus ? returnStatus.replaceAll('_', ' ') : '';
  }
}

export default function OrderTimeline({ status, returnStatus }) {
  if (['CANCELLED', 'PAYMENT_FAILED', 'RETURN_REQUESTED', 'RETURNED_APPROVED', 'RETURNED', 'REFUNDED'].includes(status)) {
    const label = returnStatus
      ? `Return Status: ${formatReturnStatusLabel(returnStatus)}`
      : status === 'RETURN_REQUESTED'
        ? 'Return Status: Pending'
        : status === 'RETURNED_APPROVED'
          ? 'Return Status: Approved'
          : `Status: ${status.replaceAll('_', ' ')}`;
    return (
      <div className={styles.timeline}>
        <div className={`${styles.step} ${styles.cancelled}`}>
          {label}
        </div>
      </div>
    );
  }

  const activeIdx = STEPS.indexOf(status);

  return (
    <div className={styles.timeline} aria-label="Order Status Timeline">
      {STEPS.map((s, idx) => (
        <div key={s} className={`${styles.step} ${idx <= activeIdx ? styles.done : ''}`}>
          {s.replaceAll('_', ' ')}
        </div>
      ))}
    </div>
  );
}
