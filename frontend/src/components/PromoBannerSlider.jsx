import React, { useEffect, useState } from 'react';
import styles from './PromoBannerSlider.module.css';

const COUPON_SLIDE_MS = 7000;

const DEFAULT_COUPON_CARDS = [
  {
    id: 'default-happy40',
    prefix: 'FLAT',
    highlight: '40% OFF',
    suffix: '',
    scope: 'SITEWIDE',
    code: 'HAPPY40'
  },
  {
    id: 'default-bigbogo',
    prefix: 'BUY1',
    highlight: 'GET1',
    suffix: 'FREE',
    scope: 'SITEWIDE',
    code: 'BIGBOGO'
  }
];

function formatCouponCard(c, idx) {
  const valueNum = Number(c.discountValue || 0);
  const minOrderNum = Number(c.minOrderValue || 0);
  const scope = minOrderNum > 0 ? `MIN ORDER ₹${minOrderNum.toLocaleString('en-IN')}` : 'SITEWIDE';

  if (c.discountType === 'BUY_X_GET_Y') {
    return {
      id: `coupon-${c.id || idx}`,
      prefix: `BUY${c.buyXQty || 1}`,
      highlight: `GET${c.getYQty || 1}`,
      suffix: 'FREE',
      scope,
      code: c.code
    };
  }
  if (c.discountType === 'FREE_SHIPPING') {
    return {
      id: `coupon-${c.id || idx}`,
      prefix: 'FREE',
      highlight: 'SHIPPING',
      suffix: '',
      scope,
      code: c.code
    };
  }
  if (c.discountType === 'FLAT') {
    return {
      id: `coupon-${c.id || idx}`,
      prefix: 'FLAT',
      highlight: `₹${valueNum.toLocaleString('en-IN')} OFF`,
      suffix: '',
      scope,
      code: c.code
    };
  }
  return {
    id: `coupon-${c.id || idx}`,
    prefix: 'FLAT',
    highlight: `${valueNum}% OFF`,
    suffix: '',
    scope,
    code: c.code
  };
}

export default function PromoBannerSlider({ displayedCoupons = [] }) {
  const [pageIdx, setPageIdx] = useState(0);
  const [copiedCode, setCopiedCode] = useState('');

  const dynamicCards = (displayedCoupons || []).map(formatCouponCard);
  const allCards = dynamicCards.length > 0 ? dynamicCards : DEFAULT_COUPON_CARDS;

  const pages = [];
  for (let i = 0; i < allCards.length; i += 2) {
    const pair = allCards.slice(i, i + 2);
    if (pair.length === 1 && allCards.length > 2) {
      pair.push(allCards[0]);
    }
    pages.push(pair);
  }

  const safeIdx = pages.length > 0 ? pageIdx % pages.length : 0;

  useEffect(() => {
    if (pages.length <= 1) return undefined;
    const timer = setInterval(() => {
      setPageIdx((prev) => (prev + 1) % pages.length);
    }, COUPON_SLIDE_MS);
    return () => clearInterval(timer);
  }, [pages.length, safeIdx]);

  const visibleCards = pages[safeIdx] || DEFAULT_COUPON_CARDS;

  function handleCopyCode(code) {
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(code).catch(() => {});
    }
    setCopiedCode(code);
    setTimeout(() => {
      setCopiedCode((prev) => (prev === code ? '' : prev));
    }, 1800);
  }

  return (
    <section className={styles.section} aria-label="Featured Storefront Coupons">
      <div className={styles.sliderWrap}>
        <div className={styles.couponGrid}>
          {visibleCards.map((card) => (
            <button
              key={card.id}
              type="button"
              className={styles.couponCard}
              onClick={() => handleCopyCode(card.code)}
              aria-label={`${card.prefix} ${card.highlight} ${card.suffix} ${card.scope} Use Code ${card.code}`}
              title={`Click to copy code ${card.code}`}
            >
              <div className={styles.couponInner}>
                <span className={`${styles.corner} ${styles.cornerTL}`} aria-hidden="true" />
                <span className={`${styles.corner} ${styles.cornerTR}`} aria-hidden="true" />
                <span className={`${styles.corner} ${styles.cornerBL}`} aria-hidden="true" />
                <span className={`${styles.corner} ${styles.cornerBR}`} aria-hidden="true" />

                <div className={styles.offerLeft}>
                  <span className={styles.offerDark}>{card.prefix}</span>
                  <span className={styles.offerAccent}>{card.highlight}</span>
                  {card.suffix && <span className={styles.offerDark}>{card.suffix}</span>}
                </div>

                <div className={styles.divider} aria-hidden="true" />

                <div className={styles.offerRight}>
                  <span className={styles.scopeLabel}>{card.scope}</span>
                  <span className={styles.codeLine}>
                    <span className={styles.codeLabel}>USE CODE:</span>
                    <span className={styles.codeValue}>{card.code}</span>
                  </span>
                </div>

                {copiedCode === card.code && (
                  <span className={styles.copiedBadge}>Copied!</span>
                )}
              </div>
            </button>
          ))}
        </div>

        {pages.length > 1 && (
          <div className={styles.controls}>
            <button
              type="button"
              className={styles.arrowBtn}
              aria-label="Previous coupons slide"
              onClick={() => setPageIdx((i) => (i - 1 + pages.length) % pages.length)}
            >
              ‹
            </button>
            {pages.map((_, idx) => (
              <button
                key={idx}
                type="button"
                aria-label={`Show coupons slide ${idx + 1}`}
                className={`${styles.dot} ${idx === safeIdx ? styles.dotActive : ''}`}
                onClick={() => setPageIdx(idx)}
              />
            ))}
            <button
              type="button"
              className={styles.arrowBtn}
              aria-label="Next coupons slide"
              onClick={() => setPageIdx((i) => (i + 1) % pages.length)}
            >
              ›
            </button>
          </div>
        )}
      </div>
    </section>
  );
}
