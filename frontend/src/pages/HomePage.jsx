import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../services/api';
import ProductGrid from '../components/ProductGrid';
import QuickPickShowcase from '../components/QuickPickShowcase';
import HeroBanner from '../components/HeroBanner';
import PromoBannerSlider from '../components/PromoBannerSlider';
import { resolveMediaUrl } from '../utils/mediaUrl';
import journalSilkCareImg from '../assets/banners/journal-silk-care.jpg';
import heritageSareesImg from '../assets/categories/heritage-sarees.jpg';
import designerDressesImg from '../assets/categories/designer-dresses.jpg';
import weddingEditImg from '../assets/categories/wedding-edit.jpg';
import catKanjeevaramImg from '../assets/landing/cat-kanjeevaram.jpg';
import catBanarasiImg from '../assets/landing/cat-banarasi.jpg';
import catCottonImg from '../assets/landing/cat-cotton.jpg';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './HomePage.module.css';

const CATEGORY_CARDS = [
  { label: 'Kanjeevaram Sarees', to: '/shop?category=kanjeevaram-sarees', img: catKanjeevaramImg, alt: 'Kanjeevaram Pure Silk Sarees' },
  { label: 'Banarasi Sarees', to: '/shop?category=banarasi-sarees', img: catBanarasiImg, alt: 'Banarasi Zari Brocade Sarees' },
  { label: 'Heritage Silk', to: '/shop?category=silk-sarees', img: heritageSareesImg, alt: 'Heritage Silk Sarees' },
  { label: 'Cotton Sarees', to: '/shop?category=cotton-sarees', img: catCottonImg, alt: 'Handloom Cotton Sarees' },
  { label: 'Designer Dresses', to: '/shop?category=dresses', img: designerDressesImg, alt: 'Designer Ethnic & Party Dresses' },
  { label: 'Wedding Edits', to: '/shop?collection=wedding', img: weddingEditImg, alt: 'Bridal & Wedding Edits' }
];

const SUBCATEGORY_PILLS = [
  { label: 'Georgette Sarees', to: '/shop?category=georgette-sarees' },
  { label: 'Chiffon Sarees', to: '/shop?category=chiffon-sarees' },
  { label: 'Designer Sarees', to: '/shop?category=designer-sarees' },
  { label: 'Ethnic Dresses', to: '/shop?category=ethnic-dresses' },
  { label: 'Party Dresses', to: '/shop?category=party-dresses' },
  { label: 'Casual Dresses', to: '/shop?category=casual-dresses' },
  { label: 'Kurtis', to: '/shop?category=kurtis' },
  { label: 'Gowns', to: '/shop?category=gowns' },
  { label: 'Seasonal Sale', to: '/shop?collection=sale' }
];

export default function HomePage() {
  const [heroSliders, setHeroSliders] = useState([]);
  const [displayedCoupons, setDisplayedCoupons] = useState([]);
  const [newArrivals, setNewArrivals] = useState([]);
  const [bestSellers, setBestSellers] = useState([]);
  const [weddingEdits, setWeddingEdits] = useState([]);
  const [festiveEdit, setFestiveEdit] = useState([]);
  const [recentlyViewed, setRecentlyViewed] = useState([]);
  const [blogPosts, setBlogPosts] = useState([]);
  const [journalIndex, setJournalIndex] = useState(0);
  const [journalPaused, setJournalPaused] = useState(false);

  useEffect(() => {
    const loadHomeCms = () => {
      api.get('/cms/home').then((res) => {
        if (res.heroSliders?.length) setHeroSliders(res.heroSliders);
        setDisplayedCoupons(res.displayedCoupons || []);
        setBlogPosts(res.blogPosts || []);
      }).catch(() => {});
    };

    loadHomeCms();
    window.addEventListener('ahaan-cms-updated', loadHomeCms);

    api.get('/catalog/products?collection=new-arrivals&pageSize=4').then((res) => setNewArrivals(res.content || [])).catch(() => {});
    api.get('/catalog/products?collection=best-sellers&pageSize=4').then((res) => setBestSellers(res.content || [])).catch(() => {});
    api.get('/catalog/products?collection=wedding&pageSize=4').then((res) => setWeddingEdits(res.content || [])).catch(() => {});
    api.get('/catalog/products?collection=festive&pageSize=4').then((res) => setFestiveEdit(res.content || [])).catch(() => {});
    api.get('/catalog/recently-viewed').then(setRecentlyViewed).catch(() => {});

    return () => {
      window.removeEventListener('ahaan-cms-updated', loadHomeCms);
    };
  }, []);

  useEffect(() => {
    setJournalIndex(0);
  }, [blogPosts.length]);

  useEffect(() => {
    if (blogPosts.length <= 1 || journalPaused) return undefined;
    const timer = setInterval(() => {
      setJournalIndex((prev) => (prev + 1) % blogPosts.length);
    }, 5000);
    return () => clearInterval(timer);
  }, [blogPosts.length, journalPaused]);

  const activeJournalPost = blogPosts[journalIndex] || blogPosts[0];

  return (
    <main className="container">
      <HeroBanner heroSliders={heroSliders} />

      <QuickPickShowcase />

      <section className={styles.section}>
        <div className={styles.sectionHeader}>
          <h2 className={styles.sectionTitle}>Shop by Category</h2>
          <Link to="/shop" className={styles.sectionLink}>View All →</Link>
        </div>
        <div className={styles.catGrid}>
          {CATEGORY_CARDS.map((cat) => (
            <Link key={cat.label} to={cat.to} className={styles.catCard}>
              <img
                src={cat.img}
                alt={cat.alt}
                loading="lazy"
                onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
              />
              <span className={styles.catLabel}>{cat.label}</span>
            </Link>
          ))}
        </div>
        <div className={styles.pillStrip} aria-label="Browse All Subcategories">
          {SUBCATEGORY_PILLS.map((sub) => (
            <Link key={sub.to} to={sub.to} className={styles.catPill}>
              {sub.label}
            </Link>
          ))}
        </div>
      </section>

      {newArrivals.length > 0 && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>New Arrivals</h2>
            <Link to="/shop?collection=new-arrivals" className={styles.sectionLink}>Explore New Arrivals →</Link>
          </div>
          <ProductGrid products={newArrivals} showQuickView />
        </section>
      )}

      {bestSellers.length > 0 && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>Best Sellers</h2>
            <Link to="/shop?collection=best-sellers" className={styles.sectionLink}>Explore Best Sellers →</Link>
          </div>
          <ProductGrid products={bestSellers} showQuickView />
        </section>
      )}

      <PromoBannerSlider displayedCoupons={displayedCoupons} />

      {weddingEdits.length > 0 && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>Wedding Edits</h2>
            <Link to="/shop?collection=wedding" className={styles.sectionLink}>Explore Wedding Edits →</Link>
          </div>
          <ProductGrid products={weddingEdits} showQuickView />
        </section>
      )}

      {festiveEdit.length > 0 && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>Festive &amp; Celebration</h2>
            <Link to="/shop?collection=festive" className={styles.sectionLink}>Explore Festive →</Link>
          </div>
          <ProductGrid products={festiveEdit} showQuickView />
        </section>
      )}

      {recentlyViewed.length > 0 && (
        <section className={styles.section}>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>Recently Viewed</h2>
          </div>
          <ProductGrid products={recentlyViewed} showQuickView />
        </section>
      )}

      {blogPosts.length > 0 && activeJournalPost && (
        <section
          className={styles.section}
          onMouseEnter={() => setJournalPaused(true)}
          onMouseLeave={() => setJournalPaused(false)}
        >
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>The Ahaan Collection Journal</h2>
            <Link to="/page/about" className={styles.sectionLink}>Our Craft Story →</Link>
          </div>
          <div className={`card ${styles.journalCard}`}>
            {activeJournalPost.imageUrl?.trim() ? (
              <img
                src={resolveMediaUrl(activeJournalPost.imageUrl, journalSilkCareImg)}
                alt={activeJournalPost.title}
                onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = journalSilkCareImg; }}
                className={styles.journalImg}
              />
            ) : (
              <div className={styles.journalQuotePanel} aria-hidden="true">
                <span className={styles.journalQuoteMark}>“</span>
              </div>
            )}
            <div className={styles.journalBody}>
              <h3 style={{ fontSize: '1.5rem' }}>{activeJournalPost.title}</h3>
              <p style={{ color: 'var(--color-text-muted)', whiteSpace: 'pre-line', lineHeight: 1.7 }}>
                {activeJournalPost.content}
              </p>
              {blogPosts.length > 1 && (
                <div className={styles.journalControls}>
                  <button
                    type="button"
                    className={styles.journalNavBtn}
                    aria-label="Previous journal post"
                    onClick={() => setJournalIndex((prev) => (prev - 1 + blogPosts.length) % blogPosts.length)}
                  >
                    ‹
                  </button>
                  <div className={styles.journalDots} role="tablist" aria-label="Journal posts">
                    {blogPosts.map((post, idx) => (
                      <button
                        key={post.id || post.slug || idx}
                        type="button"
                        role="tab"
                        aria-selected={idx === journalIndex}
                        aria-label={`View journal post ${idx + 1}: ${post.title}`}
                        className={`${styles.journalDot} ${idx === journalIndex ? styles.journalDotActive : ''}`}
                        onClick={() => setJournalIndex(idx)}
                      />
                    ))}
                  </div>
                  <button
                    type="button"
                    className={styles.journalNavBtn}
                    aria-label="Next journal post"
                    onClick={() => setJournalIndex((prev) => (prev + 1) % blogPosts.length)}
                  >
                    ›
                  </button>
                </div>
              )}
            </div>
          </div>
        </section>
      )}
    </main>
  );
}
