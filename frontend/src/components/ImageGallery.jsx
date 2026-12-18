import React, { useCallback, useEffect, useState } from 'react';
import { createPortal } from 'react-dom';
import { resolveMediaUrl } from '../utils/mediaUrl';
import defaultSareeImg from '../assets/products/default-saree.jpg';
import styles from './ImageGallery.module.css';

export default function ImageGallery({ media = [], productName = 'Product' }) {
  const items = media.length > 0
    ? media
    : [{ id: 0, url: defaultSareeImg, mediaType: 'IMAGE', altText: productName }];

  const [activeIndex, setActiveIndex] = useState(0);
  const [lightboxOpen, setLightboxOpen] = useState(false);
  const [hoverZoom, setHoverZoom] = useState(false);
  const [pinnedZoom, setPinnedZoom] = useState(false);
  const [hoverSuppressed, setHoverSuppressed] = useState(false);
  const [zoomOrigin, setZoomOrigin] = useState({ x: 50, y: 50 });

  const safeIndex = activeIndex < items.length ? activeIndex : 0;
  const active = items[safeIndex] || items[0];
  const isZoomed = hoverZoom || pinnedZoom;

  const resetZoom = useCallback(() => {
    setHoverZoom(false);
    setPinnedZoom(false);
    setHoverSuppressed(false);
    setZoomOrigin({ x: 50, y: 50 });
  }, []);

  const goPrev = useCallback(() => {
    setActiveIndex((prev) => (prev - 1 + items.length) % items.length);
    resetZoom();
  }, [items.length, resetZoom]);

  const goNext = useCallback(() => {
    setActiveIndex((prev) => (prev + 1) % items.length);
    resetZoom();
  }, [items.length, resetZoom]);

  const closeLightbox = useCallback(() => {
    setLightboxOpen(false);
    resetZoom();
  }, [resetZoom]);

  useEffect(() => {
    setActiveIndex(0);
    setLightboxOpen(false);
    resetZoom();
  }, [productName, media?.length, resetZoom]);

  useEffect(() => {
    if (!lightboxOpen) return undefined;
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    function handleKeyDown(e) {
      if (e.key === 'Escape') {
        closeLightbox();
      } else if (e.key === 'ArrowLeft' && items.length > 1) {
        goPrev();
      } else if (e.key === 'ArrowRight' && items.length > 1) {
        goNext();
      }
    }

    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.body.style.overflow = prevOverflow;
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [lightboxOpen, items.length, closeLightbox, goPrev, goNext]);

  function handleMouseMove(e) {
    const rect = e.currentTarget.getBoundingClientRect();
    if (!rect.width || !rect.height) return;
    const x = Math.max(0, Math.min(100, ((e.clientX - rect.left) / rect.width) * 100));
    const y = Math.max(0, Math.min(100, ((e.clientY - rect.top) / rect.height) * 100));
    setZoomOrigin({ x, y });
    if (!hoverSuppressed) setHoverZoom(true);
  }

  function handleToggleZoom(e) {
    e.stopPropagation();
    if (isZoomed) {
      setHoverZoom(false);
      setPinnedZoom(false);
      setHoverSuppressed(true);
    } else {
      setHoverSuppressed(false);
      setPinnedZoom(true);
    }
  }

  return (
    <div className={styles.gallery}>
      <div
        className={`${styles.mainStage} ${active.mediaType === 'VIDEO' ? styles.mainStageVideo : ''}`}
        onClick={() => active.mediaType !== 'VIDEO' && setLightboxOpen(true)}
        role={active.mediaType === 'VIDEO' ? undefined : 'button'}
        tabIndex={active.mediaType === 'VIDEO' ? undefined : 0}
        aria-label={active.mediaType === 'VIDEO' ? undefined : `Open full-size image for ${active.altText || productName}`}
        onKeyDown={(e) => {
          if (active.mediaType !== 'VIDEO' && (e.key === 'Enter' || e.key === ' ')) {
            e.preventDefault();
            setLightboxOpen(true);
          }
        }}
      >
        {active.mediaType === 'VIDEO' ? (
          <video
            key={active.url}
            controls
            playsInline
            preload="metadata"
            style={{ width: '100%', height: '100%', objectFit: 'cover', background: '#000' }}
          >
            <source src={resolveMediaUrl(active.url, '')} />
            Your browser does not support video playback.
          </video>
        ) : (
          <>
            <img
              src={resolveMediaUrl(active.url)}
              alt={active.altText || productName}
              onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
              className={styles.mainImage}
            />
            <span className={styles.expandHint}>Click to enlarge</span>
          </>
        )}

        {items.length > 1 && (
          <>
            <button
              type="button"
              className={`${styles.navArrow} ${styles.navPrev}`}
              aria-label="Previous image"
              onClick={(e) => {
                e.stopPropagation();
                goPrev();
              }}
            >
              ‹
            </button>
            <button
              type="button"
              className={`${styles.navArrow} ${styles.navNext}`}
              aria-label="Next image"
              onClick={(e) => {
                e.stopPropagation();
                goNext();
              }}
            >
              ›
            </button>
          </>
        )}
      </div>

      {items.length > 1 && (
        <div className={styles.thumbs}>
          {items.map((m, idx) => (
            <button
              key={m.id || idx}
              type="button"
              className={`${styles.thumbBtn} ${idx === safeIndex ? styles.thumbActive : ''}`}
              aria-label={`View image ${idx + 1} of ${items.length}`}
              onClick={() => {
                setActiveIndex(idx);
                resetZoom();
              }}
            >
              {m.mediaType === 'VIDEO' ? (
                <span style={{ fontSize: '0.75rem', fontWeight: 700 }}>▶ Video</span>
              ) : (
                <img
                  src={resolveMediaUrl(m.url)}
                  alt={m.altText || `${productName} thumbnail ${idx + 1}`}
                  onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
                  style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
                />
              )}
            </button>
          ))}
        </div>
      )}

      {lightboxOpen && active.mediaType !== 'VIDEO' && createPortal(
        <div
          className={styles.lightboxBackdrop}
          onClick={closeLightbox}
          role="dialog"
          aria-modal="true"
          aria-label={`Full-size image viewer for ${active.altText || productName}`}
        >
          <div className={styles.lightboxTopBar}>
            <div className={styles.lightboxTopLeft}>
              {items.length > 1 && (
                <span className={styles.lightboxCounter}>
                  {safeIndex + 1} / {items.length}
                </span>
              )}
            </div>
            <div className={styles.lightboxTopRight}>
              <button
                type="button"
                className={styles.lightboxToolBtn}
                onClick={handleToggleZoom}
                aria-label={isZoomed ? 'Zoom out' : 'Zoom in'}
              >
                {isZoomed ? 'Zoom Out (−)' : 'Zoom In (+)'}
              </button>
              <button
                type="button"
                className={styles.lightboxCloseBtn}
                onClick={closeLightbox}
                aria-label="Close full-size image"
              >
                ×
              </button>
            </div>
          </div>

          {items.length > 1 && (
            <>
              <button
                type="button"
                className={`${styles.lightboxArrow} ${styles.lightboxPrev}`}
                aria-label="Previous image"
                onClick={(e) => {
                  e.stopPropagation();
                  goPrev();
                }}
              >
                ‹
              </button>
              <button
                type="button"
                className={`${styles.lightboxArrow} ${styles.lightboxNext}`}
                aria-label="Next image"
                onClick={(e) => {
                  e.stopPropagation();
                  goNext();
                }}
              >
                ›
              </button>
            </>
          )}

          <div
            className={styles.lightboxStage}
            style={{ cursor: isZoomed ? 'zoom-out' : 'zoom-in' }}
            onClick={handleToggleZoom}
            onMouseMove={handleMouseMove}
            onMouseLeave={() => {
              setHoverSuppressed(false);
              if (!pinnedZoom) setHoverZoom(false);
            }}
          >
            <img
              src={resolveMediaUrl(active.url)}
              alt={active.altText || productName}
              onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = defaultSareeImg; }}
              className={styles.lightboxImg}
              style={{
                transform: isZoomed ? 'scale(2.25)' : 'scale(1)',
                transformOrigin: `${zoomOrigin.x}% ${zoomOrigin.y}%`
              }}
            />
          </div>
        </div>,
        document.body
      )}
    </div>
  );
}
