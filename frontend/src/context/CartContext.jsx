import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { api } from '../services/api';
import { useAuth } from './AuthContext';

const CartContext = createContext(null);
const COUPON_STORAGE_KEY = 'ahaan_applied_coupon';

function readStoredCoupon() {
  try {
    const raw = localStorage.getItem(COUPON_STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function writeStoredCoupon(couponObj) {
  try {
    if (couponObj && couponObj.code) {
      localStorage.setItem(COUPON_STORAGE_KEY, JSON.stringify(couponObj));
    } else {
      localStorage.removeItem(COUPON_STORAGE_KEY);
    }
  } catch {
    // ignore storage errors
  }
}

export function CartProvider({ children }) {
  const { user } = useAuth();
  const [cart, setCart] = useState({ items: [], subtotal: 0, discount: 0, shipping: 0, addonFee: 0, gstIncluded: 0, total: 0, notices: [] });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [appliedCoupon, setAppliedCoupon] = useState(() => readStoredCoupon());
  const [couponNotice, setCouponNotice] = useState('');

  const isAdminUser = Boolean(user && user.role !== 'CUSTOMER');

  const syncCouponFromCartData = useCallback((data) => {
    if (!data) return;
    const prev = readStoredCoupon();
    if (data.couponCode) {
      const next = {
        code: data.couponCode,
        discountAmount: Number(data.discount || 0),
        subtotal: Number(data.subtotal || 0),
        total: Number(data.total || 0)
      };
      writeStoredCoupon(next);
      setAppliedCoupon(next);
      setCouponNotice('');
    } else {
      writeStoredCoupon(null);
      setAppliedCoupon(null);
      if (prev?.code && (data.items || []).length > 0) {
        const backendNotice = (data.notices || []).find((n) => /coupon|minimum|discount/i.test(n));
        setCouponNotice(backendNotice || `Coupon ${prev.code} was removed because your updated bag no longer meets its eligibility requirements.`);
      } else {
        setCouponNotice('');
      }
    }
  }, []);

  const refreshCart = useCallback(async () => {
    if (isAdminUser) {
      setCart({ items: [], subtotal: 0, discount: 0, shipping: 0, addonFee: 0, gstIncluded: 0, total: 0, notices: [] });
      writeStoredCoupon(null);
      setAppliedCoupon(null);
      return;
    }
    try {
      const data = await api.get('/cart');
      setCart(data);
      syncCouponFromCartData(data);
    } catch {
      // keep existing state on transient error
    }
  }, [isAdminUser, syncCouponFromCartData]);

  useEffect(() => {
    refreshCart();
  }, [user, refreshCart]);

  async function addToCart(payload) {
    const data = await api.post('/cart/items', payload);
    setCart(data);
    syncCouponFromCartData(data);
    setDrawerOpen(true);
    return data;
  }

  async function updateQuantity(itemId, quantity) {
    const data = await api.put(`/cart/items/${itemId}`, { quantity });
    setCart(data);
    syncCouponFromCartData(data);
  }

  async function removeItem(itemId) {
    const data = await api.del(`/cart/items/${itemId}`);
    setCart(data);
    syncCouponFromCartData(data);
  }

  async function moveToWishlist(itemId) {
    const data = await api.post(`/cart/items/${itemId}/move-to-wishlist`, {});
    setCart(data);
    syncCouponFromCartData(data);
  }

  async function applyCoupon(code) {
    const trimmed = (code || '').trim();
    const data = await api.post('/cart/coupon', { code: trimmed });
    setCart(data);
    if (!trimmed) {
      writeStoredCoupon(null);
      setAppliedCoupon(null);
      setCouponNotice('');
    } else {
      syncCouponFromCartData(data);
    }
    return data;
  }

  const itemCount = (cart.items || []).reduce((sum, item) => sum + item.quantity, 0);

  return (
    <CartContext.Provider value={{
      cart, itemCount, drawerOpen, setDrawerOpen,
      appliedCoupon, couponNotice, setCouponNotice,
      refreshCart, addToCart, updateQuantity, removeItem, moveToWishlist, applyCoupon
    }}>
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  return useContext(CartContext);
}
