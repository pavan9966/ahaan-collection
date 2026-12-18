import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function formatAdminRoleLabel(role) {
  switch (role) {
    case 'OWNER': return 'Owner';
    case 'CATALOGUE_MANAGER': return 'Catalogue Manager';
    case 'ORDER_STAFF': return 'Order Staff';
    case 'MARKETING_MANAGER': return 'Marketing Manager';
    default: return role || 'Admin';
  }
}

export default function AdminCustomerBlockedNotice({ title = 'Customer Access Restricted' }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user || user.role === 'CUSTOMER') return null;

  const roleLabel = formatAdminRoleLabel(user.role);

  return (
    <main className="container" style={{ padding: '2.5rem 1rem', maxWidth: 640 }}>
      <div className="card" style={{ padding: '2rem', textAlign: 'center' }}>
        <h1 style={{ marginTop: 0 }}>{title}</h1>
        <p style={{ color: 'var(--color-text-muted)', marginBottom: '1.25rem' }}>
          You are signed in as <strong>{roleLabel} ({user.role})</strong>. Customer access is not available for admin accounts.
        </p>
        <div style={{ display: 'flex', justifyContent: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
          <Link to="/dashboard" className="btn btn-primary">
            Open Dashboard
          </Link>
          <button
            type="button"
            className="btn btn-outline"
            onClick={() => {
              logout();
              navigate('/login');
            }}
          >
            Logout
          </button>
        </div>
      </div>
    </main>
  );
}
