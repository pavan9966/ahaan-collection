import React, { useState, useEffect } from 'react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import styles from './ReviewSection.module.css';

export default function ReviewSection({ productId }) {
  const { user } = useAuth();
  const [reviews, setReviews] = useState([]);
  const [rating, setRating] = useState(5);
  const [title, setTitle] = useState('');
  const [comment, setComment] = useState('');
  const [reviewPhotos, setReviewPhotos] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get(`/reviews/product/${productId}`).then((res) => {
      setReviews(res.reviews || []);
    }).catch(() => {});
  }, [productId]);

  async function handleReviewPhotoUpload(file) {
    if (!file) return;
    try {
      const fd = new FormData();
      fd.append('file', file);
      const res = await api.post('/reviews/upload-photo', fd);
      if (res?.url) setReviewPhotos((prev) => [...prev, res.url]);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function submitReview(e) {
    e.preventDefault();
    setMsg('');
    setErr('');
    try {
      const saved = await api.post(`/reviews/product/${productId}`, {
        rating, title, comment,
        mediaUrlsJson: reviewPhotos.length > 0 ? JSON.stringify(reviewPhotos) : null
      });
      setReviews((prev) => [saved, ...prev]);
      setTitle('');
      setComment('');
      setReviewPhotos([]);
      setMsg('Thank you! Your verified buyer review has been published.');
    } catch (error) {
      setErr(error.message);
    }
  }

  return (
    <section className={styles.section}>
      <div>
          <h2>Customer Reviews ({reviews.length})</h2>
          {msg && <div className="alert alert-success">{msg}</div>}
          {err && <div className="alert alert-error">{err}</div>}

          {reviews.map((r) => {
            let photos = [];
            try { photos = r.mediaUrlsJson ? JSON.parse(r.mediaUrlsJson) : []; } catch { photos = []; }
            return (
              <div key={r.id} className={styles.reviewCard}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.3rem' }}>
                  <strong>{'★'.repeat(r.rating)}{'☆'.repeat(5 - r.rating)}</strong>
                  {r.verifiedBuyer && <span className="badge">Verified Buyer</span>}
                </div>
                {r.title && <div style={{ fontWeight: 600 }}>{r.title}</div>}
                <p style={{ margin: '0.35rem 0 0', fontSize: '0.92rem' }}>{r.comment}</p>
                {photos.length > 0 && (
                  <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.5rem', flexWrap: 'wrap' }}>
                    {photos.map((url, idx) => (
                      <img key={idx} src={url} alt="Customer review" style={{ width: 56, height: 68, objectFit: 'cover', borderRadius: 'var(--radius-sm)', border: '1px solid var(--color-border)' }} />
                    ))}
                  </div>
                )}
              </div>
            );
          })}

          {user && (
            <form onSubmit={submitReview} className="card" style={{ padding: '1rem', marginTop: '1rem' }}>
              <h3 style={{ fontSize: '1.1rem' }}>Write a Review</h3>
              <div className="form-group">
                <label>Rating</label>
                <select className="select" value={rating} onChange={(e) => setRating(Number(e.target.value))}>
                  {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{n} Stars</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Headline</label>
                <input className="input" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Summarize your experience" />
              </div>
              <div className="form-group">
                <label>Review</label>
                <textarea className="textarea" rows={3} value={comment} onChange={(e) => setComment(e.target.value)} required />
              </div>
              <div className="form-group">
                <label>Upload Photo (optional)</label>
                <input type="file" accept="image/*" onChange={(e) => handleReviewPhotoUpload(e.target.files?.[0])} />
                {reviewPhotos.length > 0 && (
                  <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.4rem' }}>
                    {reviewPhotos.map((u, idx) => <img key={idx} src={u} alt="" style={{ width: 44, height: 54, objectFit: 'cover', borderRadius: 'var(--radius-sm)' }} />)}
                  </div>
                )}
              </div>
              <button type="submit" className="btn btn-primary">Submit Review</button>
            </form>
          )}
      </div>
    </section>
  );
}
