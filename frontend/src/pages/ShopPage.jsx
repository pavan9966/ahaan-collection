import React, { useEffect, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { api } from '../services/api';
import FilterSidebar from '../components/FilterSidebar';
import ProductGrid from '../components/ProductGrid';
import styles from './ShopPage.module.css';

export default function ShopPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [products, setProducts] = useState([]);
  const [totalPages, setTotalPages] = useState(1);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(true);

  const [showFilters, setShowFilters] = useState(false);

  const q = searchParams.get('q') || '';
  const buildFiltersFromParams = (params) => ({
    category: params.get('category') || '',
    collection: params.get('collection') || '',
    fabric: params.get('fabric') || '',
    occasion: params.get('occasion') || '',
    workType: params.get('workType') || '',
    size: params.get('size') || '',
    colour: params.get('colour') || '',
    minPrice: params.get('minPrice') || '',
    maxPrice: params.get('maxPrice') || '',
    inStockOnly: params.get('inStockOnly') === 'true',
    sortBy: params.get('sortBy') || 'popularity',
    page: 0
  });

  const [filters, setFilters] = useState(() => buildFiltersFromParams(searchParams));

  useEffect(() => {
    setFilters(buildFiltersFromParams(searchParams));
  }, [searchParams]);

  useEffect(() => {
    setLoading(true);
    if (q) {
      api.get(`/search?q=${encodeURIComponent(q)}`)
        .then((res) => {
          setProducts(res.results || []);
          setSuggestions(res.suggestions || []);
          setTotalPages(1);
        })
        .finally(() => setLoading(false));
      return;
    }

    const params = new URLSearchParams();
    Object.entries(filters).forEach(([k, v]) => {
      if (v !== '' && v !== false && v !== null && v !== undefined) {
        params.set(k, v);
      }
    });
    api.get(`/catalog/products?${params.toString()}`)
      .then((res) => {
        setProducts(res.content || []);
        setTotalPages(res.totalPages || 1);
      })
      .finally(() => setLoading(false));
  }, [filters, q]);

  function clearFilters() {
    setSearchParams({});
    setFilters({
      category: '', collection: '', fabric: '', occasion: '', workType: '',
      size: '', colour: '', minPrice: '', maxPrice: '', inStockOnly: false,
      sortBy: 'popularity', page: 0
    });
  }

  return (
    <main className="container" style={{ marginTop: '2rem' }}>
      <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: '1rem', marginBottom: '1.5rem' }}>
        <div>
          <h1 style={{ margin: 0 }}>
            {q ? `Search Results for "${q}"` : (filters.category ? filters.category.replaceAll('-', ' ').toUpperCase() : 'All Sarees & Dresses')}
          </h1>
          <p style={{ margin: '0.25rem 0 0', color: 'var(--color-text-muted)', fontSize: '0.9rem' }}>
            {products.length} item(s) shown · Prices inclusive of GST
          </p>
        </div>

        {!q && (
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
            <button
              type="button"
              className="btn btn-outline"
              onClick={() => setShowFilters((v) => !v)}
              aria-expanded={showFilters}
              style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem', padding: '0.5rem 0.9rem', fontSize: '0.88rem' }}
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3" />
              </svg>
              {showFilters ? 'Hide Filters' : 'Filters'}
            </button>
            <label htmlFor="sort-select" style={{ fontSize: '0.88rem', fontWeight: 600 }}>Sort by:</label>
            <select
              id="sort-select"
              className="select"
              style={{ width: 'auto' }}
              value={filters.sortBy}
              onChange={(e) => setFilters({ ...filters, sortBy: e.target.value, page: 0 })}
            >
              <option value="popularity">Popularity</option>
              <option value="newest">Newest First</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
              <option value="rating">Customer Rating</option>
              <option value="discount">Highest Discount</option>
            </select>
          </div>
        )}
      </div>

      <div className={`${styles.shopGrid} ${(!q && showFilters) ? styles.shopGridWithFilters : ''}`}>
        {!q && showFilters && (
          <div style={{ width: '100%' }}>
            <FilterSidebar filters={filters} onChange={setFilters} onClear={clearFilters} />
          </div>
        )}

        <div className={styles.productsCol}>
          {loading ? (
            <p>Loading curated pieces...</p>
          ) : products.length === 0 ? (
            <div className="card" style={{ padding: '2rem', textAlign: 'center' }}>
              <h2>No matching sarees or dresses found</h2>
              <p style={{ color: 'var(--color-text-muted)' }}>
                Try clearing filters or searching for popular weaves:
              </p>
              <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', flexWrap: 'wrap', marginTop: '1rem' }}>
                {(suggestions.length > 0 ? suggestions : ['Silk Saree', 'Banarasi', 'Cotton Kurti', 'Anarkali']).map((s) => (
                  <Link key={s} to={`/shop?q=${encodeURIComponent(s)}`} className="btn btn-outline">{s}</Link>
                ))}
              </div>
            </div>
          ) : (
            <>
              <ProductGrid products={products} />
              {totalPages > 1 && (
                <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '2rem' }}>
                  <button
                    type="button"
                    className="btn btn-ghost"
                    disabled={filters.page === 0}
                    onClick={() => setFilters({ ...filters, page: filters.page - 1 })}
                  >
                    ← Previous
                  </button>
                  <span style={{ alignSelf: 'center', fontSize: '0.9rem' }}>
                    Page {filters.page + 1} of {totalPages}
                  </span>
                  <button
                    type="button"
                    className="btn btn-ghost"
                    disabled={filters.page + 1 >= totalPages}
                    onClick={() => setFilters({ ...filters, page: filters.page + 1 })}
                  >
                    Next →
                  </button>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </main>
  );
}
