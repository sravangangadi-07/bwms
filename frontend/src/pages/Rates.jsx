import { useCallback, useEffect, useState } from 'react';
import api from '../api';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/Toast';
import '../phase34.css';
export default function Rates() {
  const { user } = useAuth(); const [toast, show] = useToast();
  const [rows, setRows] = useState([]); const [pid, setPid] = useState('');
  const [products, setProducts] = useState([]); const [tenders, setTenders] = useState([]); const [form, setForm] = useState(null);
  const load = useCallback(() => api.get('/rates', { params: { productId: pid || undefined } }).then(r => setRows(r.data)), [pid]);
  useEffect(() => { load(); }, [load]);
  useEffect(() => {
    api.get('/products', { params: { size: 200 } }).then(r => setProducts(r.data.content));
    api.get('/tenders', { params: { size: 200 } }).then(r => setTenders(r.data.content));
  }, []);
  const save = async e => {
    e.preventDefault();
    if (!form.productId || !form.rate || !form.effectiveFrom) return show({ t: 'error', m: 'Product, rate and effective date are required' });
    try {
      await api.post('/rates', { productId: Number(form.productId), tenderId: form.tenderId ? Number(form.tenderId) : null, rate: Number(form.rate), effectiveFrom: form.effectiveFrom });
      setForm(null); show({ t: 'ok', m: 'New rate saved. The old rate is kept in history.' }); load();
    } catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
  };
  return (<div>{toast}<h2>Rates and Rate History</h2>
    <div className="filters">
      <select value={pid} onChange={e => setPid(e.target.value)} style={{ flex: 1 }}><option value="">All products</option>{products.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}</select>
      {user.role === 'ADMIN' && <button onClick={() => setForm({ productId: pid, tenderId: '', rate: '', effectiveFrom: '' })}>+ Set new rate</button>}
    </div>
    <div className="tablewrap"><table>
      <thead><tr><th>Product</th><th>Applies to</th><th>Rate (₹)</th><th>From</th><th>To</th></tr></thead>
      <tbody>{rows.length === 0 && <tr><td colSpan="5">No rates yet</td></tr>}
        {rows.map(r => <tr key={r.id}><td>{r.productName}</td><td>{r.tenderNo || 'General (all tenders)'}</td><td>{r.rate}</td><td>{r.effectiveFrom}</td>
          <td>{r.effectiveTo || <span className="badge ok">Current</span>}</td></tr>)}</tbody></table></div>
    {form && <div className="modal-bg"><form className="modal" onSubmit={save}><h3>Set new rate</h3>
      <label>Product<select value={form.productId} onChange={e => setForm({ ...form, productId: e.target.value })}><option value="">-- select --</option>{products.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}</select></label>
      <label>Applies to<select value={form.tenderId} onChange={e => setForm({ ...form, tenderId: e.target.value })}><option value="">General (all tenders)</option>{tenders.map(t => <option key={t.id} value={t.id}>Tender {t.tenderNo}</option>)}</select></label>
      <label>Rate (₹ per unit)<input type="number" step="0.01" value={form.rate} onChange={e => setForm({ ...form, rate: e.target.value })} /></label>
      <label>Effective from<input type="date" value={form.effectiveFrom} onChange={e => setForm({ ...form, effectiveFrom: e.target.value })} /></label>
      <div className="toolbar"><button type="submit">Save</button><button type="button" className="btn-grey" onClick={() => setForm(null)}>Cancel</button></div>
    </form></div>}
  </div>);
}
