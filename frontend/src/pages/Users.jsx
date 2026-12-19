import { useCallback, useEffect, useState } from 'react';
import api from '../api';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/Toast';
import '../phase34.css';
const blank = { username: '', email: '', password: '', role: 'STAFF' };
export default function Users() {
  const { user: me } = useAuth(); const [toast, show] = useToast();
  const [rows, setRows] = useState([]); const [form, setForm] = useState(null);
  const load = useCallback(() => api.get('/users').then(r => setRows(r.data)).catch(() => show({ t: 'error', m: 'Could not load users' })), []);
  useEffect(() => { load(); }, [load]);
  const err = x => show({ t: 'error', m: x.response?.data?.message || 'Action failed' });
  const save = async e => {
    e.preventDefault();
    if (form.username.trim().length < 3) return show({ t: 'error', m: 'Username must be at least 3 characters' });
    if (!/^\S+@\S+\.\S+$/.test(form.email)) return show({ t: 'error', m: 'Enter a valid email' });
    if (!form.id && form.password.length < 8) return show({ t: 'error', m: 'Password must be at least 8 characters' });
    try { if (form.id) await api.put(`/users/${form.id}`, form); else await api.post('/users', form); setForm(null); show({ t: 'ok', m: 'User saved' }); load(); }
    catch (x) { err(x); }
  };
  const toggle = async u => {
    if (!window.confirm(`${u.active ? 'Disable' : 'Enable'} user ${u.username}?`)) return;
    try { await api.patch(`/users/${u.id}/status`, null, { params: { active: !u.active } }); load(); } catch (x) { err(x); }
  };
  const reset = async u => {
    const pw = window.prompt(`New password for ${u.username} (minimum 8 characters):`);
    if (!pw) return;
    if (pw.length < 8) return show({ t: 'error', m: 'Password must be at least 8 characters' });
    try { await api.patch(`/users/${u.id}/password`, { newPassword: pw }); show({ t: 'ok', m: 'Password reset' }); } catch (x) { err(x); }
  };
  return (<div>{toast}<h2>User Management</h2>
    <div className="filters"><button onClick={() => setForm({ ...blank })}>+ Add User</button></div>
    <div className="tablewrap"><table>
      <thead><tr><th>Username</th><th>Email</th><th>Role</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>{rows.map(u => <tr key={u.id}><td>{u.username}{u.username === me.username && ' (you)'}</td><td>{u.email}</td><td>{u.role}</td>
        <td><span className={'badge ' + (u.active ? 'ok' : 'warn')}>{u.active ? 'Active' : 'Disabled'}</span></td>
        <td><button className="btn-sm btn-grey" onClick={() => setForm({ ...u, password: '' })}>Edit</button>
          <button className="btn-sm" onClick={() => reset(u)}>Reset password</button>
          <button className="btn-sm btn-red" onClick={() => toggle(u)}>{u.active ? 'Disable' : 'Enable'}</button></td></tr>)}</tbody></table></div>
    {form && <div className="modal-bg"><form className="modal" onSubmit={save}><h3>{form.id ? 'Edit' : 'Add'} User</h3>
      <label>Username<input value={form.username} disabled={!!form.id} onChange={e => setForm({ ...form, username: e.target.value })} /></label>
      <label>Email<input value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></label>
      {!form.id && <label>Password (min 8)<input type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label>}
      <label>Role<select value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}><option>STAFF</option><option>ADMIN</option></select></label>
      <div className="toolbar"><button type="submit">Save</button><button type="button" className="btn-grey" onClick={() => setForm(null)}>Cancel</button></div>
    </form></div>}
  </div>);
}
