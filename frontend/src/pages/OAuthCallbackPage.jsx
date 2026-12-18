import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function OAuthCallbackPage() {
  const { saveAuth } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [error, setError] = useState('');

  useEffect(() => {
    const queryError = searchParams.get('oauthError');
    if (queryError) {
      setError(queryError);
      return;
    }

    const hash = window.location.hash.startsWith('#') ? window.location.hash.slice(1) : '';
    const params = new URLSearchParams(hash);
    const accessToken = params.get('accessToken');
    const refreshToken = params.get('refreshToken');
    const redirectParam = params.get('redirect');

    if (!accessToken) {
      setError('Social authentication did not return an access token.');
      return;
    }

    localStorage.setItem('ahaan_access_token', accessToken);
    if (refreshToken) {
      localStorage.setItem('ahaan_refresh_token', refreshToken);
    }

    api.get('/user/profile')
      .then((user) => {
        saveAuth({ accessToken, refreshToken, user });
        const savedRedirect = sessionStorage.getItem('ahaan_oauth_redirect');
        sessionStorage.removeItem('ahaan_oauth_redirect');
        const target = (redirectParam && redirectParam !== '/')
          ? redirectParam
          : savedRedirect || (['OWNER', 'CATALOGUE_MANAGER', 'ORDER_STAFF', 'MARKETING_MANAGER'].includes(user?.role) ? '/dashboard' : '/');
        navigate(target, { replace: true });
      })
      .catch((err) => {
        localStorage.removeItem('ahaan_access_token');
        localStorage.removeItem('ahaan_refresh_token');
        setError(err.message || 'Unable to complete social sign-in.');
      });
  }, [navigate, saveAuth, searchParams]);

  return (
    <main className="container" style={{ maxWidth: '460px', marginTop: '3rem' }}>
      <div className="card" style={{ padding: '2rem', textAlign: 'center' }}>
        {error ? (
          <>
            <h2 style={{ marginTop: 0 }}>Sign-In Could Not Complete</h2>
            <div className="alert alert-error">{error}</div>
            <Link to="/login" className="btn btn-primary" style={{ marginTop: '0.75rem' }}>
              Back to Sign In
            </Link>
          </>
        ) : (
          <>
            <h2 style={{ marginTop: 0 }}>Signing you in...</h2>
            <p style={{ color: 'var(--color-text-muted)', marginBottom: 0 }}>
              Completing your Ahaan Collection account sign-in.
            </p>
          </>
        )}
      </div>
    </main>
  );
}
