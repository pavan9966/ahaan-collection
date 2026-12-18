import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function SupportPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [name, setName] = useState(user?.name || '');
  const [email, setEmail] = useState(user?.email || '');
  const [phone, setPhone] = useState(user?.phone || '');
  const [orderNumber, setOrderNumber] = useState('');
  const [subject, setSubject] = useState('');
  const [message, setMessage] = useState('');
  const [ticket, setTicket] = useState(null);
  const [myTickets, setMyTickets] = useState([]);
  const [lookupNumber, setLookupNumber] = useState('');
  const [lookupResult, setLookupResult] = useState(null);
  const [err, setErr] = useState('');

  useEffect(() => {
    if (user) {
      api.get('/support/tickets/my').then(setMyTickets).catch(() => {});
    }
  }, [user]);

  async function handleSubmit(e) {
    e.preventDefault();
    setErr('');
    try {
      const res = await api.post('/support/tickets', { name, email, phone, orderNumber, subject, message });
      setTicket(res);
      setMyTickets((prev) => [res, ...prev]);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleLookup(e) {
    e.preventDefault();
    setErr('');
    try {
      const res = await api.get(`/support/tickets/${encodeURIComponent(lookupNumber.trim())}`);
      setLookupResult(res);
    } catch (error) {
      setLookupResult(null);
      setErr(error.message);
    }
  }

  function handleBack() {
    if (window.history.length > 1) {
      navigate(-1);
    } else {
      navigate(user ? '/profile' : '/');
    }
  }

  return (
    <main className="container" style={{ maxWidth: '680px', marginTop: '2rem' }}>
      <div style={{ marginBottom: '1rem' }}>
        <button type="button" className="btn btn-ghost" onClick={handleBack} aria-label="Go back">
          ← Back
        </button>
      </div>
      <h1>Customer Support &amp; Order Help</h1>
      <p style={{ color: 'var(--color-text-muted)' }}>
        Call us at <strong>+91-80-4123-5678</strong>, email <strong>care@ahaancollection.com</strong>, or{' '}
        <a href="https://wa.me/919845012345" target="_blank" rel="noreferrer" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>chat on WhatsApp</a>.
      </p>

      {ticket && (
        <div className="alert alert-success">
          Support Ticket <strong>{ticket.ticketNumber}</strong> created! Status: {ticket.status}.
        </div>
      )}
      {err && <div className="alert alert-error">{err}</div>}

      <form onSubmit={handleSubmit} className="card" style={{ padding: '1.5rem' }}>
        <div className="form-group"><label>Your Name</label><input className="input" value={name} onChange={(e) => setName(e.target.value)} required /></div>
        <div className="form-group"><label>Email</label><input type="email" className="input" value={email} onChange={(e) => setEmail(e.target.value)} required /></div>
        <div className="form-group"><label>Order Number (optional)</label><input className="input" value={orderNumber} onChange={(e) => setOrderNumber(e.target.value)} placeholder="AHN-..." /></div>
        <div className="form-group"><label>Subject</label><input className="input" value={subject} onChange={(e) => setSubject(e.target.value)} required /></div>
        <div className="form-group"><label>Message</label><textarea className="textarea" rows={4} value={message} onChange={(e) => setMessage(e.target.value)} required /></div>
        <button type="submit" className="btn btn-primary">Raise Support Ticket</button>
      </form>

      <section style={{ marginTop: '2rem' }}>
        <h2>Track a Support Ticket</h2>
        <form onSubmit={handleLookup} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
          <input className="input" placeholder="Enter Ticket # (e.g. TKT-...)" value={lookupNumber} onChange={(e) => setLookupNumber(e.target.value)} required />
          <button type="submit" className="btn btn-outline">Check Status</button>
        </form>
        {lookupResult && (
          <div className="card" style={{ padding: '1rem', marginBottom: '1rem' }}>
            <strong>{lookupResult.ticketNumber}</strong> — <span className="badge">{lookupResult.status}</span>
            <p style={{ margin: '0.35rem 0 0' }}>{lookupResult.subject}: {lookupResult.message}</p>
            {lookupResult.adminReply && <p style={{ margin: '0.35rem 0 0', color: 'var(--color-primary)' }}><strong>Reply:</strong> {lookupResult.adminReply}</p>}
          </div>
        )}

        {user && myTickets.length > 0 && (
          <div>
            <h3>My Tickets ({myTickets.length})</h3>
            {myTickets.map((t) => (
              <div key={t.id} className="card" style={{ padding: '0.9rem', marginBottom: '0.65rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <strong>{t.ticketNumber} — {t.subject}</strong>
                  <span className="badge">{t.status}</span>
                </div>
                <p style={{ margin: '0.25rem 0 0', fontSize: '0.88rem', color: 'var(--color-text-muted)' }}>{t.message}</p>
              </div>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}
