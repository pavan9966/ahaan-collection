import React, { useState } from 'react';

export default function CookieConsent() {
  const [accepted, setAccepted] = useState(() => localStorage.getItem('ahaan_cookie_consent') === 'true');
  if (accepted) return null;

  return (
    <div
      role="region"
      aria-label="Cookie consent"
      style={{
        position: 'fixed', bottom: '1rem', left: '1rem', right: '1rem', maxWidth: '520px',
        background: 'var(--color-text)', color: '#fff', padding: '1rem 1.25rem',
        borderRadius: 'var(--radius-lg)', boxShadow: 'var(--shadow-lg)', zIndex: 80,
        display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '1rem'
      }}
    >
      <p style={{ margin: 0, fontSize: '0.85rem' }}>
        We use cookies for your shopping bag, preferences, and analytics. See our <a href="/page/privacy-policy" style={{ textDecoration: 'underline' }}>Privacy Policy</a>.
      </p>
      <button
        type="button"
        className="btn btn-primary"
        style={{ whiteSpace: 'nowrap' }}
        onClick={() => { localStorage.setItem('ahaan_cookie_consent', 'true'); setAccepted(true); }}
      >
        Accept
      </button>
    </div>
  );
}
