import { useState } from 'react';
import { LogIn } from 'lucide-react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from './AuthContext.jsx';

export default function Login() {
  const { isAuthenticated, login, verifyTwoFactor } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('admin@campusos.local');
  const [password, setPassword] = useState('admin123');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [twoFactorRequired, setTwoFactorRequired] = useState(false);
  const [twoFactorCode, setTwoFactorCode] = useState('');
  const [twoFactorChallengeId, setTwoFactorChallengeId] = useState('');

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      const auth = twoFactorRequired
        ? await verifyTwoFactor(twoFactorChallengeId, twoFactorCode)
        : await login(email, password);
      if (auth.twoFactorRequired) {
        setTwoFactorRequired(true);
        setTwoFactorChallengeId(auth.twoFactorChallengeId);
        return;
      }
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to sign in');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-page">
      <section className="login-panel" aria-label="CampusOS login">
        <div>
          <p className="eyebrow">CampusOS</p>
          <h1>University operations console</h1>
        </div>
        <form onSubmit={handleSubmit} className="form-stack">
          <label>
            Email
            <input value={email} onChange={(event) => setEmail(event.target.value)} type="email" autoComplete="email" />
          </label>
          {!twoFactorRequired ? (
            <label>
              Password
              <input value={password} onChange={(event) => setPassword(event.target.value)} type="password" autoComplete="current-password" />
            </label>
          ) : (
            <label>
              2FA code
              <input value={twoFactorCode} onChange={(event) => setTwoFactorCode(event.target.value)} inputMode="numeric" maxLength="6" autoComplete="one-time-code" />
            </label>
          )}
          {error ? <p className="error-text">{error}</p> : null}
          <button className="primary-button" type="submit" disabled={loading}>
            <LogIn size={18} aria-hidden="true" />
            {loading ? 'Signing in' : twoFactorRequired ? 'Verify 2FA' : 'Sign in'}
          </button>
        </form>
        <p className="auth-switch">New to CampusOS? <Link to="/register">Create account</Link></p>
      </section>
    </main>
  );
}
