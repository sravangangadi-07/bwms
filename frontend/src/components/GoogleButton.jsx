import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
const CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;
export default function GoogleButton() {
  const { googleLogin } = useAuth(); const nav = useNavigate(); const ref = useRef(null); const [err, setErr] = useState('');
  useEffect(() => {
    if (!CLIENT_ID) return;
    let tries = 0;
    const init = () => {
      if (!window.google?.accounts?.id) { if (tries++ < 40) setTimeout(init, 250); return; }
      window.google.accounts.id.initialize({
        client_id: CLIENT_ID,
        callback: async r => { try { await googleLogin(r.credential); nav('/'); } catch (x) { setErr(x.response?.data?.message || 'Google sign-in failed'); } },
      });
      window.google.accounts.id.renderButton(ref.current, { theme: 'outline', size: 'large', width: 330 });
    };
    init();
  }, []);
  if (!CLIENT_ID) return <p className="error">Google login is not set up yet (missing VITE_GOOGLE_CLIENT_ID in frontend/.env).</p>;
  return (<div style={{ display: 'flex', flexDirection: 'column', gap: 8, alignItems: 'center' }}>
    <div style={{ fontSize: 13, color: '#64748b' }}>or</div><div ref={ref} />{err && <p className="error">{err}</p>}</div>);
}
