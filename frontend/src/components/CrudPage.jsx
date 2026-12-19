import { useCallback, useEffect, useState } from 'react';
import api from '../api';
import { useAuth } from '../auth/AuthContext';
const SIZE = 10;
export default function CrudPage({ title, url, columns, fields, defaults = {} }) {
  const { user } = useAuth();
  const [rows, setRows] = useState([]); const [pages, setPages] = useState(1); const [page, setPage] = useState(0);
  const [search, setSearch] = useState(''); const [form, setForm] = useState(null);
  const [msg, setMsg] = useState(null); const [opts, setOpts] = useState({});
  const load = useCallback(async () => {
    const { data } = await api.get(url, { params: { search, page, size: SIZE } });
    if (Array.isArray(data)) {
      const f = data.filter(r => JSON.stringify(r).toLowerCase().includes(search.toLowerCase()));
      setPages(Math.max(1, Math.ceil(f.length / SIZE))); setRows(f.slice(page * SIZE, page * SIZE + SIZE));
    } else { setRows(data.content); setPages(Math.max(1, data.totalPages)); }
  }, [url, search, page]);
  useEffect(() => { load().catch(() => setMsg({ t: 'error', m: 'Could not load data' })); }, [load]);
  useEffect(() => {
    fields.filter(f => f.optionsUrl).forEach(async f => {
      const { data } = await api.get(f.optionsUrl); setOpts(o => ({ ...o, [f.key]: data }));
    });
  }, []);
  useEffect(() => { if (msg) { const t = setTimeout(() => setMsg(null), 3500); return () => clearTimeout(t); } }, [msg]);
  const save = async e => {
    e.preventDefault();
    for (const f of fields) if (f.required && !String(form[f.key] ?? '').trim()) return setMsg({ t: 'error', m: `${f.label} is required` });
    try {
      if (form.id) await api.put(`${url}/${form.id}`, form); else await api.post(url, form);
      setForm(null); setMsg({ t: 'ok', m: 'Saved successfully' }); load();
    } catch (x) { setMsg({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
  };
  const del = async r => {
    if (!window.confirm('Delete this record? This cannot be undone.')) return;
    try { await api.delete(`${url}/${r.id}`); setMsg({ t: 'ok', m: 'Deleted' }); load(); }
    catch (x) { setMsg({ t: 'error', m: x.response?.data?.message || 'Delete failed' }); }
  };
  return (
    <div>
      {msg && <div className={`toast ${msg.t}`}>{msg.m}</div>}
      <h2>{title}</h2>
      <div className="toolbar">
        <input placeholder="Search..." value={search} onChange={e => { setSearch(e.target.value); setPage(0); }} />
        <button onClick={() => setForm({ ...defaults })}>+ Add</button>
      </div>
      <div className="tablewrap"><table>
        <thead><tr>{columns.map(c => <th key={c.key}>{c.label}</th>)}<th>Actions</th></tr></thead>
        <tbody>
          {rows.length === 0 && <tr><td colSpan={columns.length + 1}>No records found</td></tr>}
          {rows.map(r => <tr key={r.id}>
            {columns.map(c => <td key={c.key}>{c.render ? c.render(r) : r[c.key]}</td>)}
            <td><button className="btn-sm btn-grey" onClick={() => setForm({ ...r })}>Edit</button>
              {user.role === 'ADMIN' && <button className="btn-sm btn-red" onClick={() => del(r)}>Delete</button>}</td>
          </tr>)}
        </tbody>
      </table></div>
      <div className="pager">
        <button className="btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>Prev</button>
        Page {page + 1} of {pages}
        <button className="btn-sm" disabled={page + 1 >= pages} onClick={() => setPage(page + 1)}>Next</button>
      </div>
      {form && <div className="modal-bg"><form className="modal" onSubmit={save}>
        <h3>{form.id ? 'Edit' : 'Add'} {title}</h3>
        {fields.map(f => f.type === 'checkbox'
          ? <label key={f.key} className="check"><input type="checkbox" checked={!!form[f.key]} onChange={e => setForm({ ...form, [f.key]: e.target.checked })} />{f.label}</label>
          : f.optionsUrl
            ? <label key={f.key}>{f.label}<select value={form[f.key] ?? ''} onChange={e => setForm({ ...form, [f.key]: e.target.value ? Number(e.target.value) : '' })}>
                <option value="">-- select --</option>{(opts[f.key] || []).map(o => <option key={o.id} value={o.id}>{o.name}</option>)}</select></label>
            : <label key={f.key}>{f.label}<input value={form[f.key] ?? ''} onChange={e => setForm({ ...form, [f.key]: e.target.value })} /></label>)}
        <div className="toolbar"><button type="submit">Save</button><button type="button" className="btn-grey" onClick={() => setForm(null)}>Cancel</button></div>
      </form></div>}
    </div>
  );
}
