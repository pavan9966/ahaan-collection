import React from 'react';
import ProductCard from './ProductCard';
import styles from './ProductGrid.module.css';

export default function ProductGrid({ products, showQuickView = true }) {
  return (
    <div className={styles.grid}>
      {products.map((product) => (
        <ProductCard key={product.id} product={product} showQuickView={showQuickView} />
      ))}
    </div>
  );
}
