import React from 'react';
import { Link } from 'react-router-dom';
import styles from './MegaMenu.module.css';

export default function MegaMenu({ categories, onClose, onMouseEnter, onMouseLeave }) {
  const sarees = categories.filter((c) => c.parentId === 1);
  const dresses = categories.filter((c) => c.parentId === 2);

  return (
    <div
      className={styles.megaMenu}
      onMouseEnter={onMouseEnter}
      onMouseLeave={onMouseLeave}
      role="region"
      aria-label="Collections menu"
    >
      <div className={`container ${styles.grid}`}>
        <div>
          <h3 className={styles.colTitle}>Heritage Sarees</h3>
          <ul className={styles.list}>
            {sarees.map((cat) => (
              <li key={cat.id}>
                <Link to={`/shop?category=${cat.slug}`} className={styles.link} onClick={onClose}>
                  {cat.name}
                </Link>
              </li>
            ))}
          </ul>
        </div>
        <div>
          <h3 className={styles.colTitle}>Designer Dresses</h3>
          <ul className={styles.list}>
            {dresses.map((cat) => (
              <li key={cat.id}>
                <Link to={`/shop?category=${cat.slug}`} className={styles.link} onClick={onClose}>
                  {cat.name}
                </Link>
              </li>
            ))}
          </ul>
        </div>
        <div>
          <h3 className={styles.colTitle}>Curated Edits</h3>
          <ul className={styles.list}>
            <li><Link to="/shop?collection=new-arrivals" className={styles.link} onClick={onClose}>New Arrivals</Link></li>
            <li><Link to="/shop?collection=best-sellers" className={styles.link} onClick={onClose}>Best Sellers</Link></li>
            <li><Link to="/shop?collection=wedding" className={styles.link} onClick={onClose}>Bridal &amp; Wedding</Link></li>
            <li><Link to="/shop?collection=festive" className={styles.link} onClick={onClose}>Festive Couture</Link></li>
            <li><Link to="/shop?collection=sale" className={styles.link} onClick={onClose}>Seasonal Sale</Link></li>
          </ul>
        </div>
      </div>
    </div>
  );
}
