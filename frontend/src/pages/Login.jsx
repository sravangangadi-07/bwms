import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import GoogleButton from '../components/GoogleButton';
import Appearance from '../components/Appearance';
import '../login.css';
// Change these two lines to rename the page text.
const BUSINESS_NAME = 'Sri Srinivasa Vegetables & Traders';
const TAGLINE = 'Fresh fruits, vegetables, milk and provisions for government hostels';
export default function Login() {
  const { login } = useAuth(); const nav = useNavigate();
  const [f, setF] = useState({ username: '', password: '' }); const [err, setErr] = useState('');
  const [show, setShow] = useState(false); const [busy, setBusy] = useState(false); const [logoOk, setLogoOk] = useState(true);
  const submit = async e => {
    e.preventDefault(); setErr('');
    if (!f.username.trim() || !f.password) return setErr('Enter your username or email and password');
    setBusy(true);
    try { await login(f.username.trim(), f.password); nav('/'); }
    catch (x) { setErr(x.response?.data?.message || 'Cannot reach server'); }
    setBusy(false);
  };
  return (
    <div className="lg-page">
      <div className="lg-appearance"><Appearance /></div>
      <div className="lg-hero">
        <div className="lg-brand">
          {logoOk ? <img src="/logo.png" alt="" className="lg-logo-img" onError={() => setLogoOk(false)} /> : <span className="lg-leaf">🥬</span>}
          <h1>{BUSINESS_NAME}</h1>
        </div>
        <p className="lg-tag">{TAGLINE}</p>
        <img src="/login-farmer.jpg" alt="Farmer with fresh vegetables" className="lg-art" />
        <div className="lg-chips"><span>Tenders and rates</span><span>Smart billing</span><span>PDF and Excel reports</span></div>
      </div>
      <div className="lg-panel">
        <form className="lg-card" onSubmit={submit}>
          <h2>Welcome back</h2>
          <p className="lg-sub">Sign in to manage supplies, bills and reports</p>
          <label>Username or Email
            <input autoFocus value={f.username} onChange={e => setF({ ...f, username: e.target.value })} placeholder="you@example.com" /></label>
          <label>Password
            <div className="lg-pw"><input type={show ? 'text' : 'password'} value={f.password} onChange={e => setF({ ...f, password: e.target.value })} placeholder="Your password" />
              <button type="button" className="lg-eye" onClick={() => setShow(!show)}>{show ? 'Hide' : 'Show'}</button></div></label>
          {err && <p className="lg-error">{err}</p>}
          <button type="submit" className="lg-btn" disabled={busy}>{busy ? 'Signing in...' : 'Sign in'}</button>
          {import.meta.env.VITE_GOOGLE_CLIENT_ID && <GoogleButton />}
          <small className="lg-foot">Business Web Management System</small>
        </form>
      </div>
    </div>
  );
}
