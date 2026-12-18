import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../services/api';
import OrderTimeline from '../components/OrderTimeline';

export default function TrackOrderPage() {
  const [params] = useSearchParams();
  const [orderNumber, setOrderNumber] = useState(params.get('orderNumber') || '');
  const [data, setData] = useState(null);
  const [err, setErr] = useState('');

  useEffect(() => {
    const initial = params.get('orderNumber');
    if (initial) fetchOrder(initial);
  }, [params]);

  async function fetchOrder(num) {
    setErr('');
    try {
      const res = await api.get(`/orders/track/${encodeURIComponent(num.trim())}`);
      setData(res);
    } catch (error) {
      setErr(error.message);
      setData(null);
    }
  }

  return (
    <main className="container" style={{ maxWidth: '720px', marginTop: '2rem' }}>
      <h1>Track Your Order</h1>
      <form onSubmit={(e) => { e.preventDefault(); fetchOrder(orderNumber); }} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
        <input className="input" placeholder="Enter Order Number (e.g. AHN-...)" value={orderNumber} onChange={(e) => setOrderNumber(e.target.value)} required />
        <button type="submit" className="btn btn-primary">Track</button>
      </form>

      {err && <div className="alert alert-error">{err}</div>}
      {data?.order && (
        <div className="card" style={{ padding: '1.5rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap' }}>
            <h2 style={{ margin: 0 }}>Order #{data.order.orderNumber}</h2>
            <span className="badge">{data.order.paymentStatus}</span>
          </div>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.9rem' }}>
            Est. Delivery: {data.order.estimatedDeliveryDate} · Total: ₹{Number(data.order.totalAmount).toLocaleString('en-IN')}
          </p>
          <OrderTimeline status={data.order.status} />
          {data.shipment && (
            <div style={{ marginTop: '1rem', padding: '0.75rem', background: 'var(--color-surface-alt)', borderRadius: 'var(--radius-md)' }}>
              <strong>Courier:</strong> {data.shipment.courierName} · Tracking: <strong>{data.shipment.trackingNumber}</strong>
              {data.shipment.trackingUrl && (
                <div><a href={data.shipment.trackingUrl} target="_blank" rel="noreferrer" style={{ color: 'var(--color-primary)', textDecoration: 'underline' }}>Open Live Courier Tracking →</a></div>
              )}
            </div>
          )}
        </div>
      )}
    </main>
  );
}
