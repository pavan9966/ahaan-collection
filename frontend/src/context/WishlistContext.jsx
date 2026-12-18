import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { api } from '../services/api';
import { useAuth } from './AuthContext';

const WishlistContext = createContext(null);

export function WishlistProvider({ children }) {
  const { user } = useAuth();
  const [items, setItems] = useState([]);

  const isCustomer = Boolean(user && user.role === 'CUSTOMER');

  const refreshWishlist = useCallback(async () => {
    if (!isCustomer) {
      setItems([]);
      return;
    }
    try {
      const data = await api.get('/wishlist');
      setItems(data || []);
    } catch {
      // keep existing state on transient error
    }
  }, [isCustomer]);

  useEffect(() => {
    if (!isCustomer) {
      setItems([]);
      return;
    }
    const pendingId = sessionStorage.getItem('ahaan_pending_wishlist');
    if (pendingId) {
      sessionStorage.removeItem('ahaan_pending_wishlist');
      api.post(`/wishlist/${pendingId}`, {}).finally(refreshWishlist);
    } else {
      refreshWishlist();
    }
  }, [isCustomer, refreshWishlist]);

  const wishlistIds = new Set(items.map((w) => w.product?.id).filter(Boolean));

  function isWishlisted(productId) {
    return wishlistIds.has(productId);
  }

  async function toggleWishlist(productId) {
    if (!user) {
      sessionStorage.setItem('ahaan_pending_wishlist', String(productId));
      return { requiresAuth: true };
    }
    if (wishlistIds.has(productId)) {
      await api.del(`/wishlist/${productId}`);
      setItems((prev) => prev.filter((w) => w.product?.id !== productId));
      return { wishlisted: false };
    } else {
      const added = await api.post(`/wishlist/${productId}`, {});
      setItems((prev) => [added, ...prev]);
      return { wishlisted: true };
    }
  }

  async function removeFromWishlist(productId) {
    await api.del(`/wishlist/${productId}`);
    setItems((prev) => prev.filter((w) => w.product?.id !== productId));
  }

  return (
    <WishlistContext.Provider value={{
      items, wishlistIds, isWishlisted, toggleWishlist, removeFromWishlist, refreshWishlist
    }}>
      {children}
    </WishlistContext.Provider>
  );
}

export function useWishlist() {
  return useContext(WishlistContext);
}
