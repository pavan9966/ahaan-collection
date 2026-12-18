import React from 'react';
import { Link } from 'react-router-dom';
import qpUnder999Img from '../assets/landing/qp-under-999.jpg';
import qpUnder1499Img from '../assets/landing/qp-under-1499.jpg';
import qpOfficeWearImg from '../assets/landing/qp-office-wear.jpg';
import qpDailyWearImg from '../assets/landing/qp-daily-wear.jpg';
import qpWeddingImg from '../assets/landing/qp-wedding.jpg';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './QuickPickShowcase.module.css';

const QUICK_PICKS = [
  { label: 'Under 999', to: '/shop?maxPrice=999', img: qpUnder999Img, alt: 'Sarees and Kurtis under Rs. 999' },
  { label: 'Under 1499', to: '/shop?maxPrice=1499', img: qpUnder1499Img, alt: 'Sarees and Dresses under Rs. 1,499' },
  { label: 'Office Wear', to: '/shop?occasion=Casual&fabric=Cotton', img: qpOfficeWearImg, alt: 'Office wear cotton sarees and kurtis' },
  { label: 'Daily Wear', to: '/shop?occasion=Casual', img: qpDailyWearImg, alt: 'Daily wear comfortable sarees and dresses' },
  { label: 'Wedding', to: '/shop?occasion=Wedding', img: qpWeddingImg, alt: 'Wedding and bridal silk sarees' }
];

export default function QuickPickShowcase() {
  return (
    <section className={styles.wrapper} aria-label="Curated Budget and Occasion Picks">
      <div className={styles.tilesWrap}>
        <div className={styles.tilesRow}>
          {QUICK_PICKS.map((tile) => (
            <Link key={tile.label} to={tile.to} className={styles.tileCard}>
              <div className={styles.tileImgWrap}>
                <img
                  src={tile.img}
                  alt={tile.alt}
                  loading="lazy"
                  className={styles.tileImg}
                  onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                />
              </div>
              <span className={styles.tileLabel}>{tile.label}</span>
            </Link>
          ))}
        </div>
      </div>
    </section>
  );
}
