import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../services/api';

export default function StaticCmsPage() {
  const { slug } = useParams();
  const [page, setPage] = useState(null);
  const [loading, setLoading] = useState(true);
  const [notFound, setNotFound] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setNotFound(false);
    setPage(null);

    api.get(`/cms/pages/${slug}`)
      .then((data) => {
        if (!active) return;
        setPage(data);
        setLoading(false);
      })
      .catch(() => {
        if (!active) return;
        setPage(null);
        setNotFound(true);
        setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [slug]);

  if (loading) {
    return (
      <main className="container" style={{ maxWidth: '820px', marginTop: '2rem', marginBottom: '3rem' }}>
        <div className="card" style={{ padding: '2rem' }}>
          <p>Loading page...</p>
        </div>
      </main>
    );
  }

  if (notFound || !page) {
    return (
      <main className="container" style={{ maxWidth: '820px', marginTop: '2rem', marginBottom: '3rem' }}>
        <div className="card" style={{ padding: '2rem' }}>
          <h1>Page Not Found</h1>
          <p style={{ lineHeight: 1.7, marginBottom: '1.25rem' }}>
            The page you are looking for does not exist or is not currently published.
          </p>
          <Link to="/" className="btn btn-primary">
            Back to Home
          </Link>
        </div>
      </main>
    );
  }

  return (
    <main className="container" style={{ maxWidth: '820px', marginTop: '2rem', marginBottom: '3rem' }}>
      <div className="card" style={{ padding: '2rem' }}>
        <h1>{page.title}</h1>
        <p style={{ whiteSpace: 'pre-line', lineHeight: 1.7 }}>{page.content}</p>
      </div>
    </main>
  );
}
