import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useWishlist } from '../context/WishlistContext';
import { useCart } from '../context/CartContext';
import { useQuickView } from '../context/QuickViewContext';
import CustomerSidebar from '../components/CustomerSidebar';
import OrderTimeline from '../components/OrderTimeline';
import ReturnRequestModal from '../components/ReturnRequestModal';
import ReturnPolicySection from '../components/ReturnPolicySection';
import AdminCustomerBlockedNotice from '../components/AdminCustomerBlockedNotice';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './ProfilePage.module.css';

const CANCELLABLE_STATUSES = ['PLACED', 'CONFIRMED', 'PACKED'];

export default function ProfilePage() {
  const { user, logout } = useAuth();
  const { items: wishlist, removeFromWishlist } = useWishlist();
  const { addToCart } = useCart();
  const { openQuickView } = useQuickView();
  const [searchParams] = useSearchParams();
  const [section, setSection] = useState(() => searchParams.get('section') || 'profile');

  useEffect(() => {
    const paramSec = searchParams.get('section');
    if (paramSec) setSection(paramSec);
  }, [searchParams]);
  const [profile, setProfile] = useState(null);
  const [addresses, setAddresses] = useState([]);
  const [measurements, setMeasurements] = useState([]);
  const [orders, setOrders] = useState([]);
  const [loyalty, setLoyalty] = useState(null);

  const [editingAddressId, setEditingAddressId] = useState(null);
  const [addrForm, setAddrForm] = useState({ name: '', phone: '', line1: '', line2: '', city: '', state: '', pincode: '', type: 'SHIPPING', default: true });
  const [editingMeasId, setEditingMeasId] = useState(null);
  const [newMeas, setNewMeas] = useState({ profileName: '', preferredDressSize: '', bustInches: '', waistInches: '', hipInches: '' });
  const [returningOrder, setReturningOrder] = useState(null);
  const [refundAlerts, setRefundAlerts] = useState({});
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    if (!user || user.role !== 'CUSTOMER') return;
    api.get('/user/profile').then(setProfile).catch(() => {});
    loadAddresses();
    api.get('/user/measurements').then(setMeasurements).catch(() => {});
    api.get('/orders').then(setOrders).catch(() => {});
    api.get('/user/loyalty').then(setLoyalty).catch(() => {});
  }, [user]);

  function loadAddresses() {
    api.get('/user/addresses').then(setAddresses).catch(() => {});
  }

  if (!user) {
    return (
      <main className="container" style={{ padding: '2rem' }}>
        <p>Please <Link to="/login" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>sign in</Link> to view your account.</p>
      </main>
    );
  }

  if (user.role !== 'CUSTOMER') {
    return <AdminCustomerBlockedNotice />;
  }

  async function saveProfile(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const updated = await api.put('/user/profile', {
        name: profile.name,
        email: profile.email,
        phone: profile.phone,
        marketingOptIn: profile.marketingOptIn
      });
      setProfile(updated);
      setMsg('Profile updated.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function saveAddress(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      if (editingAddressId) {
        await api.put(`/user/addresses/${editingAddressId}`, addrForm);
        setMsg('Address updated.');
      } else {
        await api.post('/user/addresses', addrForm);
        setMsg('Address saved.');
      }
      resetAddressForm();
      loadAddresses();
    } catch (error) {
      setErr(error.message);
    }
  }

  function startEditAddress(a) {
    setEditingAddressId(a.id);
    setAddrForm({
      name: a.name || '',
      phone: a.phone || '',
      line1: a.line1 || '',
      line2: a.line2 || '',
      city: a.city || '',
      state: a.state || '',
      pincode: a.pincode || '',
      type: a.type || 'SHIPPING',
      default: Boolean(a.default || a.isDefault)
    });
  }

  function resetAddressForm() {
    setEditingAddressId(null);
    setAddrForm({ name: '', phone: '', line1: '', line2: '', city: '', state: '', pincode: '', type: 'SHIPPING', default: true });
  }

  async function deleteAddress(id) {
    if (!confirm('Delete this saved address?')) return;
    setMsg(''); setErr('');
    try {
      await api.del(`/user/addresses/${id}`);
      if (editingAddressId === id) resetAddressForm();
      loadAddresses();
      setMsg('Address deleted.');
    } catch (error) {
      setErr(error.message);
    }
  }

  function resetMeasurementForm() {
    setEditingMeasId(null);
    setNewMeas({ profileName: '', preferredDressSize: '', bustInches: '', waistInches: '', hipInches: '' });
  }

  function startEditMeasurement(m) {
    setEditingMeasId(m.id);
    setNewMeas({
      profileName: m.profileName || '',
      preferredDressSize: m.preferredDressSize || '',
      bustInches: m.bustInches ?? '',
      waistInches: m.waistInches ?? '',
      hipInches: m.hipInches ?? ''
    });
  }

  async function addMeasurement(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const payload = {
        id: editingMeasId || undefined,
        profileName: newMeas.profileName.trim(),
        preferredDressSize: newMeas.preferredDressSize.trim() || null,
        bustInches: newMeas.bustInches !== '' && newMeas.bustInches !== null ? Number(newMeas.bustInches) : null,
        waistInches: newMeas.waistInches !== '' && newMeas.waistInches !== null ? Number(newMeas.waistInches) : null,
        hipInches: newMeas.hipInches !== '' && newMeas.hipInches !== null ? Number(newMeas.hipInches) : null
      };
      const saved = await api.post('/user/measurements', payload);
      setMeasurements((prev) => editingMeasId ? prev.map((m) => (m.id === saved.id ? saved : m)) : [saved, ...prev]);
      setMsg(editingMeasId ? 'Measurement profile updated.' : 'Measurement profile saved.');
      resetMeasurementForm();
    } catch (error) {
      setErr(error.message || 'Failed to save measurement profile.');
    }
  }

  async function deleteMeasurement(id) {
    if (!confirm('Delete this measurement profile?')) return;
    setMsg(''); setErr('');
    try {
      await api.del(`/user/measurements/${id}`);
      setMeasurements((prev) => prev.filter((m) => m.id !== id));
      setMsg('Measurement profile deleted.');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function downloadInvoice(orderNumber) {
    const res = await api.get(`/orders/${orderNumber}/invoice`);
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `invoice-${orderNumber}.pdf`;
    a.click();
  }

  async function cancelOrder(orderNumber) {
    setMsg(''); setErr('');
    try {
      const res = await api.post(`/orders/${orderNumber}/cancel`, {});
      if (res.refundMessage) {
        setRefundAlerts((prev) => ({ ...prev, [orderNumber]: res.refundMessage }));
      }
      const refreshed = await api.get('/orders');
      setOrders(refreshed);
      setMsg(res.refundMessage || `Order ${orderNumber} cancelled.`);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function removeWishlist(productId) {
    await removeFromWishlist(productId);
  }

  async function moveWishlistToBag(w) {
    const firstInStock = (w.product?.variants || []).find((v) => (v.stock - v.reservedStock) > 0);
    if (!firstInStock) {
      setErr('This item is currently out of stock.');
      return;
    }
    await addToCart({ variantId: firstInStock.id, quantity: 1 });
    await removeFromWishlist(w.product.id);
    setMsg('Moved item to your shopping bag.');
  }

  async function deleteAccount() {
    if (!confirm('Are you sure? Your personal details will be anonymized while retaining legal invoice records.')) return;
    await api.del('/user/account');
    logout();
  }

  function getOrderRefundedAmount(o) {
    if (o.totalRefundedAmount != null && Number(o.totalRefundedAmount) > 0) {
      return Number(o.totalRefundedAmount);
    }
    if (o.refundedAmount != null && Number(o.refundedAmount) > 0) {
      return Number(o.refundedAmount);
    }
    const itemSum = (o.items || [])
      .filter((i) => ['APPROVED_REFUNDED_TO_SOURCE', 'APPROVED_REFUNDED_TO_STORE_CREDIT', 'REFUNDED'].includes(i.returnStatus))
      .reduce((sum, i) => sum + Number(i.refundAmount || 0), 0);
    if (itemSum > 0) return itemSum;
    return o.status === 'REFUNDED' && o.paymentStatus === 'REFUNDED' ? Number(o.totalAmount || 0) : 0;
  }

  function getOrderRefundMessage(o) {
    if (refundAlerts[o.orderNumber]) return refundAlerts[o.orderNumber];
    const refundedAmt = getOrderRefundedAmount(o);
    const activeReturnItems = (o.items || []).filter((i) =>
      i.returnStatus && i.returnStatus !== 'REJECTED'
    );
    const activeGross = activeReturnItems.reduce((sum, i) => sum + Number(i.grossRefundAmount ?? (Number(i.unitPrice || 0) * Number(i.returnQuantity || i.quantity || 1))), 0);
    const activeCouponDed = activeReturnItems.reduce((sum, i) => sum + Number(i.couponDeduction || 0), 0);
    const activeNetRefund = activeReturnItems.reduce((sum, i) => sum + Number(i.refundAmount || 0), 0);
    const totalWindowRefund = Number(o.totalReturnWindowRefundAmount ?? activeNetRefund);
    const minCartVal = Number(o.couponMinOrderValue || 0);
    const retainedAfterReturns = Math.max(0, Number(o.subtotal || 0) - activeGross);
    const minCartBroken = minCartVal > 0 && retainedAfterReturns < minCartVal;
    const breakdownText = activeCouponDed > 0
      ? minCartBroken
        ? ` (Returned Items: ₹${activeGross.toLocaleString('en-IN')} − Coupon ${o.couponCode || ''} ₹${activeCouponDed.toLocaleString('en-IN')} deducted as retained cart ₹${retainedAfterReturns.toLocaleString('en-IN')} is below ₹${minCartVal.toLocaleString('en-IN')} minimum = Refund: ₹${activeNetRefund.toLocaleString('en-IN')})`
        : ` (Returned Items: ₹${activeGross.toLocaleString('en-IN')} − Coupon Share${o.couponCode ? ` ${o.couponCode}` : ''}: ₹${activeCouponDed.toLocaleString('en-IN')} = Refund: ₹${activeNetRefund.toLocaleString('en-IN')})`
      : '';
    const windowSummaryText = totalWindowRefund > 0
      ? ` Total Refund (Return Window): ₹${totalWindowRefund.toLocaleString('en-IN')}.`
      : '';

    const refundedItemsText = (o.items || [])
      .filter((i) => ['APPROVED_REFUNDED_TO_SOURCE', 'APPROVED_REFUNDED_TO_STORE_CREDIT', 'REFUNDED'].includes(i.returnStatus))
      .map((i) => i.productName)
      .join(', ');
    if (o.returnStatus === 'PENDING' || o.returnStatus === 'REQUESTED' || o.status === 'RETURN_REQUESTED') {
      const pendingAmtText = activeNetRefund > 0 ? ` Refund Amount: ₹${activeNetRefund.toLocaleString('en-IN')}${breakdownText}.${windowSummaryText}` : '';
      return `Return status: Pending. Our team will review your request shortly.${pendingAmtText}`;
    }
    if (o.returnStatus === 'APPROVED' || o.status === 'RETURNED_APPROVED') {
      const approvedAmtText = activeNetRefund > 0 ? ` Refund Amount: ₹${activeNetRefund.toLocaleString('en-IN')}${breakdownText}.${windowSummaryText}` : '';
      return `Return status: Approved. Pickup/inspection is underway and your refund will be initiated shortly.${approvedAmtText}`;
    }
    if (o.returnStatus === 'APPROVED_REFUNDED_TO_SOURCE') {
      const displayAmt = refundedAmt > 0 ? refundedAmt : Number(o.totalAmount || 0);
      return `Return status: Approved - Refunded to Source. Refund Amount: ₹${displayAmt.toLocaleString('en-IN')} has been refunded to your bank / original payment method${refundedItemsText ? ` (for ${refundedItemsText})` : ''}.${breakdownText}${windowSummaryText}`;
    }
    if (o.returnStatus === 'APPROVED_REFUNDED_TO_STORE_CREDIT') {
      const displayAmt = refundedAmt > 0 ? refundedAmt : Number(o.totalAmount || 0);
      return `Return status: Approved - Refunded to Store Credit. Refund Amount: ₹${displayAmt.toLocaleString('en-IN')} has been credited to your Store Credit balance${refundedItemsText ? ` (for ${refundedItemsText})` : ''}.${breakdownText}${windowSummaryText}`;
    }
    if (o.status === 'RETURNED') {
      return `Returned item received. Refund of ₹${(activeNetRefund > 0 ? activeNetRefund : Number(o.totalAmount || 0)).toLocaleString('en-IN')} is being processed.${breakdownText}`;
    }
    if (o.status !== 'CANCELLED' && o.status !== 'REFUNDED') return null;
    if (o.paymentStatus === 'REFUNDED') {
      const displayAmt = refundedAmt > 0 ? refundedAmt : Number(o.totalAmount || 0);
      return `Refund of ₹${displayAmt.toLocaleString('en-IN')} has been initiated to your original payment method (${o.paymentMethod}) and will reflect within 5 working days.`;
    }
    return `Order cancelled. Since this was a ${o.paymentMethod} order, no charge was collected.`;
  }

  function isWithin7DaysOfDelivery(o) {
    if (typeof o.returnWindowOpen === 'boolean') return o.returnWindowOpen;
    const ref = o.deliveredAt || o.updatedAt;
    if (!ref) return false;
    return Date.now() <= new Date(ref).getTime() + 7 * 24 * 60 * 60 * 1000;
  }

  return (
    <main className="container" style={{ marginTop: '2rem' }}>
      <h1>My Account</h1>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-error">{err}</div>}

      <div className={styles.layout}>
        <CustomerSidebar activeSection={section} onSelect={(s) => { setSection(s); setMsg(''); setErr(''); }} />

        <div>
          {section === 'profile' && profile && (
            <form onSubmit={saveProfile} className="card" style={{ padding: '1.5rem' }}>
              <h2>Personal Details &amp; Preferences</h2>
              <div className="form-group"><label>Name</label><input className="input" value={profile.name || ''} onChange={(e) => setProfile({ ...profile, name: e.target.value })} /></div>
              <div className="form-group"><label>Email</label><input className="input" value={profile.email || ''} onChange={(e) => setProfile({ ...profile, email: e.target.value })} /></div>
              <div className="form-group"><label>Phone (10 digits)</label><input className="input" maxLength={10} pattern="[0-9]{10}" value={profile.phone || ''} onChange={(e) => setProfile({ ...profile, phone: e.target.value.replace(/\D/g, '').slice(0, 10) })} /></div>
              <label style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
                <input type="checkbox" checked={profile.marketingOptIn} onChange={(e) => setProfile({ ...profile, marketingOptIn: e.target.checked })} />
                Receive festive offers &amp; cart reminders (Opt-in)
              </label>
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
                <button type="submit" className="btn btn-primary">Save Profile</button>
                <button type="button" className="btn btn-outline" style={{ color: 'var(--color-danger)', borderColor: 'var(--color-danger)' }} onClick={deleteAccount}>
                  Delete Account
                </button>
              </div>
            </form>
          )}

          {section === 'addresses' && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <form onSubmit={saveAddress} className="card" style={{ padding: '1.5rem' }}>
                <h2>{editingAddressId ? 'Edit Saved Address' : 'Add New Address'}</h2>
                <div className={styles.cardGrid}>
                  <div className="form-group"><label>Full Name</label><input className="input" value={addrForm.name} onChange={(e) => setAddrForm({ ...addrForm, name: e.target.value })} required /></div>
                  <div className="form-group"><label>Phone (10 digits)</label><input className="input" maxLength={10} pattern="[0-9]{10}" value={addrForm.phone} onChange={(e) => setAddrForm({ ...addrForm, phone: e.target.value.replace(/\D/g, '').slice(0, 10) })} required /></div>
                  <div className="form-group"><label>Address Line 1</label><input className="input" value={addrForm.line1} onChange={(e) => setAddrForm({ ...addrForm, line1: e.target.value })} required /></div>
                  <div className="form-group"><label>Address Line 2 (optional)</label><input className="input" value={addrForm.line2} onChange={(e) => setAddrForm({ ...addrForm, line2: e.target.value })} /></div>
                  <div className="form-group"><label>City</label><input className="input" value={addrForm.city} onChange={(e) => setAddrForm({ ...addrForm, city: e.target.value })} required /></div>
                  <div className="form-group"><label>State</label><input className="input" value={addrForm.state} onChange={(e) => setAddrForm({ ...addrForm, state: e.target.value })} required /></div>
                  <div className="form-group"><label>Pincode</label><input className="input" value={addrForm.pincode} onChange={(e) => setAddrForm({ ...addrForm, pincode: e.target.value })} maxLength={6} required /></div>
                  <div className="form-group">
                    <label>Type</label>
                    <select className="select" value={addrForm.type} onChange={(e) => setAddrForm({ ...addrForm, type: e.target.value })}>
                      <option value="SHIPPING">Shipping</option>
                      <option value="BILLING">Billing</option>
                    </select>
                  </div>
                </div>
                <label style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
                  <input type="checkbox" checked={addrForm.default} onChange={(e) => setAddrForm({ ...addrForm, default: e.target.checked })} />
                  Set as default {addrForm.type.toLowerCase()} address
                </label>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary">{editingAddressId ? 'Save Changes' : 'Save Address'}</button>
                  {editingAddressId && (
                    <button type="button" className="btn btn-ghost" onClick={resetAddressForm}>Cancel</button>
                  )}
                </div>
              </form>

              <div className={styles.cardGrid}>
                {addresses.map((a) => (
                  <div key={a.id} className="card" style={{ padding: '1rem' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <strong>{a.name}</strong>
                      <div style={{ display: 'flex', gap: '0.35rem' }}>
                        <span className="badge">{a.type}</span>
                        {(a.default || a.isDefault) && <span className="badge" style={{ background: 'var(--color-success)', color: '#fff' }}>Default</span>}
                      </div>
                    </div>
                    <p style={{ fontSize: '0.88rem', margin: '0.5rem 0' }}>
                      {a.line1}{a.line2 ? `, ${a.line2}` : ''}<br />
                      {a.city}, {a.state} - {a.pincode}<br />
                      Ph: {a.phone}
                    </p>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.65rem', fontSize: '0.82rem' }} onClick={() => startEditAddress(a)}>Edit</button>
                      <button type="button" className="btn btn-ghost" style={{ padding: '0.25rem 0.65rem', fontSize: '0.82rem', color: 'var(--color-danger)' }} onClick={() => deleteAddress(a.id)}>Delete</button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {section === 'measurements' && (
            <div>
              <h2>Saved Body Measurements (for Dresses &amp; Blouses)</h2>
              <div className={styles.cardGrid}>
                {measurements.map((m) => {
                  const dims = [
                    m.bustInches != null && m.bustInches !== '' ? `Bust ${m.bustInches}"` : null,
                    m.waistInches != null && m.waistInches !== '' ? `Waist ${m.waistInches}"` : null,
                    m.hipInches != null && m.hipInches !== '' ? `Hip ${m.hipInches}"` : null
                  ].filter(Boolean);
                  return (
                  <div key={m.id} className="card" style={{ padding: '1rem' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                      <strong>{m.profileName}</strong>
                      {m.preferredDressSize && <span className="badge">Size {m.preferredDressSize}</span>}
                    </div>
                    <p style={{ fontSize: '0.88rem', margin: '0.45rem 0 0.75rem', color: dims.length ? 'inherit' : 'var(--color-text-muted)' }}>
                      {dims.length > 0 ? dims.join(' · ') : 'No bust, waist, or hip measurements entered'}
                    </p>
                    <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                      <button
                        type="button"
                        className="btn btn-outline"
                        style={{ padding: '0.25rem 0.65rem', fontSize: '0.82rem' }}
                        onClick={() => startEditMeasurement(m)}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        className="btn btn-ghost"
                        style={{ padding: '0.25rem 0.65rem', fontSize: '0.82rem', color: 'var(--color-danger)' }}
                        onClick={() => deleteMeasurement(m.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </div>
                  );
                })}
                <form onSubmit={addMeasurement} className="card" style={{ padding: '1rem', display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                  <strong>{editingMeasId ? 'Edit Measurement Profile' : 'Add Measurement Profile'}</strong>
                  <input
                    className="input"
                    placeholder="Profile Name (e.g. Everyday Fit)"
                    value={newMeas.profileName}
                    onChange={(e) => setNewMeas({ ...newMeas, profileName: e.target.value })}
                    required
                  />
                  <input
                    className="input"
                    placeholder="Preferred Size (e.g. S, M, L)"
                    value={newMeas.preferredDressSize}
                    onChange={(e) => setNewMeas({ ...newMeas, preferredDressSize: e.target.value })}
                  />
                  <input
                    type="number"
                    step="0.5"
                    min="20"
                    max="70"
                    className="input"
                    placeholder="Enter bust (in)"
                    value={newMeas.bustInches}
                    onChange={(e) => setNewMeas({ ...newMeas, bustInches: e.target.value })}
                  />
                  <input
                    type="number"
                    step="0.5"
                    min="18"
                    max="70"
                    className="input"
                    placeholder="Enter waist (in)"
                    value={newMeas.waistInches}
                    onChange={(e) => setNewMeas({ ...newMeas, waistInches: e.target.value })}
                  />
                  <input
                    type="number"
                    step="0.5"
                    min="20"
                    max="75"
                    className="input"
                    placeholder="Enter hip (in)"
                    value={newMeas.hipInches}
                    onChange={(e) => setNewMeas({ ...newMeas, hipInches: e.target.value })}
                  />
                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginTop: '0.25rem' }}>
                    <button type="submit" className="btn btn-primary">{editingMeasId ? 'Update Measurements' : 'Save Measurements'}</button>
                    <button type="button" className="btn btn-ghost" onClick={resetMeasurementForm}>
                      {editingMeasId ? 'Cancel' : 'Clear'}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          )}

          {section === 'orders' && (
            <div>
              <h2>Order History ({orders.length})</h2>
              {orders.length === 0 ? (
                <p style={{ color: 'var(--color-text-muted)' }}>You have not placed any orders yet.</p>
              ) : (
                orders.map((o) => {
                  const refundMsg = getOrderRefundMessage(o);
                  const canCancel = CANCELLABLE_STATUSES.includes(o.status);
                  const isDelivered = o.status === 'DELIVERED' || o.status === 'PARTIALLY_RETURNED';
                  const within7Days = isDelivered && isWithin7DaysOfDelivery(o);
                  const hasReturnableItem = (o.items || []).some((i) => i.returnable && (!i.returnStatus || i.returnStatus === 'REJECTED'));
                  return (
                    <div key={o.id} className="card" style={{ padding: '1.25rem', marginBottom: '1rem' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
                        <strong>Order #{o.orderNumber}</strong>
                        <span>
                          Total: ₹{Number(o.totalAmount).toLocaleString('en-IN')}
                          {getOrderRefundedAmount(o) > 0 ? ` · Refunded: ₹${getOrderRefundedAmount(o).toLocaleString('en-IN')}` : ''}
                          {' '}· {o.paymentMethod} ({o.paymentStatus})
                        </span>
                      </div>

                      <div style={{ marginTop: '0.5rem' }}>
                        {(o.items || []).map((item) => (
                          <div key={item.id} className={styles.orderItemRow}>
                            <img
                              src={item.imageUrl || defaultSareeImg}
                              alt={item.productName}
                              className={styles.orderThumb}
                              onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                            />
                            <div style={{ flex: 1 }}>
                              <div style={{ fontWeight: 600 }}>
                                {item.productSlug ? (
                                  <Link to={`/product/${item.productSlug}`}>{item.productName}</Link>
                                ) : item.productName}
                              </div>
                              <div style={{ fontSize: '0.82rem', color: 'var(--color-text-muted)' }}>
                                SKU: {item.sku} · {item.colour} · Size {item.size} · Qty: {item.quantity}
                                {item.bogoFree && (
                                  <span className="badge" style={{ marginLeft: '0.45rem', background: '#ecfdf3', color: '#15803d', fontSize: '0.68rem' }}>
                                    FREE (BOGO)
                                  </span>
                                )}
                              </div>
                              {item.returnStatus && item.returnStatus !== 'REJECTED' && (
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', flexWrap: 'wrap', marginTop: '0.25rem' }}>
                                  <span className="badge" style={{ fontSize: '0.72rem' }}>
                                    {item.returnStatus === 'PENDING' ? 'Return Requested'
                                      : item.returnStatus === 'APPROVED' ? 'Return Approved'
                                      : item.returnStatus.startsWith('APPROVED_REFUNDED') ? 'Returned & Refunded'
                                      : item.returnStatus.replaceAll('_', ' ')}
                                  </span>
                                  {item.refundAmount != null && (
                                    <span style={{ fontSize: '0.76rem', color: 'var(--color-text-muted)' }}>
                                      Refund Amount: ₹{Number(item.refundAmount).toLocaleString('en-IN')}
                                      {Number(item.couponDeduction || 0) > 0
                                        ? ` (after ₹${Number(item.couponDeduction).toLocaleString('en-IN')} ${o.couponCode || 'coupon'} deduction)`
                                        : ''}
                                    </span>
                                  )}
                                </div>
                              )}
                            </div>
                            <div style={{ fontWeight: 600 }}>
                              {item.bogoFree && item.quantity === 1
                                ? '₹0 (FREE · BOGO)'
                                : `₹${(Number(item.unitPrice) * item.quantity).toLocaleString('en-IN')}`}
                            </div>
                          </div>
                        ))}
                      </div>

                      <OrderTimeline status={o.status} returnStatus={o.returnStatus} />

                      {o.loyaltyPointsStatus === 'CREDITED' && o.loyaltyPointsEarned > 0 && (
                        <div style={{ fontSize: '0.82rem', color: 'var(--color-success)', marginBottom: '0.45rem' }}>
                          Loyalty Points: +{o.loyaltyPointsEarned} pts Credited
                        </div>
                      )}
                      {o.loyaltyPointsStatus === 'PENDING' && o.loyaltyPointsEarned > 0 && (
                        <div style={{ fontSize: '0.82rem', color: '#9a3412', marginBottom: '0.45rem' }}>
                          Loyalty Points: +{o.loyaltyPointsEarned} pts Pending — will be credited after the return/exchange window closes
                          {o.returnWindowEndDate ? ` on ${String(o.returnWindowEndDate).slice(0, 10)}` : ''}
                        </div>
                      )}
                      {o.loyaltyPointsStatus === 'VOIDED' && (
                        <div style={{ fontSize: '0.82rem', color: 'var(--color-text-muted)', marginBottom: '0.45rem' }}>
                          Loyalty Points: Voided / Not Eligible
                        </div>
                      )}

                      {refundMsg && <div className={styles.refundBox}>{refundMsg}</div>}

                      <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'center' }}>
                        <button type="button" className="btn btn-outline" onClick={() => downloadInvoice(o.orderNumber)}>
                          Download GST Invoice (PDF)
                        </button>
                        {canCancel && (
                          <button type="button" className="btn btn-ghost" style={{ color: 'var(--color-danger)' }} onClick={() => cancelOrder(o.orderNumber)}>
                            Cancel Order
                          </button>
                        )}
                        {isDelivered && within7Days && !o.bogoOrder && hasReturnableItem && (
                          <button type="button" className="btn btn-primary" onClick={() => setReturningOrder(o)}>
                            Request Return
                          </button>
                        )}
                        {isDelivered && o.bogoOrder && (
                          <span style={{ fontSize: '0.84rem', color: 'var(--color-danger)' }}>
                            Buy One Get One (BOGO) offers are final sale; return and refund requests are void by default.
                          </span>
                        )}
                        {isDelivered && !o.bogoOrder && !within7Days && (
                          <span style={{ fontSize: '0.84rem', color: 'var(--color-text-muted)' }}>
                            Return window closed (7 days from delivery)
                          </span>
                        )}
                        {isDelivered && !o.bogoOrder && within7Days && !hasReturnableItem && (
                          <span style={{ fontSize: '0.84rem', color: 'var(--color-text-muted)' }}>
                            Non-returnable (custom-stitched / altered / final sale)
                          </span>
                        )}
                      </div>
                    </div>
                  );
                })
              )}
            </div>
          )}

          {section === 'wishlist' && (
            <div>
              <h2>Saved Wishlist ({wishlist.length})</h2>
              {wishlist.length === 0 ? (
                <p style={{ color: 'var(--color-text-muted)' }}>No items in your wishlist.</p>
              ) : (
                <div className={styles.cardGrid}>
                  {wishlist.map((w) => {
                    const thumb = w.product?.media?.[0]?.url || defaultSareeImg;
                    const inStock = (w.product?.variants || []).some((v) => (v.stock - v.reservedStock) > 0);
                    return (
                      <div key={w.id} className="card" style={{ padding: '1rem', display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
                        <Link to={`/product/${w.product.slug}`} style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                          <img
                            src={thumb}
                            alt={w.product.name}
                            onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                            style={{ width: 64, height: 82, objectFit: 'cover', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-border)', flexShrink: 0 }}
                          />
                          <div>
                            <strong>{w.product.name}</strong>
                            <div style={{ color: 'var(--color-primary)', fontWeight: 700, marginTop: '0.2rem' }}>
                              ₹{Number(w.product.basePrice).toLocaleString('en-IN')}
                            </div>
                            <div style={{ fontSize: '0.78rem', color: inStock ? 'var(--color-success)' : 'var(--color-danger)' }}>
                              {inStock ? 'In Stock' : 'Out of Stock'}
                            </div>
                          </div>
                        </Link>
                        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginTop: 'auto' }}>
                          {inStock && (
                            <button type="button" className="btn btn-primary" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem' }} onClick={() => moveWishlistToBag(w)}>
                              Move to Bag
                            </button>
                          )}
                          <button
                            type="button"
                            className="btn btn-outline"
                            style={{ padding: '0.4rem 0.7rem', fontSize: '0.85rem', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
                            aria-label={`Quick view for ${w.product.name}`}
                            onClick={(e) => {
                              e.preventDefault();
                              e.stopPropagation();
                              openQuickView(w.product);
                            }}
                          >
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                              <circle cx="12" cy="12" r="3" />
                            </svg>
                            Quick View
                          </button>
                          <Link to={`/product/${w.product.slug}`} className="btn btn-outline" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem' }}>View</Link>
                          <button type="button" className="btn btn-ghost" style={{ padding: '0.4rem 0.85rem', fontSize: '0.85rem', color: 'var(--color-danger)' }} onClick={() => removeWishlist(w.product.id)}>Remove</button>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {section === 'loyalty' && loyalty?.account && (
            <div className="card" style={{ padding: '1.5rem' }}>
              <h2>Loyalty &amp; Referrals</h2>
              <p><strong>Available / Redeemable Points:</strong> {loyalty.account.pointsBalance} pts (Worth ₹{loyalty.account.pointsBalance})</p>
              <p><strong>Pending Points:</strong> {loyalty.pendingPoints || 0} pts <span style={{ fontSize: '0.84rem', color: 'var(--color-text-muted)' }}>(credited after 7-day return/exchange window closes)</span></p>
              <p><strong>Store Credit:</strong> ₹{Number(loyalty.account.storeCreditBalance || 0).toLocaleString('en-IN')}</p>
              <p><strong>Your Referral Code:</strong> <span className="badge">{loyalty.account.referralCode}</span></p>
              <div style={{ background: 'var(--color-surface-alt)', padding: '0.85rem', borderRadius: 'var(--radius-md)', margin: '1rem 0', fontSize: '0.88rem' }}>
                <strong>How Points &amp; Referrals Are Calculated:</strong>
                <ul style={{ margin: '0.4rem 0 0', paddingLeft: '1.2rem' }}>
                  <li><strong>Welcome Bonus:</strong> 100 Loyalty Points on account registration.</li>
                  <li><strong>Order Rewards:</strong> Earn <strong>1 Loyalty Point for every ₹100 spent</strong> (credited only after the 7-day return/exchange window closes with no active/full return).</li>
                  <li><strong>Redemption:</strong> <strong>1 Point = ₹1 discount</strong> at checkout (up to 50% of payable order total, using credited points only).</li>
                  <li><strong>Referral Bonus:</strong> Earn <strong>200 Loyalty Points</strong> whenever a friend signs up using your referral code.</li>
                </ul>
              </div>
              {loyalty.pendingOrders?.length > 0 && (
                <div style={{ marginBottom: '1rem' }}>
                  <h3>Pending Order Rewards</h3>
                  {loyalty.pendingOrders.map((po) => (
                    <div key={po.orderNumber} style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', padding: '0.45rem 0', borderBottom: '1px solid var(--color-border)', fontSize: '0.85rem' }}>
                      <span>
                        <strong>#{po.orderNumber}</strong> — Pending — will be credited after the return/exchange window closes
                        {po.returnWindowEndDate ? ` on ${String(po.returnWindowEndDate).slice(0, 10)}` : ' (after delivery)'}
                      </span>
                      <span className="badge" style={{ background: '#fff7ed', color: '#c2410c' }}>+{po.pendingPoints} pts (Pending)</span>
                    </div>
                  ))}
                </div>
              )}
              {loyalty.voidedOrders?.length > 0 && (
                <div style={{ marginBottom: '1rem' }}>
                  <h3>Voided / Ineligible Orders</h3>
                  {loyalty.voidedOrders.map((vo) => (
                    <div key={vo.orderNumber} style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', padding: '0.45rem 0', borderBottom: '1px solid var(--color-border)', fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
                      <span>#{vo.orderNumber} ({vo.status.replaceAll('_', ' ')})</span>
                      <span>Voided / Not Eligible</span>
                    </div>
                  ))}
                </div>
              )}
              {loyalty.transactions?.length > 0 && (
                <div>
                  <h3>Recent Activity</h3>
                  {loyalty.transactions.map((tx) => (
                    <div key={tx.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.4rem 0', borderBottom: '1px solid var(--color-border)', fontSize: '0.85rem' }}>
                      <span>{tx.description}</span>
                      <strong>{tx.pointsDelta !== 0 ? `${tx.pointsDelta > 0 ? '+' : ''}${tx.pointsDelta} pts` : `₹${tx.creditDelta}`}</strong>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {section === 'return-policy' && <ReturnPolicySection />}

          {section === 'support' && (
            <div className="card" style={{ padding: '1.5rem' }}>
              <h2>Customer Support &amp; Help</h2>
              <p>Need help with an order, custom stitching, or return?</p>
              <Link to="/support" className="btn btn-primary">Open Support Tickets</Link>
            </div>
          )}
        </div>
      </div>

      <ReturnRequestModal
        order={returningOrder}
        onClose={() => setReturningOrder(null)}
        onSubmitted={async (orderNum) => {
          setReturningOrder(null);
          setMsg(`Return request submitted for Order #${orderNum}.`);
          const refreshed = await api.get('/orders');
          setOrders(refreshed);
        }}
      />
    </main>
  );
}
