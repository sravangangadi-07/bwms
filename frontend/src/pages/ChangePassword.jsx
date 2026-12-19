import { useState } from 'react';
import api from '../api';
import { useToast } from '../components/Toast';
export default function ChangePassword() {
  const [toast, show] = useToast(); const [f, setF] = useState({ currentPassword: '', newPassword: '', confirm: '' });
  const save = async e => {
    e.preventDefault();
    if (f.newPassword.length < 8) return show({ t: 'error', m: 'New password must be at least 8 characters' });
    if (f.newPassword !== f.confirm) return show({ t: 'error', m: 'New passwords do not match' });
    try { await api.post('/account/password', { currentPassword: f.currentPassword, newPassword: f.newPassword }); setF({ currentPassword: '', newPassword: '', confirm: '' }); show({ t: 'ok', m: 'Password changed' }); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Could not change password' }); }
  };
  return (<div>{toast}<h2>Change Password</h2>
    <form className="card" style={{ maxWidth: 400 }} onSubmit={save}>
      <label>Current password<input type="password" value={f.currentPassword} onChange={e => setF({ ...f, currentPassword: e.target.value })} /></label>
      <label>New password (min 8)<input type="password" value={f.newPassword} onChange={e => setF({ ...f, newPassword: e.target.value })} /></label>
      <label>Confirm new password<input type="password" value={f.confirm} onChange={e => setF({ ...f, confirm: e.target.value })} /></label>
      <button type="submit">Change password</button></form></div>);
}
