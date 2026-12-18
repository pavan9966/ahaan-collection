import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api';
import styles from './SearchBar.module.css';

export default function SearchBar() {
  const [query, setQuery] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (query.trim().length < 2) {
      setSuggestions([]);
      return;
    }
    const timer = setTimeout(() => {
      api.get(`/search/suggest?q=${encodeURIComponent(query.trim())}`)
        .then((res) => {
          setSuggestions(res || []);
          setOpen(true);
        })
        .catch(() => {});
    }, 220);
    return () => clearTimeout(timer);
  }, [query]);

  function handleSubmit(e) {
    e.preventDefault();
    if (!query.trim()) return;
    setOpen(false);
    navigate(`/shop?q=${encodeURIComponent(query.trim())}`);
  }

  return (
    <div className={styles.wrapper}>
      <form className={styles.form} onSubmit={handleSubmit} role="search">
        <label htmlFor="site-search" className="sr-only">Search sarees and dresses</label>
        <input
          id="site-search"
          type="search"
          className={styles.input}
          placeholder="Search silk sarees, kurtis, SKU..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          onBlur={() => setTimeout(() => setOpen(false), 180)}
        />
        <button type="submit" className={styles.submitBtn} aria-label="Search">⌕</button>
      </form>
      {open && suggestions.length > 0 && (
        <ul className={styles.dropdown}>
          {suggestions.map((s) => (
            <li
              key={s}
              className={styles.item}
              onMouseDown={() => {
                setQuery(s);
                setOpen(false);
                navigate(`/shop?q=${encodeURIComponent(s)}`);
              }}
            >
              {s}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
