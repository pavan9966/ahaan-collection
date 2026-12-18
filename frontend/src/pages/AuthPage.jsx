import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import styles from './AuthPage.module.css';

export default function AuthPage() {
  const { saveAuth } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const redirectTarget = searchParams.get('redirect');

  const [mode, setMode] = useState('login'); // login | register | verify | reset | reset-confirm
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [otpCode, setOtpCode] = useState('');
  const [otpSentFor, setOtpSentFor] = useState('');
  const [referralCode, setReferralCode] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState(() => searchParams.get('oauthError') || '');
  const [oauthProviders, setOauthProviders] = useState({ googleConfigured: false, facebookConfigured: false });

  const trimmedIdentifier = email.trim();
  const isTenDigitMobile = /^[0-9]{10}$/.test(trimmedIdentifier);

  useEffect(() => {
    const oauthError = searchParams.get('oauthError');
    if (oauthError) setErr(oauthError);
  }, [searchParams]);

  useEffect(() => {
    api.get('/auth/oauth2/providers')
      .then((res) => { if (res) setOauthProviders(res); })
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!isTenDigitMobile || otpSentFor !== trimmedIdentifier) {
      if (otpSentFor) {
        setOtpSentFor('');
        setOtpCode('');
      }
    }
  }, [isTenDigitMobile, trimmedIdentifier, otpSentFor]);

  useEffect(() => {
    function handlePopupMessage(event) {
      if (event.origin !== window.location.origin) return;
      if (event.data?.type === 'AHAAN_OAUTH_SUCCESS' && event.data?.payload) {
        saveAuth(event.data.payload);
        redirectAfterLogin(event.data.payload);
      } else if (event.data?.type === 'AHAAN_OAUTH_ERROR' && event.data?.message) {
        setErr(event.data.message);
      }
    }
    window.addEventListener('message', handlePopupMessage);
    return () => window.removeEventListener('message', handlePopupMessage);
  }, [saveAuth]);

  function redirectAfterLogin(authRes) {
    if (redirectTarget) {
      navigate(redirectTarget, { replace: true });
      return;
    }
    const role = authRes?.user?.role;
    const isStaff = ['OWNER', 'CATALOGUE_MANAGER', 'ORDER_STAFF', 'MARKETING_MANAGER'].includes(role);
    navigate(isStaff ? '/dashboard' : '/');
  }

  async function handleLogin(e) {
    e.preventDefault();
    setErr(''); setMsg('');

    if (isTenDigitMobile) {
      if (otpSentFor !== trimmedIdentifier) {
        try {
          const res = await api.post('/auth/otp/send', { phone: trimmedIdentifier, purpose: 'LOGIN' });
          setOtpSentFor(trimmedIdentifier);
          setOtpCode('');
          setMsg(`OTP sent to ${trimmedIdentifier} (Sandbox OTP: ${res.sandboxOtp})`);
        } catch (error) {
          setErr(error.message);
        }
        return;
      }

      try {
        const res = await api.post('/auth/otp/login', { phone: trimmedIdentifier, code: otpCode });
        saveAuth(res);
        redirectAfterLogin(res);
      } catch (error) {
        setErr(error.message);
      }
      return;
    }

    try {
      const res = await api.post('/auth/login', { identifier: trimmedIdentifier || phone, password, twoFactorCode: otpCode || undefined });
      if (res.requires2fa) {
        setMsg(`2FA code sent (Sandbox OTP: ${res.sandboxOtp})`);
        return;
      }
      saveAuth(res);
      redirectAfterLogin(res);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function resendMobileOtp() {
    if (!isTenDigitMobile) return;
    setErr(''); setMsg('');
    try {
      const res = await api.post('/auth/otp/send', { phone: trimmedIdentifier, purpose: 'LOGIN' });
      setOtpSentFor(trimmedIdentifier);
      setMsg(`OTP resent to ${trimmedIdentifier} (Sandbox OTP: ${res.sandboxOtp})`);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleRegister(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    const cleanEmail = email.trim();
    const cleanPhone = phone.trim();
    if (!cleanEmail && !cleanPhone) {
      setErr('Please enter either an email address or a 10-digit mobile number.');
      return;
    }
    if (cleanPhone && !/^[0-9]{10}$/.test(cleanPhone)) {
      setErr('Mobile number must be exactly 10 digits.');
      return;
    }
    if (cleanEmail && password.trim().length < 6) {
      setErr('Password must be at least 6 characters when registering with an email address.');
      return;
    }
    try {
      const res = await api.post('/auth/register', {
        name,
        email: cleanEmail || null,
        phone: cleanPhone || null,
        password: cleanEmail ? password : null,
        referralCode
      });
      setMsg(`${res.message} (Sandbox OTP: ${res.sandboxOtp})`);
      setMode('verify');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleVerify(e) {
    e.preventDefault();
    setErr('');
    try {
      const res = await api.post('/auth/verify', { identifier: email.trim() || phone.trim(), code: otpCode });
      saveAuth(res);
      redirectAfterLogin(res);
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleResetRequest(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    try {
      const res = await api.post('/auth/password-reset/request', { identifier: email.trim() || phone.trim() });
      setMsg(`${res.message} (Sandbox OTP: ${res.sandboxOtp})`);
      setMode('reset-confirm');
    } catch (error) {
      setErr(error.message);
    }
  }

  async function handleResetConfirm(e) {
    e.preventDefault();
    setErr(''); setMsg('');
    try {
      await api.post('/auth/password-reset/confirm', {
        identifier: email.trim() || phone.trim(),
        code: otpCode,
        newPassword: password
      });
      setMsg('Password updated! You can now sign in.');
      setPassword('');
      setOtpCode('');
      setMode('login');
    } catch (error) {
      setErr(error.message);
    }
  }

  function handleSocial(provider) {
    setErr('');
    setMsg('');
    const target = redirectTarget || '/';
    if (redirectTarget) {
      sessionStorage.setItem('ahaan_oauth_redirect', redirectTarget);
    } else {
      sessionStorage.removeItem('ahaan_oauth_redirect');
    }

    const isConfigured = provider === 'GOOGLE'
      ? oauthProviders.googleConfigured
      : oauthProviders.facebookConfigured;

    const callbackUri = `${window.location.origin}/oauth2/callback`;
    const authUrl = isConfigured
      ? `${window.location.origin}/api/auth/oauth2/authorize/${provider.toLowerCase()}?redirect=${encodeURIComponent(target)}`
      : (provider === 'GOOGLE'
        ? `https://accounts.google.com/o/oauth2/v2/auth?response_type=code&scope=openid%20email%20profile&redirect_uri=${encodeURIComponent(callbackUri)}`
        : `https://www.facebook.com/v18.0/dialog/oauth?scope=email,public_profile&redirect_uri=${encodeURIComponent(callbackUri)}`);

    const width = 520;
    const height = 640;
    const left = Math.max(0, Math.round(window.screenX + (window.outerWidth - width) / 2));
    const top = Math.max(0, Math.round(window.screenY + (window.outerHeight - height) / 2));
    const popup = window.open(
      authUrl,
      `ahaan_${provider.toLowerCase()}_login`,
      `popup=yes,width=${width},height=${height},left=${left},top=${top},resizable=yes,scrollbars=yes`
    );

    if (!popup || popup.closed || typeof popup.closed === 'undefined') {
      setErr('Popup window was blocked by your browser. Please allow popups for this site and try again.');
      return;
    }

    popup.focus?.();
    setMsg(`Opened ${provider === 'GOOGLE' ? 'Google' : 'Facebook'} sign-in popup window.`);
  }

  return (
    <main className={styles.authMain}>
      <div className={`card ${styles.authCard}`}>
        <div className={styles.authTabs}>
          <button
            type="button"
            className={`btn ${styles.authTabBtn} ${mode === 'login' ? 'btn-primary' : 'btn-ghost'}`}
            onClick={() => { setMode('login'); setErr(''); setMsg(''); }}
          >
            Sign In
          </button>
          <button
            type="button"
            className={`btn ${styles.authTabBtn} ${mode === 'register' ? 'btn-primary' : 'btn-ghost'}`}
            onClick={() => { setMode('register'); setErr(''); setMsg(''); }}
          >
            Register
          </button>
        </div>

        {msg && <div className="alert alert-success">{msg}</div>}
        {err && (
          <div className="alert alert-error">
            <div>{err}</div>
            {mode === 'login' && isTenDigitMobile && /register|no account/i.test(err) && (
              <button
                type="button"
                className="btn btn-outline"
                style={{ marginTop: '0.5rem', padding: '0.35rem 0.75rem', fontSize: '0.82rem' }}
                onClick={() => {
                  setPhone(trimmedIdentifier);
                  setEmail('');
                  setErr('');
                  setMsg('');
                  setMode('register');
                }}
              >
                Register with {trimmedIdentifier} →
              </button>
            )}
          </div>
        )}

        {mode === 'login' && (
          <form onSubmit={handleLogin}>
            <div className="form-group">
              <label>Email or Mobile</label>
              <input
                className="input"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="priya@ahaancollection.com or 10-digit mobile"
                required
              />
            </div>

            {!isTenDigitMobile && (
              <div className="form-group">
                <label>Password</label>
                <input
                  type="password"
                  className="input"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
            )}

            {isTenDigitMobile && otpSentFor === trimmedIdentifier && (
              <div className="form-group">
                <label>Enter OTP</label>
                <div className={styles.otpRow}>
                  <input
                    className={`input ${styles.otpInput}`}
                    value={otpCode}
                    onChange={(e) => setOtpCode(e.target.value)}
                    placeholder="6-digit OTP"
                    required
                  />
                  <button type="button" className="btn btn-outline" style={{ whiteSpace: 'nowrap' }} onClick={resendMobileOtp}>
                    Resend OTP
                  </button>
                </div>
              </div>
            )}

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
              {isTenDigitMobile
                ? (otpSentFor === trimmedIdentifier ? 'Verify & Login' : 'Login with OTP')
                : 'Sign In'}
            </button>

            {!isTenDigitMobile && (
              <div style={{ textAlign: 'right', marginTop: '0.5rem' }}>
                <button
                  type="button"
                  style={{ background: 'none', border: 'none', color: 'var(--color-primary)', fontSize: '0.84rem', cursor: 'pointer', textDecoration: 'underline' }}
                  onClick={() => { setErr(''); setMsg(''); setMode('reset'); }}
                >
                  Forgot Password?
                </button>
              </div>
            )}

            <div className={styles.demoBox}>
              <strong style={{ display: 'block', marginBottom: '0.45rem', color: 'var(--color-text)' }}>
                Demo Accounts — Click to fill (Password: <code>Ahaan@2026</code>)
              </strong>
              <div className={styles.demoList}>
                {[
                  { label: 'Owner', email: 'owner@ahaancollection.com' },
                  { label: 'Catalogue Manager', email: 'catalogue@ahaancollection.com' },
                  { label: 'Order Staff', email: 'orders@ahaancollection.com' },
                  { label: 'Marketing Manager', email: 'marketing@ahaancollection.com' },
                  { label: 'Customer', email: 'priya@ahaancollection.com' }
                ].map((acc) => (
                  <button
                    key={acc.email}
                    type="button"
                    className={`btn btn-ghost ${styles.demoBtn}`}
                    onClick={() => { setEmail(acc.email); setPassword('Ahaan@2026'); setErr(''); setMsg(''); }}
                  >
                    <strong>{acc.label}</strong>
                    <code className={styles.demoEmail}>{acc.email}</code>
                  </button>
                ))}
              </div>
            </div>
          </form>
        )}

        {mode === 'register' && (
          <form onSubmit={handleRegister}>
            <div className="form-group">
              <label>Full Name</label>
              <input className="input" value={name} onChange={(e) => setName(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Mobile (10 digits, or leave blank if using Email)</label>
              <input
                className="input"
                maxLength={10}
                pattern="[0-9]{10}"
                value={phone}
                onChange={(e) => setPhone(e.target.value.replace(/\D/g, '').slice(0, 10))}
                placeholder="10-digit mobile number"
              />
            </div>
            <div className="form-group">
              <label>Email (or leave blank if using Mobile)</label>
              <input
                type="email"
                className="input"
                value={email}
                onChange={(e) => {
                  const nextEmail = e.target.value;
                  setEmail(nextEmail);
                  if (!nextEmail.trim()) {
                    setPassword('');
                    if (err && /password/i.test(err)) setErr('');
                  }
                }}
                placeholder="name@example.com"
              />
            </div>
            {email.trim().length > 0 && (
              <div className="form-group">
                <label>Password</label>
                <input type="password" className="input" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} />
              </div>
            )}
            <div className="form-group">
              <label>Referral Code (optional)</label>
              <input className="input" value={referralCode} onChange={(e) => setReferralCode(e.target.value)} />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>Create Account</button>
          </form>
        )}

        {mode === 'verify' && (
          <form onSubmit={handleVerify}>
            <div className="form-group"><label>Verification OTP</label><input className="input" value={otpCode} onChange={(e) => setOtpCode(e.target.value)} required /></div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>Verify &amp; Activate</button>
          </form>
        )}

        {mode === 'reset' && (
          <form onSubmit={handleResetRequest}>
            <div className="form-group">
              <label>Registered Email or Mobile</label>
              <input className="input" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>Send Reset OTP</button>
          </form>
        )}

        {mode === 'reset-confirm' && (
          <form onSubmit={handleResetConfirm}>
            <div className="form-group"><label>Reset OTP</label><input className="input" value={otpCode} onChange={(e) => setOtpCode(e.target.value)} required /></div>
            <div className="form-group"><label>New Password</label><input type="password" className="input" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} /></div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>Reset Password</button>
          </form>
        )}

        {(mode === 'login' || mode === 'register') && (
          <div style={{ marginTop: '1.15rem', paddingTop: '0.95rem', borderTop: '1px solid var(--color-border)' }}>
            <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', textAlign: 'center', marginBottom: '0.6rem' }}>
              {mode === 'register' ? 'Or sign up with' : 'Or continue with'}
            </div>
            <div className={styles.socialRow}>
              <button type="button" className={styles.socialProviderBtn} onClick={() => handleSocial('GOOGLE')}>
                <svg width="18" height="18" viewBox="0 0 48 48" aria-hidden="true">
                  <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z" />
                  <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z" />
                  <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z" />
                  <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z" />
                </svg>
                <span>{mode === 'register' ? 'Sign up with Google' : 'Sign in with Google'}</span>
              </button>
              <button type="button" className={`${styles.socialProviderBtn} ${styles.facebookBtn}`} onClick={() => handleSocial('FACEBOOK')}>
                <svg width="18" height="18" viewBox="0 0 24 24" fill="#1877F2" aria-hidden="true">
                  <path d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z" />
                </svg>
                <span>{mode === 'register' ? 'Sign up with Facebook' : 'Sign in with Facebook'}</span>
              </button>
            </div>
          </div>
        )}
      </div>
    </main>
  );
}
