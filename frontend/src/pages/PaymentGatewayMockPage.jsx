import React, { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import { useCart } from '../context/CartContext';

export default function PaymentGatewayMockPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const { refreshCart } = useCart();
  const orderNumber = params.get('orderNumber');
  const ref = params.get('ref');
  const method = params.get('method');
  const amount = params.get('amount');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null); // { success: boolean, message: string }
  const [error, setError] = useState('');

  async function complete(success) {
    setLoading(true);
    setError('');
    try {
      await api.post('/checkout/payment-callback', {
        orderNumber,
        gatewayReference: ref,
        success,
        failureReason: success ? null : 'User cancelled or bank declined'
      });
      await refreshCart();
      setResult({
        success,
        message: success
          ? `Payment Successful! Order #${orderNumber} is now confirmed.`
          : `Payment Failed for Order #${orderNumber}. No amount was captured—please try another payment method.`
      });
    } catch (err) {
      setError(err.message || 'Unable to process payment callback.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="container" style={{ maxWidth: '540px', marginTop: '3rem' }}>
      <div className="card" style={{ padding: '2rem', textAlign: 'center' }}>
        <span className="badge">PCI DSS Hosted Payment Gateway</span>
        <h1 style={{ marginTop: '0.75rem' }}>Complete {method} Payment</h1>
        <p style={{ color: 'var(--color-text-muted)' }}>
          Order <strong>{orderNumber}</strong> · Ref: {ref}
        </p>
        <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--color-primary)', margin: '1rem 0' }}>
          ₹{Number(amount || 0).toLocaleString('en-IN')}
        </div>

        {error && <div className="alert alert-error">{error}</div>}
        {result && (
          <div className={`alert ${result.success ? 'alert-success' : 'alert-error'}`}>
            {result.message}
          </div>
        )}

        {!result ? (
          <>
            <p style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
              Card and UPI credentials are processed directly by the hosted gateway and never stored on Ahaan Collection servers.
            </p>
            <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'center', flexWrap: 'wrap', marginTop: '1.5rem' }}>
              <button type="button" className="btn btn-primary" disabled={loading} onClick={() => complete(true)}>
                {loading ? 'Processing...' : 'Simulate Payment Success'}
              </button>
              <button type="button" className="btn btn-outline" disabled={loading} onClick={() => complete(false)}>
                Simulate Failure
              </button>
            </div>
            <div style={{ marginTop: '1rem' }}>
              <button type="button" className="btn btn-ghost" onClick={() => navigate('/checkout')}>
                ← Change Payment Method / Back to Checkout
              </button>
            </div>
          </>
        ) : (
          <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'center', flexWrap: 'wrap', marginTop: '1.25rem' }}>
            {result.success ? (
              <button type="button" className="btn btn-primary" onClick={() => navigate(`/track-order?orderNumber=${orderNumber}`)}>
                Track Order
              </button>
            ) : (
              <button type="button" className="btn btn-primary" onClick={() => navigate('/shop')}>
                Return to Shop
              </button>
            )}
            <button type="button" className="btn btn-outline" onClick={() => navigate('/profile?section=orders')}>
              View Order History
            </button>
          </div>
        )}
      </div>
    </main>
  );
}
