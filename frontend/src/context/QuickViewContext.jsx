import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import QuickViewModal from '../components/QuickViewModal';

const QuickViewContext = createContext({
  openQuickView: () => {},
  closeQuickView: () => {}
});

export function QuickViewProvider({ children }) {
  const [activeProduct, setActiveProduct] = useState(null);
  const location = useLocation();

  const openQuickView = useCallback((product) => {
    if (product) setActiveProduct(product);
  }, []);

  const closeQuickView = useCallback(() => {
    setActiveProduct(null);
  }, []);

  useEffect(() => {
    setActiveProduct(null);
  }, [location.pathname, location.search]);

  return (
    <QuickViewContext.Provider value={{ openQuickView, closeQuickView }}>
      {children}
      {activeProduct && (
        <QuickViewModal product={activeProduct} onClose={closeQuickView} />
      )}
    </QuickViewContext.Provider>
  );
}

export function useQuickView() {
  return useContext(QuickViewContext);
}
