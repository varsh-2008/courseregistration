import React, { useState } from 'react';
import { LogIn, UserPlus, Shield } from 'lucide-react';
import { api } from '../services/api.js';

export default function LoginRegisterPage({ onAuthSuccess, addToast }) {
  const [mode, setMode] = useState('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (mode === 'register' && name.trim().length < 2) {
      setError('Full name must be at least 2 characters.');
      return;
    }
    if (!email.includes('@')) {
      setError('Please enter a valid email address.');
      return;
    }
    if (password.length < 6) {
      setError('Password must be at least 6 characters.');
      return;
    }

    setLoading(true);
    try {
      const res =
        mode === 'login'
          ? await api.login(email.trim(), password)
          : await api.register(name.trim(), email.trim(), password);
      addToast(res.message || 'Welcome to CourseHub!', 'success');
      onAuthSuccess(res.user);
    } catch (err) {
      setError(err.message);
      addToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (demoEmail, demoPass) => {
    setMode('login');
    setEmail(demoEmail);
    setPassword(demoPass);
    setError('');
  };

  return (
    <div style={{ maxWidth: '480px', margin: '24px auto' }}>
      <div className="card" style={{ padding: '28px' }}>
        <div style={{ display: 'flex', gap: '8px', marginBottom: '22px' }}>
          <button
            className={`btn ${mode === 'login' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ flex: 1 }}
            onClick={() => { setMode('login'); setError(''); }}
          >
            <LogIn size={16} /> Login
          </button>
          <button
            className={`btn ${mode === 'register' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ flex: 1 }}
            onClick={() => { setMode('register'); setError(''); }}
          >
            <UserPlus size={16} /> Register
          </button>
        </div>

        <h2 style={{ margin: '0 0 6px', fontSize: '1.35rem' }}>
          {mode === 'login' ? 'Sign in to CourseHub' : 'Create Student Account'}
        </h2>
        <p style={{ margin: '0 0 20px', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
          {mode === 'login'
            ? 'Access your enrolled courses, waitlist queues, and learning progress.'
            : 'Register with a unique email address. Passwords are hashed securely with Werkzeug.'}
        </p>

        {error && (
          <div className="badge badge-red" style={{ display: 'block', padding: '10px 12px', borderRadius: '8px', marginBottom: '14px' }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          {mode === 'register' && (
            <div>
              <label style={{ display: 'block', fontSize: '0.84rem', fontWeight: 600, marginBottom: '6px' }}>Full Name</label>
              <input
                type="text"
                className="input"
                placeholder="e.g. Alex Rivera"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
            </div>
          )}

          <div>
            <label style={{ display: 'block', fontSize: '0.84rem', fontWeight: 600, marginBottom: '6px' }}>Email Address</label>
            <input
              type="email"
              className="input"
              placeholder="you@university.edu"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div>
            <label style={{ display: 'block', fontSize: '0.84rem', fontWeight: 600, marginBottom: '6px' }}>Password</label>
            <input
              type="password"
              className="input"
              placeholder="Minimum 6 characters"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Create Account'}
          </button>
        </form>

        <div style={{ marginTop: '22px', paddingTop: '16px', borderTop: '1px solid var(--border)' }}>
          <div style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-subtle)', marginBottom: '8px', display: 'flex', alignItems: 'center', gap: '6px' }}>
            <Shield size={14} /> Seeded Accounts (SQLite)
          </div>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <button type="button" className="btn btn-soft btn-sm" onClick={() => fillDemo('alex@coursehub.edu', 'Student@123')}>
              Fill Student Demo
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('admin@coursehub.edu', 'Admin@123')}>
              Fill Admin Demo
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
