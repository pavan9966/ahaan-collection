import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { resolveMediaUrl } from '../utils/mediaUrl';
import heroBridalImg from '../assets/banners/hero-bridal-saree.jpg';
import heroFestiveSilkImg from '../assets/hero/hero-festive-silk.jpg';
import heroHandloomWeaveImg from '../assets/hero/hero-handloom-weave.jpg';
import styles from './HeroBanner.module.css';

const AUTO_SLIDE_MS = 10000;

export const HERO_THEME_PRESETS = [
  { label: 'Deep Crimson', value: '#5e1322' },
  { label: 'Royal Burgundy', value: '#4a0e2e' },
  { label: 'Antique Gold', value: '#6b440c' },
  { label: 'Emerald Teal', value: '#0f4c3a' },
  { label: 'Midnight Plum', value: '#2d1945' }
];

function buildHeroThemeVars(hex) {
  const clean = /^#[0-9a-fA-F]{6}$/.test(hex || '') ? hex : '#5e1322';
  let r = parseInt(clean.slice(1, 3), 16);
  let g = parseInt(clean.slice(3, 5), 16);
  let b = parseInt(clean.slice(5, 7), 16);

  // Keep overly bright custom colors dark enough so white hero typography remains crisp
  const luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
  if (luminance > 0.52) {
    const scale = 0.52 / luminance;
    r = Math.round(r * scale);
    g = Math.round(g * scale);
    b = Math.round(b * scale);
  }

  const dark = `rgb(${Math.round(r * 0.55)}, ${Math.round(g * 0.55)}, ${Math.round(b * 0.55)})`;
  const base = `rgb(${r}, ${g}, ${b})`;
  const light = `rgb(${Math.min(255, Math.round(r * 1.22))}, ${Math.min(255, Math.round(g * 1.22))}, ${Math.min(255, Math.round(b * 1.22))})`;

  return {
    '--hero-theme-dark': dark,
    '--hero-theme-base': base,
    '--hero-theme-light': light,
    '--hero-theme-rgb': `${r}, ${g}, ${b}`
  };
}

const LOCAL_FALLBACK_SLIDES = [
  {
    id: 'local-1',
    kicker: 'Festive & Bridal 2026',
    title: 'Handwoven Bridal Kanjeevarams & Banarasis',
    content: 'Discover heirloom pure silk weaves and contemporary designer dresses crafted by master Indian artisans.',
    imageUrl: heroBridalImg,
    alt: 'Maroon and gold zari handwoven bridal silk saree',
    linkUrl: '/shop?category=sarees',
    themeColor: '#5e1322'
  },
  {
    id: 'local-2',
    kicker: 'Heritage Silk Edit',
    title: 'Timeless Zari Drapes & Festive Couture',
    content: 'Celebrate every occasion with authentic Varanasi brocades, tailored Anarkalis, and custom blouse stitching.',
    imageUrl: heroFestiveSilkImg,
    alt: 'Festive Indian silk saree with traditional border',
    linkUrl: '/shop?collection=festive',
    themeColor: '#4a0e2e'
  },
  {
    id: 'local-3',
    kicker: 'Artisan Looms',
    title: 'Pure Mulberry Silk Crafted on Traditional Looms',
    content: 'Each weave is hand-finished with complimentary fall & pico on orders above ₹1,999.',
    imageUrl: heroHandloomWeaveImg,
    alt: 'Kanchipuram handloom silk saree weaving in progress',
    linkUrl: '/shop?category=kanjeevaram-sarees',
    themeColor: '#5e1322'
  }
];

export default function HeroBanner({ heroSliders = [], previewSlide = null }) {
  const [heroIdx, setHeroIdx] = useState(0);
  const isPreview = Boolean(previewSlide);

  const slides = isPreview
    ? [{
        id: 'preview',
        kicker: (previewSlide.badgeText || '').trim(),
        title: (previewSlide.title || '').trim(),
        content: (previewSlide.content || '').trim(),
        imageUrl: resolveMediaUrl(previewSlide.imageUrl, heroBridalImg),
        alt: (previewSlide.title || '').trim() || 'Hero slide preview',
        linkUrl: (previewSlide.linkUrl || '').trim(),
        themeColor: previewSlide.themeColor || '#5e1322',
        imageOnly: Boolean(previewSlide.imageOnly ?? previewSlide.image_only)
      }]
    : (heroSliders.length > 0
      ? heroSliders.map((s, idx) => ({
          id: s.id || `cms-${idx}`,
          kicker: (s.badgeText || '').trim(),
          title: s.title || LOCAL_FALLBACK_SLIDES[idx % LOCAL_FALLBACK_SLIDES.length].title,
          content: s.content || LOCAL_FALLBACK_SLIDES[idx % LOCAL_FALLBACK_SLIDES.length].content,
          imageUrl: resolveMediaUrl(s.imageUrl, LOCAL_FALLBACK_SLIDES[idx % LOCAL_FALLBACK_SLIDES.length].imageUrl),
          alt: s.title || LOCAL_FALLBACK_SLIDES[idx % LOCAL_FALLBACK_SLIDES.length].alt,
          linkUrl: s.linkUrl || '/shop',
          themeColor: s.themeColor || '#5e1322',
          imageOnly: Boolean(s.imageOnly ?? s.image_only)
        }))
      : LOCAL_FALLBACK_SLIDES);

  useEffect(() => {
    if (isPreview || slides.length <= 1) return undefined;
    const timer = setInterval(() => {
      setHeroIdx((prev) => (prev + 1) % slides.length);
    }, AUTO_SLIDE_MS);
    return () => clearInterval(timer);
  }, [isPreview, slides.length, heroIdx]);

  const safeIdx = heroIdx % slides.length;
  const activeSlide = slides[safeIdx];
  const themeStyle = buildHeroThemeVars(activeSlide.themeColor);

  return (
    <section
      className={activeSlide.imageOnly ? `${styles.hero} ${styles.heroImageOnly}` : styles.hero}
      style={activeSlide.imageOnly ? undefined : themeStyle}
      aria-label={isPreview ? 'Hero Banner Live Preview' : 'Ahaan Collection Featured Showcase'}
    >
      {activeSlide.imageOnly ? (
        <div className={styles.heroMediaFull}>
          <img
            src={activeSlide.imageUrl}
            alt={activeSlide.alt}
            className={styles.heroImgFull}
            onError={(e) => {
              e.currentTarget.onerror = null;
              e.currentTarget.src = heroBridalImg;
            }}
          />
        </div>
      ) : (
        <>
          <div className={styles.heroContent}>
            {activeSlide.kicker && <span className={styles.heroKicker}>{activeSlide.kicker}</span>}
            {activeSlide.title && <h1 className={styles.heroTitle}>{activeSlide.title}</h1>}
            {activeSlide.content && <p className={styles.heroSub}>{activeSlide.content}</p>}
            {(!isPreview || activeSlide.linkUrl) && (
              <div className={styles.heroActions} style={isPreview ? { pointerEvents: 'none' } : undefined}>
                {!isPreview && (
                  <>
                    <Link to="/shop?category=sarees" className="btn btn-primary">Shop Sarees</Link>
                    <Link to="/shop?category=dresses" className="btn btn-outline" style={{ color: '#fff', borderColor: '#fff' }}>Shop Dresses</Link>
                  </>
                )}
                <Link to={activeSlide.linkUrl || '/shop'} className="btn btn-ghost" style={{ color: '#f9eed2' }}>Explore Collection →</Link>
              </div>
            )}
          </div>

          <div className={styles.heroMedia}>
            <img
              src={activeSlide.imageUrl}
              alt={activeSlide.alt}
              className={styles.heroImg}
              onError={(e) => {
                e.currentTarget.onerror = null;
                e.currentTarget.src = heroBridalImg;
              }}
            />
            <div className={styles.heroMediaFade} />
          </div>
        </>
      )}

      {!isPreview && slides.length > 1 && (
        <div className={styles.heroControls}>
          <button
            type="button"
            className={styles.heroArrow}
            aria-label="Previous hero banner"
            onClick={() => setHeroIdx((i) => (i - 1 + slides.length) % slides.length)}
          >
            ‹
          </button>
          {slides.map((s, idx) => (
            <button
              key={s.id}
              type="button"
              aria-label={`Show banner ${idx + 1}`}
              className={`${styles.heroDot} ${idx === safeIdx ? styles.heroDotActive : ''}`}
              onClick={() => setHeroIdx(idx)}
            />
          ))}
          <button
            type="button"
            className={styles.heroArrow}
            aria-label="Next hero banner"
            onClick={() => setHeroIdx((i) => (i + 1) % slides.length)}
          >
            ›
          </button>
        </div>
      )}
    </section>
  );
}
