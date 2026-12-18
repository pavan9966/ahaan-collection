import React from 'react';
import styles from './FilterSidebar.module.css';

export default function FilterSidebar({ filters, onChange, onClear }) {
  function setField(key, val) {
    onChange({ ...filters, [key]: val, page: 0 });
  }

  return (
    <aside className={styles.sidebar} aria-label="Product Filters">
      <div className={styles.heading}>
        <h2 style={{ fontSize: '1.25rem', margin: 0 }}>Filters</h2>
        <button type="button" className={styles.clearBtn} onClick={onClear}>Clear All</button>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-fabric">Fabric</label>
        <select id="filter-fabric" className="select" value={filters.fabric || ''} onChange={(e) => setField('fabric', e.target.value)}>
          <option value="">All Fabrics</option>
          <option value="Silk">Silk</option>
          <option value="Cotton">Cotton</option>
          <option value="Georgette">Georgette</option>
          <option value="Chiffon">Chiffon</option>
          <option value="Velvet">Velvet</option>
          <option value="Linen">Linen</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-occasion">Occasion</label>
        <select id="filter-occasion" className="select" value={filters.occasion || ''} onChange={(e) => setField('occasion', e.target.value)}>
          <option value="">All Occasions</option>
          <option value="Wedding">Wedding</option>
          <option value="Festive">Festive</option>
          <option value="Party">Party</option>
          <option value="Casual">Casual</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-work">Work Type</label>
        <select id="filter-work" className="select" value={filters.workType || ''} onChange={(e) => setField('workType', e.target.value)}>
          <option value="">All Work</option>
          <option value="Zari">Zari</option>
          <option value="Embroidery">Embroidery</option>
          <option value="Print">Print</option>
          <option value="Minimal">Minimal</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-pattern">Pattern</label>
        <select id="filter-pattern" className="select" value={filters.pattern || ''} onChange={(e) => setField('pattern', e.target.value)}>
          <option value="">All Patterns</option>
          <option value="Traditional Border">Traditional Border</option>
          <option value="Floral Jaal">Floral Jaal</option>
          <option value="Floral Print">Floral Print</option>
          <option value="Handblock Print">Handblock Print</option>
          <option value="Solid">Solid</option>
          <option value="Pre-Draped">Pre-Draped</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-brand">Brand</label>
        <select id="filter-brand" className="select" value={filters.brand || ''} onChange={(e) => setField('brand', e.target.value)}>
          <option value="">All Brands</option>
          <option value="Ahaan Heritage">Ahaan Heritage</option>
          <option value="Ahaan Studio">Ahaan Studio</option>
          <option value="Ahaan Couture">Ahaan Couture</option>
          <option value="Ahaan Looms">Ahaan Looms</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-size">Size</label>
        <select id="filter-size" className="select" value={filters.size || ''} onChange={(e) => setField('size', e.target.value)}>
          <option value="">All Sizes</option>
          <option value="FREE_SIZE">Free Size (Saree)</option>
          <option value="S">S</option>
          <option value="M">M</option>
          <option value="L">L</option>
          <option value="XL">XL</option>
        </select>
      </div>

      <div>
        <label className={styles.sectionTitle} htmlFor="filter-colour">Colour</label>
        <input
          id="filter-colour"
          type="text"
          className="input"
          placeholder="e.g. Crimson, Emerald"
          value={filters.colour || ''}
          onChange={(e) => setField('colour', e.target.value)}
        />
      </div>

      <div>
        <span className={styles.sectionTitle}>Price Range (₹)</span>
        <div className={styles.priceInputs}>
          <input
            type="number"
            className="input"
            placeholder="Min"
            aria-label="Minimum price"
            value={filters.minPrice || ''}
            onChange={(e) => setField('minPrice', e.target.value)}
          />
          <input
            type="number"
            className="input"
            placeholder="Max"
            aria-label="Maximum price"
            value={filters.maxPrice || ''}
            onChange={(e) => setField('maxPrice', e.target.value)}
          />
        </div>
      </div>

      <label style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.9rem' }}>
        <input
          type="checkbox"
          checked={Boolean(filters.inStockOnly)}
          onChange={(e) => setField('inStockOnly', e.target.checked)}
        />
        In Stock Only
      </label>
    </aside>
  );
}
