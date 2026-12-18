import React, { useState } from 'react';
import styles from './Modal.module.css';

export default function CustomStitchingModal({ open, onClose, onSave, initialNotes = '' }) {
  const [bust, setBust] = useState('36');
  const [waist, setWaist] = useState('30');
  const [hip, setHip] = useState('38');
  const [length, setLength] = useState('14.5');
  const [sleeve, setSleeve] = useState('9');
  const [extra, setExtra] = useState(initialNotes);

  if (!open) return null;

  function handleSubmit(e) {
    e.preventDefault();
    const summary = `Bust: ${bust}", Waist: ${waist}", Hip: ${hip}", Length: ${length}", Sleeve: ${sleeve}"${extra ? ' | ' + extra : ''}`;
    onSave(summary);
    onClose();
  }

  return (
    <div className={styles.backdrop} role="dialog" aria-modal="true" aria-labelledby="stitching-title">
      <div className={styles.modal}>
        <div className={styles.header}>
          <h2 id="stitching-title" style={{ margin: 0 }}>Custom Blouse / Dress Stitching (+₹799)</h2>
          <button type="button" className="btn btn-ghost" onClick={onClose}>✕</button>
        </div>
        <div className="alert alert-error" style={{ background: '#fff7ed', color: 'var(--color-warning)', borderColor: '#fed7aa' }}>
          Custom-stitched orders require 6 additional days for tailoring and are non-returnable.
        </div>
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
            <div className="form-group">
              <label>Bust (inches)</label>
              <input className="input" value={bust} onChange={(e) => setBust(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Waist (inches)</label>
              <input className="input" value={waist} onChange={(e) => setWaist(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Hip (inches)</label>
              <input className="input" value={hip} onChange={(e) => setHip(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Blouse / Dress Length (in)</label>
              <input className="input" value={length} onChange={(e) => setLength(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Sleeve Length (in)</label>
              <input className="input" value={sleeve} onChange={(e) => setSleeve(e.target.value)} required />
            </div>
          </div>
          <div className="form-group">
            <label>Neckline / Back Hook / Fit Notes</label>
            <textarea className="textarea" rows={2} value={extra} onChange={(e) => setExtra(e.target.value)} placeholder="e.g. Boat neck front, deep U back with dori" />
          </div>
          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary">Save Measurements</button>
          </div>
        </form>
      </div>
    </div>
  );
}
