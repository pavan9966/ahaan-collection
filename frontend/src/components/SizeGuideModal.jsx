import React from 'react';
import styles from './Modal.module.css';

export default function SizeGuideModal({ open, onClose }) {
  if (!open) return null;

  return (
    <div className={styles.backdrop} role="dialog" aria-modal="true" aria-labelledby="size-guide-title">
      <div className={styles.modal}>
        <div className={styles.header}>
          <h2 id="size-guide-title" style={{ margin: 0 }}>Dress &amp; Blouse Size Guide (Inches)</h2>
          <button type="button" className="btn btn-ghost" onClick={onClose}>✕</button>
        </div>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>Size</th>
              <th>Bust</th>
              <th>Waist</th>
              <th>Hip</th>
              <th>Shoulder</th>
            </tr>
          </thead>
          <tbody>
            <tr><td>S (36)</td><td>36"</td><td>30"</td><td>38"</td><td>14.5"</td></tr>
            <tr><td>M (38)</td><td>38"</td><td>32"</td><td>40"</td><td>15.0"</td></tr>
            <tr><td>L (40)</td><td>40"</td><td>34"</td><td>42"</td><td>15.5"</td></tr>
            <tr><td>XL (42)</td><td>42"</td><td>36"</td><td>44"</td><td>16.0"</td></tr>
            <tr><td>XXL (44)</td><td>44"</td><td>38"</td><td>46"</td><td>16.5"</td></tr>
          </tbody>
        </table>
        <p style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)', marginTop: '1rem' }}>
          For custom blouse or dress stitching, select &ldquo;Custom Stitching&rdquo; on the product page to enter exact measurements.
        </p>
      </div>
    </div>
  );
}
