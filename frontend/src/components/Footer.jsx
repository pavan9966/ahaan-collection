import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../services/api';
import styles from './Footer.module.css';

const DEFAULT_STATIC_PAGES = [
  { slug: 'about', title: 'About Ahaan Collection' },
  { slug: 'shipping-policy', title: 'Shipping Policy' },
  { slug: 'return-policy', title: 'Return & Exchange' },
  { slug: 'privacy-policy', title: 'Privacy Policy' },
  { slug: 'terms', title: 'Terms & Conditions' },
  { slug: 'faq', title: 'FAQ' },
];

export default function Footer() {
  const [staticPages, setStaticPages] = useState(DEFAULT_STATIC_PAGES);

  const loadStaticPages = useCallback(() => {
    api.get('/cms/pages')
      .then((data) => {
        if (Array.isArray(data) && data.length > 0) {
          const validPages = data.filter((item) => item && item.slug && item.title);
          if (validPages.length > 0) {
            setStaticPages(validPages);
            return;
          }
        }
        setStaticPages(DEFAULT_STATIC_PAGES);
      })
      .catch(() => {
        // Keep existing or default links if offline
      });
  }, []);

  useEffect(() => {
    loadStaticPages();
    const handleCmsUpdated = () => loadStaticPages();
    window.addEventListener('ahaan-cms-updated', handleCmsUpdated);
    return () => {
      window.removeEventListener('ahaan-cms-updated', handleCmsUpdated);
    };
  }, [loadStaticPages]);

  return (
    <footer className={styles.footer}>
      <div className="container">
        <div className={styles.grid}>
          <div>
            <h3 className={styles.heading}>AHAAN COLLECTION</h3>
            <p style={{ fontSize: '0.88rem', lineHeight: 1.6 }}>
              Handwoven heritage sarees and contemporary designer dresses crafted with authentic Indian textiles.
            </p>
          </div>
          <div>
            <h3 className={styles.heading}>Shop</h3>
            <ul className={styles.links}>
              <li><Link to="/shop?category=sarees">Heritage Sarees</Link></li>
              <li><Link to="/shop?category=dresses">Designer Dresses</Link></li>
              <li><Link to="/shop?collection=wedding">Bridal &amp; Wedding</Link></li>
              <li><Link to="/shop?collection=festive">Festive Edit</Link></li>
            </ul>
          </div>
          <div>
            <h3 className={styles.heading}>Policies &amp; Care</h3>
            <ul className={styles.links}>
              {staticPages.map((page) => (
                <li key={page.slug}>
                  <Link to={`/page/${page.slug}`}>{page.title}</Link>
                </li>
              ))}
            </ul>
          </div>
          <div>
            <h3 className={styles.heading}>Customer Care</h3>
            <ul className={styles.links}>
              <li><Link to="/track-order">Track Order</Link></li>
              <li><Link to="/support">Contact &amp; Support Tickets</Link></li>
              <li><a href="https://wa.me/919845012345" target="_blank" rel="noreferrer">WhatsApp</a></li>
              <li>Email: care@ahaancollection.com</li>
              <li>Phone: +91-80-4123-5678</li>
            </ul>
          </div>
        </div>
        <div className={styles.bottom}>
          <span>© 2026 Ahaan Collection Heritage Sarees &amp; Dresses. All prices inclusive of GST.</span>
          <span>designed and developed by MICRO INFO WEB</span>
        </div>
      </div>
    </footer>
  );
}
