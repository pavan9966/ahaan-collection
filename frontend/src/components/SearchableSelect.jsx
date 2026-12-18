import React, { useEffect, useMemo, useRef, useState } from 'react';
import styles from './SearchableSelect.module.css';

export default function SearchableSelect({
  options = [],
  value,
  onChange,
  placeholder = 'Search or select...',
  ariaLabel,
  required = false,
  allowClear = false
}) {
  const normalized = useMemo(
    () => options.map((opt) => (typeof opt === 'string' ? { value: opt, label: opt } : { value: String(opt.value), label: opt.label })),
    [options]
  );

  const selectedOption = useMemo(
    () => normalized.find((o) => o.value === String(value ?? '')),
    [normalized, value]
  );

  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const [highlightedIndex, setHighlightedIndex] = useState(0);
  const wrapRef = useRef(null);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return normalized;
    return normalized.filter((o) => o.label.toLowerCase().includes(q));
  }, [normalized, query]);

  useEffect(() => {
    function handleOutsideClick(e) {
      if (wrapRef.current && !wrapRef.current.contains(e.target)) {
        setOpen(false);
        setQuery('');
      }
    }
    document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, []);

  useEffect(() => {
    setHighlightedIndex(0);
  }, [query, open]);

  function selectOption(opt) {
    onChange(opt.value);
    setOpen(false);
    setQuery('');
  }

  function handleKeyDown(e) {
    if (!open && (e.key === 'ArrowDown' || e.key === 'ArrowUp')) {
      e.preventDefault();
      setOpen(true);
      return;
    }
    if (!open) return;

    if (e.key === 'ArrowDown') {
      e.preventDefault();
      setHighlightedIndex((i) => (filtered.length > 0 ? (i + 1) % filtered.length : 0));
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setHighlightedIndex((i) => (filtered.length > 0 ? (i - 1 + filtered.length) % filtered.length : 0));
    } else if (e.key === 'Enter') {
      if (filtered.length > 0) {
        e.preventDefault();
        selectOption(filtered[Math.min(highlightedIndex, filtered.length - 1)]);
      }
    } else if (e.key === 'Escape') {
      e.preventDefault();
      setOpen(false);
      setQuery('');
    }
  }

  const displayValue = open ? query : (selectedOption?.label || '');

  return (
    <div ref={wrapRef} className={styles.wrap}>
      <div className={styles.inputWrap}>
        <input
          type="text"
          role="combobox"
          aria-expanded={open}
          aria-autocomplete="list"
          aria-label={ariaLabel || placeholder}
          className={`input ${styles.input}`}
          placeholder={selectedOption ? selectedOption.label : placeholder}
          value={displayValue}
          required={required && !selectedOption}
          onFocus={() => {
            setQuery('');
            setOpen(true);
          }}
          onChange={(e) => {
            setQuery(e.target.value);
            if (!open) setOpen(true);
          }}
          onKeyDown={handleKeyDown}
        />
        <div className={styles.controls}>
          {allowClear && selectedOption && (
            <button
              type="button"
              className={styles.iconBtn}
              aria-label={`Clear ${ariaLabel || 'selection'}`}
              onClick={() => {
                onChange('');
                setQuery('');
                setOpen(false);
              }}
            >
              ×
            </button>
          )}
          <button
            type="button"
            className={styles.iconBtn}
            aria-label={`Toggle ${ariaLabel || 'options'}`}
            onClick={() => {
              setOpen((prev) => !prev);
              setQuery('');
            }}
          >
            ▾
          </button>
        </div>
      </div>

      {open && (
        <ul className={styles.menu} role="listbox" aria-label={ariaLabel || 'Options'}>
          {filtered.length === 0 ? (
            <li className={styles.empty}>No matching options</li>
          ) : (
            filtered.map((opt, idx) => {
              const isSelected = opt.value === String(value ?? '');
              const isHighlighted = idx === highlightedIndex;
              return (
                <li
                  key={opt.value}
                  role="option"
                  aria-selected={isSelected}
                  className={`${styles.option} ${isHighlighted ? styles.optionHighlighted : ''} ${isSelected ? styles.optionSelected : ''}`}
                  onMouseEnter={() => setHighlightedIndex(idx)}
                  onMouseDown={(e) => {
                    e.preventDefault();
                    selectOption(opt);
                  }}
                >
                  {opt.label}
                </li>
              );
            })
          )}
        </ul>
      )}
    </div>
  );
}
