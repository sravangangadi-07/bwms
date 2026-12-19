import { useEffect, useState } from 'react';
import api from '../api';
const fields = [['name', 'Business name'], ['address', 'Address'], ['gstin', 'GSTIN'], ['phone', 'Phone'], ['email', 'Email']];
export default function BusinessSettings() {
  const [f, setF] = useState({ name: '', address: '', gstin: '', phone: '', email: '' }); const [msg, setMsg] = useState(null);
  useEffect(() => { api.get('/business-profile').then(r => setF(o => ({ ...o, ...Object.fromEntries(Object.entries(r.data).filter(([, v]) => v != null)) }))); }, []);
  const save = async e => {
    e.preventDefault();
    if (!f.name.trim()) return setMsg({ t: 'error', m: 'Business name is required' });
    try { await api.put('/business-profile', f); setMsg({ t: 'ok', m: 'Business details saved' }); }
    catch (x) { setMsg({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
    setTimeout(() => setMsg(null), 3500);
  };
  return (<div>
    {msg && <div className={`toast ${msg.t}`}>{msg.m}</div>}
    <h2>Business Settings</h2>
    <form className="card" style={{ maxWidth: 480 }} onSubmit={save}>
      {fields.map(([k, l]) => <label key={k}>{l}<input value={f[k] || ''} onChange={e => setF({ ...f, [k]: e.target.value })} /></label>)}
      <button type="submit">Save</button>
    </form></div>);
}
