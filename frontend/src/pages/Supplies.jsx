import { useCallback, useEffect, useState } from 'react';
import api from '../api';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/Toast';
import '../phase34.css';
const today = () => new Date().toISOString().slice(0, 10);
export default function Supplies() {
  const { user } = useAuth(); const [toast, show] = useToast();
  const [rows, setRows] = useState([]); const [pages, setPages] = useState(1); const [page, setPage] = useState(0);
  const [f, setF] = useState({ tenderId: '', from: '', to: '' }); const [tenders, setTenders] = useState([]); const [form, setForm] = useState(null);
  const load = useCallback(() => api.get('/supplies', { params: { tenderId: f.tenderId || undefined, from: f.from || undefined, to: f.to || undefined, page, size: 10 } })
    .then(r => { setRows(r.data.content); setPages(Math.max(1, r.data.totalPages)); }).catch(() => show({ t: 'error', m: 'Could not load supplies' })), [f, page]);
  useEffect(() => { load(); }, [load]);
  useEffect(() => { api.get('/tenders', { params: { size: 200 } }).then(r => setTenders(r.data.content)); }, []);
  const tender = form && tenders.find(t => String(t.id) === String(form.tenderId));
  const setItem = (i, k, v) => setForm({ ...form, items: form.items.map((it, n) => n === i ? { ...it, [k]: v } : it) });
  const save = async e => {
    e.preventDefault();
    if (!form.tenderId || !form.supplyDate) return show({ t: 'error', m: 'Tender and supply date are required' });
    if (form.items.length === 0 || form.items.some(i => !i.productId || !(Number(i.quantity) > 0))) return show({ t: 'error', m: 'Each item needs a product and a quantity above 0' });
    try {
      const { data } = await api.post('/supplies', { tenderId: Number(form.tenderId), supplyDate: form.supplyDate, notes: form.notes, items: form.items.map(i => ({ productId: Number(i.productId), quantity: Number(i.quantity) })) });
      setForm(null); load(); api.get('/tenders', { params: { size: 200 } }).then(r => setTenders(r.data.content));
      data.warnings.length ? show({ t: 'warn', long: true, m: 'Saved. Warning: ' + data.warnings.join('; ') }) : show({ t: 'ok', m: 'Supply saved. Rates were applied automatically.' });
    } catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
  };
  const del = async s => {
    if (!window.confirm('Delete this supply record?')) return;
    try { await api.delete(`/supplies/${s.id}`); show({ t: 'ok', m: 'Deleted' }); load(); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Delete failed' }); }
  };
  return (<div>{toast}<h2>Supplies</h2>
    <div className="filters">
      <select value={f.tenderId} onChange={e => { setF({ ...f, tenderId: e.target.value }); setPage(0); }}><option value="">All tenders</option>{tenders.map(t => <option key={t.id} value={t.id}>{t.tenderNo}</option>)}</select>
      <input type="date" value={f.from} onChange={e => { setF({ ...f, from: e.target.value }); setPage(0); }} />
      <input type="date" value={f.to} onChange={e => { setF({ ...f, to: e.target.value }); setPage(0); }} />
      <button onClick={() => setForm({ tenderId: '', supplyDate: today(), notes: '', items: [{ productId: '', quantity: '' }] })}>+ Add Supply</button>
    </div>
    <div className="tablewrap"><table>
      <thead><tr><th>Date</th><th>Tender</th><th>Hostel</th><th>Items (rate applied)</th><th>Total (₹)</th><th>Actions</th></tr></thead>
      <tbody>{rows.length === 0 && <tr><td colSpan="6">No supplies found</td></tr>}
        {rows.map(s => <tr key={s.id}><td>{s.supplyDate}</td><td>{s.tenderNo}</td><td>{s.hostelName}</td>
          <td>{s.items.map(i => `${i.productName} ${i.quantity} ${i.unit} @ ₹${i.rate}`).join(', ')}</td><td>{s.totalAmount}</td>
          <td>{user.role === 'ADMIN' && <button className="btn-sm btn-red" onClick={() => del(s)}>Delete</button>}</td></tr>)}</tbody></table></div>
    <div className="pager"><button className="btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>Prev</button>Page {page + 1} of {pages}
      <button className="btn-sm" disabled={page + 1 >= pages} onClick={() => setPage(page + 1)}>Next</button></div>
    {form && <div className="modal-bg"><form className="modal wide" onSubmit={save}><h3>Add Supply</h3>
      <label>Tender<select value={form.tenderId} onChange={e => setForm({ ...form, tenderId: e.target.value, items: [{ productId: '', quantity: '' }] })}>
        <option value="">-- select --</option>{tenders.filter(t => t.status === 'ACTIVE').map(t => <option key={t.id} value={t.id}>{t.tenderNo} - {t.hostelName}</option>)}</select></label>
      <label>Supply date<input type="date" value={form.supplyDate} onChange={e => setForm({ ...form, supplyDate: e.target.value })} /></label>
      <b>Items</b>
      {tender && form.items.map((it, i) => <div className="item-row" key={i}>
        <select value={it.productId} onChange={e => setItem(i, 'productId', e.target.value)}><option value="">product</option>
          {tender.items.map(p => <option key={p.productId} value={p.productId}>{p.productName} (used {p.usedPercent}%)</option>)}</select>
        <input type="number" placeholder="quantity" value={it.quantity} onChange={e => setItem(i, 'quantity', e.target.value)} />
        <button type="button" className="btn-sm btn-red" onClick={() => setForm({ ...form, items: form.items.filter((_, n) => n !== i) })}>x</button></div>)}
      {!tender && <small>Select a tender to choose its products.</small>}
      {tender && <button type="button" className="btn-grey" onClick={() => setForm({ ...form, items: [...form.items, { productId: '', quantity: '' }] })}>+ Add item</button>}
      <label>Notes<input value={form.notes} onChange={e => setForm({ ...form, notes: e.target.value })} /></label>
      <div className="toolbar"><button type="submit">Save</button><button type="button" className="btn-grey" onClick={() => setForm(null)}>Cancel</button></div>
    </form></div>}
  </div>);
}
