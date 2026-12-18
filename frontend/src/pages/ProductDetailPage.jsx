import React, { useEffect, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { api } from '../services/api';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { useWishlist } from '../context/WishlistContext';
import ImageGallery from '../components/ImageGallery';
import SizeGuideModal from '../components/SizeGuideModal';
import CustomStitchingModal from '../components/CustomStitchingModal';
import ReviewSection from '../components/ReviewSection';
import ProductGrid from '../components/ProductGrid';
import styles from './ProductDetailPage.module.css';

export default function ProductDetailPage() {
  const { slug } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const { addToCart } = useCart();
  const { isWishlisted, toggleWishlist } = useWishlist();

  const [product, setProduct] = useState(null);
  const [related, setRelated] = useState([]);
  const [selectedVariant, setSelectedVariant] = useState(null);
  const [qty, setQty] = useState(1);
  const [fallPico, setFallPico] = useState(false);
  const [petticoat, setPetticoat] = useState(false);
  const [customStitching, setCustomStitching] = useState(false);
  const [stitchingNotes, setStitchingNotes] = useState('');
  const [sizeGuideOpen, setSizeGuideOpen] = useState(false);
  const [stitchModalOpen, setStitchModalOpen] = useState(false);
  const [pincode, setPincode] = useState('');
  const [pincodeResult, setPincodeResult] = useState(null);
  const [notifyEmail, setNotifyEmail] = useState('');
  const [notifyMsg, setNotifyMsg] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
    setProduct(null);
    api.get(`/catalog/products/${slug}`).then((res) => {
      setProduct(res.product);
      setRelated(res.related || []);
      if (res.product.variants?.length) {
        setSelectedVariant(res.product.variants[0]);
      }
      document.title = res.product.seoTitle || `${res.product.name} | Ahaan Collection`;
    }).catch((err) => setError(err.message || 'Failed to load product.'));
  }, [slug]);

  if (!product) {
    return (
      <main className="container" style={{ padding: '3rem 0' }}>
        {error ? (
          <div className="alert alert-error">
            {error} <Link to="/shop" style={{ textDecoration: 'underline', marginLeft: '0.5rem' }}>Back to Shop</Link>
          </div>
        ) : (
          <p>Loading product...</p>
        )}
      </main>
    );
  }

  const available = selectedVariant ? Math.max(0, selectedVariant.stock - selectedVariant.reservedStock) : 0;
  const price = selectedVariant ? selectedVariant.price : product.basePrice;
  const discountPct = product.mrp > price ? Math.round(((product.mrp - price) / product.mrp) * 100) : 0;

  async function handleAddToCart(goToCheckout = false) {
    setError('');
    try {
      await addToCart({
        variantId: selectedVariant.id,
        quantity: qty,
        fallPicoSelected: fallPico,
        petticoatSelected: petticoat,
        customStitchingSelected: customStitching,
        stitchingNotes
      });
      if (goToCheckout) navigate(user ? '/checkout' : '/login?redirect=/checkout');
    } catch (err) {
      setError(err.message);
    }
  }

  async function checkPincode(e) {
    e.preventDefault();
    if (!pincode.trim()) return;
    try {
      const res = await api.get(`/shipping/pincode/${pincode.trim()}?orderValue=${price}`);
      setPincodeResult(res);
    } catch (err) {
      setPincodeResult({ serviceable: false, message: err.message });
    }
  }

  async function handleNotifyMe(e) {
    e.preventDefault();
    try {
      const res = await api.post(`/catalog/variants/${selectedVariant.id}/notify-me`, { email: notifyEmail });
      setNotifyMsg(res.message);
      setNotifyEmail('');
    } catch (err) {
      setError(err.message);
    }
  }

  const jsonLd = {
    '@context': 'https://schema.org',
    '@type': 'Product',
    name: product.name,
    sku: selectedVariant?.sku,
    description: product.description,
    brand: { '@type': 'Brand', name: product.brand || 'Ahaan Collection' },
    offers: {
      '@type': 'Offer',
      priceCurrency: 'INR',
      price: price,
      availability: available > 0 ? 'https://schema.org/InStock' : 'https://schema.org/OutOfStock'
    }
  };

  return (
    <main className="container" style={{ marginTop: '1.5rem' }}>
      <script type="application/ld+json">{JSON.stringify(jsonLd)}</script>
      <nav aria-label="Breadcrumb" style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
        <Link to="/">Home</Link> / <Link to="/shop">Shop</Link> / <span>{product.name}</span>
      </nav>

      <div className={styles.layout}>
        <ImageGallery media={product.media} productName={product.name} />

        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
            <span style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
              SKU: {selectedVariant?.sku} · {product.brand}
            </span>
            {product.newlyAdded && (
              <span className="badge" style={{ background: 'var(--color-success)', color: '#fff' }}>
                Newly Added
              </span>
            )}
          </div>
          <h1 style={{ marginTop: '0.35rem' }}>{product.name}</h1>

          <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.75rem', marginBottom: '0.35rem' }}>
            <span style={{ fontSize: '1.65rem', fontWeight: 700, color: 'var(--color-primary)' }}>
              ₹{Number(price).toLocaleString('en-IN')}
            </span>
            {discountPct > 0 && (
              <>
                <span style={{ textDecoration: 'line-through', color: 'var(--color-text-muted)' }}>
                  ₹{Number(product.mrp).toLocaleString('en-IN')}
                </span>
                <span className="badge">{discountPct}% OFF</span>
              </>
            )}
          </div>
          <p style={{ fontSize: '0.82rem', color: 'var(--color-text-muted)', marginTop: 0 }}>
            Price inclusive of {product.gstRate}% GST.
          </p>

          {error && <div className="alert alert-error">{error}</div>}

          <div>
            <strong>Select Variant ({product.productType === 'SAREE' ? 'Colour' : 'Size / Colour'}):</strong>
            <div className={styles.swatches}>
              {(product.variants || []).map((v) => (
                <button
                  key={v.id}
                  type="button"
                  className={`${styles.swatchBtn} ${selectedVariant?.id === v.id ? styles.swatchActive : ''}`}
                  onClick={() => setSelectedVariant(v)}
                >
                  {v.colourHex && (
                    <span style={{ width: 14, height: 14, borderRadius: '50%', background: v.colourHex, border: '1px solid #ccc' }} />
                  )}
                  <span>{v.colour} {v.size !== 'FREE_SIZE' ? `(${v.size})` : ''}</span>
                </button>
              ))}
            </div>
            {product.productType === 'DRESS' && (
              <button type="button" className="btn btn-ghost" style={{ padding: '0.3rem 0.7rem', fontSize: '0.85rem', marginBottom: '0.75rem' }} onClick={() => setSizeGuideOpen(true)}>
                📏 View Dress Size Chart
              </button>
            )}
          </div>

          <div style={{ marginBottom: '1rem', fontWeight: 600, color: available > 0 ? 'var(--color-success)' : 'var(--color-danger)' }}>
            {available > 0 ? `In Stock (${available} available)` : 'Currently Out of Stock'}
          </div>

          {available > 0 ? (
            <>
              <div className="card" style={{ padding: '0.9rem', marginBottom: '1rem', background: 'var(--color-bg)' }}>
                <strong style={{ display: 'block', marginBottom: '0.5rem' }}>Customisation &amp; Add-ons</strong>
                {product.productType === 'SAREE' && product.fallPicoAvailable && (
                  <label style={{ display: 'flex', gap: '0.5rem', fontSize: '0.9rem', marginBottom: '0.35rem' }}>
                    <input type="checkbox" checked={fallPico} onChange={(e) => setFallPico(e.target.checked)} />
                    Add Fall &amp; Pico Finishing (+₹199 · Non-returnable)
                  </label>
                )}
                {product.productType === 'SAREE' && (
                  <label style={{ display: 'flex', gap: '0.5rem', fontSize: '0.9rem', marginBottom: '0.35rem' }}>
                    <input type="checkbox" checked={petticoat} onChange={(e) => setPetticoat(e.target.checked)} />
                    Add Matching Satin/Cotton Petticoat (+₹499)
                  </label>
                )}
                <label style={{ display: 'flex', gap: '0.5rem', fontSize: '0.9rem' }}>
                  <input
                    type="checkbox"
                    checked={customStitching}
                    onChange={(e) => {
                      setCustomStitching(e.target.checked);
                      if (e.target.checked) setStitchModalOpen(true);
                    }}
                  />
                  Custom Blouse / Dress Stitching (+₹799 · +6 days delivery · Non-returnable)
                </label>
                {stitchingNotes && (
                  <div style={{ fontSize: '0.8rem', color: 'var(--color-primary)', marginTop: '0.35rem' }}>
                    Saved measurements: {stitchingNotes}
                  </div>
                )}
              </div>

              <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center', marginBottom: '1.25rem' }}>
                <select className="select" style={{ width: '80px' }} value={qty} onChange={(e) => setQty(Number(e.target.value))} aria-label="Quantity">
                  {[1, 2, 3, 4, 5].filter((n) => n <= available).map((n) => <option key={n} value={n}>{n}</option>)}
                </select>
                <button type="button" className="btn btn-primary" style={{ flex: 1 }} onClick={() => handleAddToCart(false)}>
                  Add to Bag
                </button>
                <button type="button" className="btn btn-outline" onClick={() => handleAddToCart(true)}>
                  Buy Now
                </button>
                <button
                  type="button"
                  className={`btn ${isWishlisted(product.id) ? 'btn-primary' : 'btn-ghost'}`}
                  aria-pressed={isWishlisted(product.id)}
                  onClick={async () => {
                    const res = await toggleWishlist(product.id);
                    if (res?.requiresAuth) navigate(`/login?redirect=/product/${product.slug}`);
                  }}
                >
                  {isWishlisted(product.id) ? '♥ Wishlisted' : '♡ Wishlist'}
                </button>
              </div>
            </>
          ) : (
            <form onSubmit={handleNotifyMe} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
              <input
                type="email"
                className="input"
                placeholder="Enter email for back-in-stock alert"
                value={notifyEmail}
                onChange={(e) => setNotifyEmail(e.target.value)}
                required
              />
              <button type="submit" className="btn btn-primary">Notify Me</button>
            </form>
          )}
          {notifyMsg && <div className="alert alert-success">{notifyMsg}</div>}

          <form onSubmit={checkPincode} style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.5rem' }}>
            <input
              className="input"
              placeholder="Check delivery & COD pincode (e.g. 560001)"
              value={pincode}
              onChange={(e) => setPincode(e.target.value)}
              maxLength={6}
            />
            <button type="submit" className="btn btn-ghost">Check</button>
          </form>
          {pincodeResult && (
            <p style={{ fontSize: '0.85rem', color: pincodeResult.serviceable ? 'var(--color-success)' : 'var(--color-danger)', marginTop: 0 }}>
              {pincodeResult.message} {pincodeResult.serviceable && (pincodeResult.codAvailable ? '· COD Available' : '· Prepaid Only')}
            </p>
          )}

          <p style={{ fontSize: '0.92rem', lineHeight: 1.6 }}>{product.description}</p>

          <table className={styles.specTable}>
            <tbody>
              <tr><th>Fabric</th><td>{product.fabric}</td></tr>
              <tr><th>Occasion &amp; Work</th><td>{product.occasion} · {product.workType}</td></tr>
              <tr><th>Dimensions</th><td>{product.dimensions}</td></tr>
              {product.productType === 'SAREE' ? (
                <>
                  <tr><th>Saree Length</th><td>{product.sareeLengthMeters} meters</td></tr>
                  <tr><th>Blouse Piece</th><td>{product.blousePieceIncluded ? `Included (${product.blouseLengthMeters} m)` : 'Not Included'}</td></tr>
                </>
              ) : (
                <>
                  <tr><th>Fit Type</th><td>{product.fitType}</td></tr>
                  <tr><th>Dress Length</th><td>{product.dressLength}</td></tr>
                </>
              )}
              <tr><th>Care Instructions</th><td>{product.careInstructions}</td></tr>
            </tbody>
          </table>

          <p style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', fontStyle: 'italic' }}>
            Note: Actual product colour may vary slightly due to photographic lighting and screen calibration.
          </p>

          <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.75rem' }}>
            <a
              className="btn btn-ghost"
              href={`https://wa.me/?text=${encodeURIComponent(product.name + ' - ' + window.location.href)}`}
              target="_blank"
              rel="noreferrer"
            >
              Share on WhatsApp
            </a>
            <button
              type="button"
              className="btn btn-ghost"
              onClick={() => { navigator.clipboard?.writeText(window.location.href); alert('Link copied!'); }}
            >
              Copy Link
            </button>
          </div>
        </div>
      </div>

      <ReviewSection productId={product.id} />

      {related.length > 0 && (
        <section style={{ marginTop: '3rem' }} aria-label="Related Products">
          <h2>Related Products</h2>
          <ProductGrid products={related} />
        </section>
      )}

      <SizeGuideModal open={sizeGuideOpen} onClose={() => setSizeGuideOpen(false)} />
      <CustomStitchingModal
        open={stitchModalOpen}
        onClose={() => setStitchModalOpen(false)}
        onSave={(notes) => setStitchingNotes(notes)}
        initialNotes={stitchingNotes}
      />
    </main>
  );
}
