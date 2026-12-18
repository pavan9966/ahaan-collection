import React from 'react';

export default function ReturnPolicySection() {
  return (
    <div className="card" style={{ padding: '1.5rem' }}>
      <h2 style={{ marginTop: 0 }}>Ahaan Collection Return &amp; Exchange Policy</h2>
      <p style={{ color: 'var(--color-text-muted)', marginTop: 0 }}>
        We want you to love every weave and silhouette you order from Ahaan Collection.
      </p>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem', fontSize: '0.93rem', lineHeight: 1.6 }}>
        <div>
          <strong>1. 7-Day Return Window from Delivery</strong>
          <p style={{ margin: '0.25rem 0 0' }}>
            You may request a return or exchange within <strong>7 days from the date your order is delivered</strong>.
            After 7 days from delivery, the return option is closed.
          </p>
        </div>

        <div>
          <strong>2. Eligible Items &amp; Condition</strong>
          <p style={{ margin: '0.25rem 0 0' }}>
            Items must be unused, unworn, unwashed, and returned with all original tags, folds, and packaging intact.
          </p>
        </div>

        <div>
          <strong>3. Non-Returnable Items</strong>
          <p style={{ margin: '0.25rem 0 0' }}>
            Custom-stitched blouses or dresses, sarees with Fall &amp; Pico finishing applied, used items, and products marked as Final Sale are non-returnable.
          </p>
        </div>

        <div>
          <strong>4. Inspection &amp; Refund Timeline</strong>
          <p style={{ margin: '0.25rem 0 0' }}>
            Once the returned item passes quality inspection, refunds are processed to your <strong>original payment method</strong> (or <strong>store credit</strong>) within <strong>5 working days</strong>.
          </p>
        </div>
      </div>
    </div>
  );
}
