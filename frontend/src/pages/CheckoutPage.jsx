import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import CheckoutItemSummary from '../components/CheckoutItemSummary';
import RazorpayDummyModal from '../components/RazorpayDummyModal';
import AdminCustomerBlockedNotice from '../components/AdminCustomerBlockedNotice';

function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) {
      resolve(true);
      return;
    }
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.onload = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
}

export default function CheckoutPage() {
  const { user } = useAuth();
  const { cart, refreshCart, applyCoupon, updateQuantity, removeItem, appliedCoupon, couponNotice, setCouponNotice } = useCart();
  const navigate = useNavigate();

  const [savedAddresses, setSavedAddresses] = useState([]);
  const [guestEmail, setGuestEmail] = useState(user?.email || '');
  const [guestPhone, setGuestPhone] = useState(user?.phone || '');
  const [name, setName] = useState(user?.name || '');
  const [line1, setLine1] = useState('');
  const [city, setCity] = useState('');
  const [stateName, setStateName] = useState('');
  const [pincode, setPincode] = useState('');
  const [billingSame, setBillingSame] = useState(true);
  const [billingText, setBillingText] = useState('');
  const [deliveryPref, setDeliveryPref] = useState('STANDARD');
  const [giftWrap, setGiftWrap] = useState(false);
  const [giftMessage, setGiftMessage] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [couponInput, setCouponInput] = useState(() => cart?.couponCode || appliedCoupon?.code || '');
  const [couponDirty, setCouponDirty] = useState(false);
  const [useLoyaltyPoints, setUseLoyaltyPoints] = useState(false);
  const [useStoreCredit, setUseStoreCredit] = useState(false);
  const [idempotencyKey, setIdempotencyKey] = useState(() => `idem-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`);
  const [preview, setPreview] = useState(cart);
  const [submitting, setSubmitting] = useState(false);
  const [verifying, setVerifying] = useState(false);
  const [razorpayOrder, setRazorpayOrder] = useState(null);
  const [paymentResult, setPaymentResult] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    const activeCode = preview?.couponCode || cart?.couponCode || '';
    if (!couponDirty) {
      setCouponInput(activeCode);
    }
  }, [preview?.couponCode, cart?.couponCode, couponDirty]);

  useEffect(() => {
    if (!user || user.role !== 'CUSTOMER') return;
    const params = new URLSearchParams({
      pincode: pincode || '',
      paymentMethod,
      deliveryPreference: deliveryPref,
      giftWrap: String(giftWrap),
      useLoyaltyPoints: String(useLoyaltyPoints),
      useStoreCredit: String(useStoreCredit)
    });
    api.get(`/checkout/preview?${params.toString()}`)
      .then(setPreview)
      .catch(() => setPreview(cart));
  }, [user, pincode, paymentMethod, deliveryPref, giftWrap, useLoyaltyPoints, useStoreCredit, cart]);

  useEffect(() => {
    if (!user) {
      navigate('/login?redirect=/checkout', { replace: true });
      return;
    }
    api.get('/user/addresses').then((list) => {
        setSavedAddresses(list || []);
        const def = (list || []).find((a) => a.isDefault || a.default) || list?.[0];
        if (def) {
          setName(def.name);
          setGuestPhone(def.phone);
          setLine1(def.line1);
          setCity(def.city);
          setStateName(def.state);
          setPincode(def.pincode);
        }
      }).catch(() => {});
  }, [user, navigate]);

  async function handleVerifyRazorpay(verifyPayload) {
    setVerifying(true);
    setError('');
    try {
      const verifyRes = await api.post('/payments/razorpay/verify', verifyPayload);
      setRazorpayOrder(null);
      await refreshCart();
      setPaymentResult(verifyRes);
      if (!verifyRes.success) {
        setIdempotencyKey(`idem-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`);
      }
    } catch (err) {
      setError(err.message || 'Unable to verify Razorpay payment.');
    } finally {
      setVerifying(false);
    }
  }

  async function handlePlaceOrder(e) {
    e.preventDefault();
    setError('');
    setPaymentResult(null);
    setSubmitting(true);
    try {
      const shippingStr = `${name}, ${line1}, ${city}, ${stateName} - ${pincode} (Ph: ${guestPhone})`;
      const billingStr = billingSame ? shippingStr : billingText;
      const res = await api.post('/checkout', {
        guestEmail,
        guestPhone,
        shippingAddressJson: shippingStr,
        billingAddressJson: billingStr,
        pincode,
        deliveryPreference: deliveryPref,
        giftWrap,
        giftMessage,
        paymentMethod,
        idempotencyKey,
        useLoyaltyPoints,
        useStoreCredit
      });

      if (!res.paymentRequired) {
        await refreshCart();
        navigate(`/track-order?orderNumber=${res.order.orderNumber}`);
        return;
      }

      const rpOrder = await api.post('/payments/razorpay/create-order', {
        orderNumber: res.order.orderNumber
      });

      if (rpOrder.mode === 'dummy') {
        setRazorpayOrder(rpOrder);
        return;
      }

      const loaded = await loadRazorpayScript();
      if (!loaded) {
        throw new Error('Failed to load Razorpay Checkout SDK.');
      }

      const options = {
        key: rpOrder.keyId,
        amount: rpOrder.amount,
        currency: rpOrder.currency || 'INR',
        name: 'Ahaan Collection',
        description: `Order #${rpOrder.appOrderNumber}`,
        order_id: rpOrder.orderId,
        prefill: { name, email: guestEmail, contact: guestPhone },
        theme: { color: '#7a1c2e' },
        handler: async (response) => {
          await handleVerifyRazorpay({
            orderId: rpOrder.appOrderNumber,
            razorpay_order_id: response.razorpay_order_id,
            razorpay_payment_id: response.razorpay_payment_id,
            razorpay_signature: response.razorpay_signature,
            simulateFailure: false
          });
        },
        modal: {
          ondismiss: () => {
            setError('Razorpay checkout was closed. Your bag items are preserved—you can retry or change your payment method.');
          }
        }
      };

      const rzp = new window.Razorpay(options);
      rzp.on('payment.failed', async () => {
        await handleVerifyRazorpay({
          orderId: rpOrder.appOrderNumber,
          razorpay_order_id: rpOrder.orderId,
          razorpay_payment_id: '',
          razorpay_signature: '',
          simulateFailure: true
        });
      });
      rzp.open();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  if (!user) {
    return null;
  }

  if (user.role !== 'CUSTOMER') {
    return <AdminCustomerBlockedNotice title="Checkout Restricted" />;
  }

  return (
    <main className="container" style={{ marginTop: '2rem', maxWidth: '920px' }}>
      <h1>Checkout</h1>
      {error && <div className="alert alert-error">{error}</div>}
      {paymentResult && (
        <div className={`card`} style={{ padding: '1.5rem', marginBottom: '1.5rem' }}>
          <div className={`alert ${paymentResult.success ? 'alert-success' : 'alert-error'}`} style={{ marginBottom: '1rem' }}>
            {paymentResult.message}
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
            {paymentResult.success ? (
              <button type="button" className="btn btn-primary" onClick={() => navigate(`/track-order?orderNumber=${paymentResult.orderNumber}`)}>
                Track Order
              </button>
            ) : (
              <button type="button" className="btn btn-primary" onClick={() => setPaymentResult(null)}>
                Retry / Change Payment Method
              </button>
            )}
            <button type="button" className="btn btn-outline" onClick={() => navigate('/profile?section=orders')}>
              View Order History
            </button>
          </div>
        </div>
      )}

      {!paymentResult?.success && (
      <form onSubmit={handlePlaceOrder} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(min(280px, 100%), 1fr))', gap: '1.5rem' }}>
        <div className="card" style={{ padding: '1.25rem', minWidth: 0 }}>
          <h2>1. Contact &amp; Shipping Address</h2>
          {savedAddresses.length > 0 && (
            <div className="form-group">
              <label>Use Saved Address</label>
              <select
                className="select"
                onChange={(e) => {
                  const found = savedAddresses.find((a) => String(a.id) === e.target.value);
                  if (found) {
                    setName(found.name); setGuestPhone(found.phone); setLine1(found.line1);
                    setCity(found.city); setStateName(found.state); setPincode(found.pincode);
                  }
                }}
              >
                {savedAddresses.map((a) => (
                  <option key={a.id} value={a.id}>{a.name} — {a.line1}, {a.city} ({a.pincode})</option>
                ))}
              </select>
            </div>
          )}

          <div className="form-group">
            <label>Full Name</label>
            <input className="input" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Email (for GST Invoice &amp; Tracking)</label>
            <input type="email" className="input" value={guestEmail} onChange={(e) => setGuestEmail(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Mobile Number (10 digits)</label>
            <input className="input" maxLength={10} pattern="[0-9]{10}" value={guestPhone} onChange={(e) => setGuestPhone(e.target.value.replace(/\D/g, '').slice(0, 10))} required />
          </div>
          <div className="form-group">
            <label>Address Line 1 &amp; 2</label>
            <input className="input" value={line1} onChange={(e) => setLine1(e.target.value)} required />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(min(130px, 100%), 1fr))', gap: '0.75rem' }}>
            <div className="form-group">
              <label>City</label>
              <input className="input" value={city} onChange={(e) => setCity(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>State</label>
              <input className="input" value={stateName} onChange={(e) => setStateName(e.target.value)} required />
            </div>
          </div>
          <div className="form-group">
            <label>Pincode</label>
            <input className="input" value={pincode} onChange={(e) => setPincode(e.target.value)} maxLength={6} required />
          </div>

          <label style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.75rem' }}>
            <input type="checkbox" checked={billingSame} onChange={(e) => setBillingSame(e.target.checked)} />
            Billing address same as shipping address
          </label>
          {!billingSame && (
            <div className="form-group">
              <label>Billing Address</label>
              <textarea className="textarea" value={billingText} onChange={(e) => setBillingText(e.target.value)} required />
            </div>
          )}
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          <CheckoutItemSummary
            preview={preview}
            giftWrap={giftWrap}
            giftMessage={giftMessage}
            onUpdateQuantity={async (itemId, nextQty) => {
              setError('');
              try {
                await updateQuantity(itemId, nextQty);
              } catch (err) {
                setError(err.message);
              }
            }}
            onRemoveItem={removeItem}
          />

          <div className="card" style={{ padding: '1.5rem' }}>
            <h2>2. Delivery, Gift &amp; Payment</h2>
            <div className="form-group">
              <label>Delivery Preference</label>
              <select className="select" value={deliveryPref} onChange={(e) => setDeliveryPref(e.target.value)}>
                <option value="STANDARD">Standard Delivery (2–5 Days)</option>
                <option value="EXPRESS">Express Priority (+₹200)</option>
              </select>
            </div>

            <div className="form-group">
              <label>Promo / Coupon Code</label>
              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', alignItems: 'center' }}>
                <input
                  className="input"
                  style={{ flex: '1 1 200px', minWidth: 0 }}
                  placeholder="Enter coupon code"
                  value={couponInput}
                  onChange={(e) => {
                    setCouponDirty(true);
                    setCouponInput(e.target.value);
                  }}
                />
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={async () => {
                    setError('');
                    setCouponNotice('');
                    try {
                      const updated = await applyCoupon(couponInput);
                      setCouponDirty(false);
                      setCouponInput(updated?.couponCode || couponInput.trim().toUpperCase());
                    } catch (err) {
                      setError(err.message);
                    }
                  }}
                >
                  Apply
                </button>
                {(preview?.couponCode || cart?.couponCode) && (
                  <button
                    type="button"
                    className="btn btn-ghost"
                    style={{ color: 'var(--color-danger)' }}
                    onClick={async () => {
                      setError('');
                      setCouponNotice('');
                      setCouponDirty(false);
                      setCouponInput('');
                      await applyCoupon('');
                    }}
                  >
                    Remove
                  </button>
                )}
              </div>
              {(preview?.couponCode || cart?.couponCode) && Number(preview?.discount ?? cart?.discount ?? 0) > 0 && (
                <div style={{ marginTop: '0.4rem', fontSize: '0.82rem', color: 'var(--color-success)' }}>
                  Applied: <strong>{preview?.couponCode || cart?.couponCode}</strong> (-₹{Number(preview?.discount ?? cart?.discount ?? 0).toLocaleString('en-IN')})
                </div>
              )}
              {couponNotice && (
                <div style={{ marginTop: '0.4rem', fontSize: '0.82rem', color: 'var(--color-warning)' }}>
                  {couponNotice}
                </div>
              )}
            </div>

            {(preview?.availablePoints > 0 || Number(preview?.availableStoreCredit || 0) > 0) && (
              <div style={{ background: 'var(--color-surface-alt)', padding: '0.75rem', borderRadius: 'var(--radius-md)', marginBottom: '0.85rem', fontSize: '0.88rem' }}>
                {preview?.availablePoints > 0 && (
                  <label style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.35rem' }}>
                    <input type="checkbox" checked={useLoyaltyPoints} onChange={(e) => setUseLoyaltyPoints(e.target.checked)} />
                    Use Loyalty Points ({preview.availablePoints} pts available · 1 pt = ₹1)
                  </label>
                )}
                {Number(preview?.availableStoreCredit || 0) > 0 && (
                  <label style={{ display: 'flex', gap: '0.5rem' }}>
                    <input type="checkbox" checked={useStoreCredit} onChange={(e) => setUseStoreCredit(e.target.checked)} />
                    Use Store Credit (₹{Number(preview.availableStoreCredit).toLocaleString('en-IN')} available)
                  </label>
                )}
              </div>
            )}

            <label style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.5rem' }}>
              <input type="checkbox" checked={giftWrap} onChange={(e) => setGiftWrap(e.target.checked)} />
              Add Heritage Gift Wrapping (+₹75)
            </label>
            {giftWrap && (
              <div className="form-group">
                <label>Gift Message</label>
                <input className="input" value={giftMessage} onChange={(e) => setGiftMessage(e.target.value)} placeholder="Warm wishes..." />
              </div>
            )}

            <div className="form-group" style={{ marginTop: '1rem' }}>
              <label>Payment Method (Razorpay Standard Checkout / COD)</label>
              <select className="select" value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                <option value="UPI">UPI via Razorpay (GPay / PhonePe / BHIM)</option>
                <option value="CARD">Credit / Debit Card via Razorpay</option>
                <option value="NET_BANKING">Net Banking via Razorpay</option>
                <option value="WALLET">Wallets via Razorpay</option>
                <option value="EMI">EMI / Pay Later via Razorpay (Orders ≥ ₹3,000)</option>
                <option value="COD">Cash on Delivery (+₹49 · Eligible pincodes up to ₹15,000)</option>
              </select>
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', marginTop: '1rem' }}
              disabled={submitting || !(preview?.items?.length)}
            >
              {submitting ? 'Processing...' : paymentMethod === 'COD' ? 'Confirm COD Order' : `Pay with Razorpay (${paymentMethod})`}
            </button>
          </div>
        </div>
      </form>
      )}

      <RazorpayDummyModal
        razorpayOrder={razorpayOrder}
        initialMethod={paymentMethod}
        loading={verifying}
        onVerify={handleVerifyRazorpay}
        onCancel={() => {
          setRazorpayOrder(null);
          setIdempotencyKey(`idem-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`);
          setError('Payment cancelled. Your shopping bag items are preserved—you can change payment method or retry.');
        }}
      />
    </main>
  );
}
