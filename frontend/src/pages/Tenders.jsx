import { useCallback, useEffect, useState } from 'react';
import api from '../api';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/Toast';
import '../phase34.css';
const blank = { tenderNo: '', hostelId: '', startDate: '', endDate: '', status: 'ACTIVE', items: [{ productId: '', quantity: '' }] };
export default function Tenders() {
  const { user } = useAuth(); const [toast, show] = useToast();
  const [rows, setRows] = useState([]); const [search, setSearch] = useState(''); const [status, setStatus] = useState('');
  const [form, setForm] = useState(null); const [usage, setUsage] = useState(null);
  const [hostels, setHostels] = useState([]); const [products, setProducts] = useState([]);
  const load = useCallback(() => api.get('/tenders', { params: { search, status, size: 100 } }).then(r => setRows(r.data.content)).catch(() => show({ t: 'error', m: 'Could not load tenders' })), [search, status]);
  useEffect(() => { load(); }, [load]);
  useEffect(() => {
    api.get('/hostels', { params: { size: 200 } }).then(r => setHostels(r.data.content));
    api.get('/products', { params: { size: 200 } }).then(r => setProducts(r.data.content));
  }, []);
  const setItem = (i, k, v) => setForm({ ...form, items: form.items.map((it, n) => n === i ? { ...it, [k]: v } : it) });
  const save = async e => {
    e.preventDefault();
    if (!form.tenderNo.trim() || !form.hostelId || !form.startDate || !form.endDate) return show({ t: 'error', m: 'Tender number, hostel and dates are required' });
    if (form.items.some(i => !i.productId || !(Number(i.quantity) > 0))) return show({ t: 'error', m: 'Each item needs a product and a quantity above 0' });
    const body = { ...form, hostelId: Number(form.hostelId), items: form.items.map(i => ({ productId: Number(i.productId), quantity: Number(i.quantity) })) };
    try {
      if (form.id) await api.put(`/tenders/${form.id}`, body); else await api.post('/tenders', body);
      setForm(null); show({ t: 'ok', m: 'Tender saved' }); load();
    } catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
  };
  const del = async t => {
    if (!window.confirm(`Delete tender ${t.tenderNo}?`)) return;
    try { await api.delete(`/tenders/${t.id}`); show({ t: 'ok', m: 'Deleted' }); load(); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Delete failed' }); }
  };
  const edit = t => setForm({ id: t.id, tenderNo: t.tenderNo, hostelId: t.hostelId, startDate: t.startDate, endDate: t.endDate, status: t.status, items: t.items.map(i => ({ productId: i.productId, quantity: i.tenderQuantity })) });
  const maxPct = t => Math.max(0, ...t.items.map(i => i.usedPercent));
  return (<div>{toast}<h2>Tenders</h2>
    <div className="filters">
      <input placeholder="Search tender number..." value={search} onChange={e => setSearch(e.target.value)} style={{ flex: 1 }} />
      <select value={status} onChange={e => setStatus(e.target.value)}><option value="">All status</option><option>ACTIVE</option><option>CLOSED</option></select>
      <button onClick={() => setForm(JSON.parse(JSON.stringify(blank)))}>+ Add Tender</button>
    </div>
    <div className="tablewrap"><table>
      <thead><tr><th>Tender No</th><th>Hostel</th><th>Period</th><th>Status</th><th>Usage</th><th>Actions</th></tr></thead>
      <tbody>{rows.length === 0 && <tr><td colSpan="6">No tenders found</td></tr>}
        {rows.map(t => <tr key={t.id}><td>{t.tenderNo}</td><td>{t.hostelName}</td><td>{t.startDate} to {t.endDate}</td>
          <td><span className={'badge ' + (t.status === 'ACTIVE' ? 'ok' : '')}>{t.status}</span></td>
          <td>{maxPct(t) >= 90 ? <span className="badge warn">{maxPct(t)}% used</span> : `${maxPct(t)}% max`}</td>
          <td><button className="btn-sm" onClick={() => setUsage(t)}>Usage</button>
            <button className="btn-sm btn-grey" onClick={() => edit(t)}>Edit</button>
            {user.role === 'ADMIN' && <button className="btn-sm btn-red" onClick={() => del(t)}>Delete</button>}</td></tr>)}
      </tbody></table></div>
    {usage && <div className="modal-bg"><div className="modal wide"><h3>Usage: {usage.tenderNo}</h3>
      {usage.items.map(i => <div key={i.productId}><div style={{ fontSize: 14 }}>{i.productName}: {i.suppliedQuantity} / {i.tenderQuantity} {i.unit} ({i.usedPercent}%)
        {i.usedPercent >= 100 ? ' - LIMIT EXCEEDED' : i.usedPercent >= 90 ? ' - nearing limit' : ''}</div>
        <div className="bar"><div className={'fill ' + (i.usedPercent >= 100 ? 'red' : i.usedPercent >= 90 ? 'amber' : '')} style={{ width: Math.min(i.usedPercent, 100) + '%' }} /></div></div>)}
      <button className="btn-grey" onClick={() => setUsage(null)}>Close</button></div></div>}
    {form && <div className="modal-bg"><form className="modal wide" onSubmit={save}><h3>{form.id ? 'Edit' : 'Add'} Tender</h3>
      <label>Tender number<input value={form.tenderNo} onChange={e => setForm({ ...form, tenderNo: e.target.value })} /></label>
      <label>Hostel<select value={form.hostelId} onChange={e => setForm({ ...form, hostelId: e.target.value })}><option value="">-- select --</option>{hostels.map(h => <option key={h.id} value={h.id}>{h.name}</option>)}</select></label>
      <label>Start date<input type="date" value={form.startDate} onChange={e => setForm({ ...form, startDate: e.target.value })} /></label>
      <label>End date<input type="date" value={form.endDate} onChange={e => setForm({ ...form, endDate: e.target.value })} /></label>
      <label>Status<select value={form.status} onChange={e => setForm({ ...form, status: e.target.value })}><option>ACTIVE</option><option>CLOSED</option></select></label>
      <b>Tender items (product and total tender quantity)</b>
      {form.items.map((it, i) => <div className="item-row" key={i}>
        <select value={it.productId} onChange={e => setItem(i, 'productId', e.target.value)}><option value="">product</option>{products.map(p => <option key={p.id} value={p.id}>{p.name} ({p.unit})</option>)}</select>
        <input type="number" placeholder="quantity" value={it.quantity} onChange={e => setItem(i, 'quantity', e.target.value)} />
        <button type="button" className="btn-sm btn-red" onClick={() => setForm({ ...form, items: form.items.filter((_, n) => n !== i) })}>x</button></div>)}
      <button type="button" className="btn-grey" onClick={() => setForm({ ...form, items: [...form.items, { productId: '', quantity: '' }] })}>+ Add item</button>
      <div className="toolbar"><button type="submit">Save</button><button type="button" className="btn-grey" onClick={() => setForm(null)}>Cancel</button></div>
    </form></div>}
  </div>);
}
