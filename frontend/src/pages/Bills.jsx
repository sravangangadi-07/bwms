import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';
import { useToast } from '../components/Toast';
import '../phase34.css';
const today = () => new Date().toISOString().slice(0, 10);
const label = s => s === 'PARTIALLY_RECEIVED' ? 'Partially Received' : s[0] + s.slice(1).toLowerCase();
export default function Bills({ pendingOnly }) {
  const [toast, show] = useToast();
  const [rows, setRows] = useState([]); const [pages, setPages] = useState(1); const [page, setPage] = useState(0);
  const [f, setF] = useState({ q: '', status: pendingOnly ? 'PENDING' : '', month: '', year: '' });
  const [tenders, setTenders] = useState([]); const [cf, setCf] = useState(null); const [unbilled, setUnbilled] = useState([]);
  const [mf, setMf] = useState(null); const [result, setResult] = useState(null);
  const load = useCallback(() => api.get('/bills', { params: { search: f.q, status: f.status, month: f.month || undefined, year: f.year || undefined, page, size: 10 } })
    .then(r => { setRows(r.data.content); setPages(Math.max(1, r.data.totalPages)); }).catch(() => show({ t: 'error', m: 'Could not load bills' })), [f, page]);
  useEffect(() => { load(); }, [load]);
  useEffect(() => { api.get('/tenders', { params: { size: 200 } }).then(r => setTenders(r.data.content)); }, []);
  useEffect(() => { if (cf?.tenderId) api.get('/bills/unbilled-supplies', { params: { tenderId: cf.tenderId } }).then(r => setUnbilled(r.data)); else setUnbilled([]); }, [cf?.tenderId]);
  const toggle = id => setCf({ ...cf, supplyIds: cf.supplyIds.includes(id) ? cf.supplyIds.filter(x => x !== id) : [...cf.supplyIds, id] });
  const create = async e => {
    e.preventDefault();
    if (!cf.tenderId || cf.supplyIds.length === 0) return show({ t: 'error', m: 'Select a tender and at least one supply' });
    try { const { data } = await api.post('/bills', { tenderId: Number(cf.tenderId), billDate: cf.billDate, supplyIds: cf.supplyIds }); setCf(null); show({ t: 'ok', m: `Bill ${data.billNo} created` }); load(); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Could not create bill' }); }
  };
  const monthly = async e => {
    e.preventDefault();
    if (!mf.value) return show({ t: 'error', m: 'Select a month' });
    const [y, m] = mf.value.split('-').map(Number);
    try { const { data } = await api.post('/bills/monthly', { month: m, year: y }); setResult(data); load(); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Monthly billing failed' }); }
  };
  return (<div>{toast}<h2>{pendingOnly ? 'Pending Receipts' : 'Bills'}</h2>
    <div className="filters">
      <input placeholder="Bill number..." value={f.q} onChange={e => { setF({ ...f, q: e.target.value }); setPage(0); }} style={{ flex: 1 }} />
      {!pendingOnly && <select value={f.status} onChange={e => { setF({ ...f, status: e.target.value }); setPage(0); }}><option value="">All status</option><option value="PENDING">Pending</option><option value="RECEIVED">Received</option><option value="PARTIALLY_RECEIVED">Partially Received</option></select>}
      <select value={f.month} onChange={e => { setF({ ...f, month: e.target.value }); setPage(0); }}><option value="">Month</option>{[...Array(12)].map((_, i) => <option key={i} value={i + 1}>{i + 1}</option>)}</select>
      <input type="number" placeholder="Year" style={{ width: 90 }} value={f.year} onChange={e => { setF({ ...f, year: e.target.value }); setPage(0); }} />
      {!pendingOnly && <><button onClick={() => setCf({ tenderId: '', billDate: today(), supplyIds: [] })}>+ Create Bill</button>
        <button className="btn-grey" onClick={() => { setResult(null); setMf({ value: '' }); }}>Monthly Billing</button></>}
    </div>
    <div className="tablewrap"><table>
      <thead><tr><th>Bill No</th><th>Date</th><th>Hostel</th><th>Tender</th><th>Total (₹)</th><th>Receipt</th><th></th></tr></thead>
      <tbody>{rows.length === 0 && <tr><td colSpan="7">No bills found</td></tr>}
        {rows.map(b => <tr key={b.id}><td>{b.billNo}</td><td>{b.billDate}</td><td>{b.hostelName}</td><td>{b.tenderNo}</td><td>{b.totalAmount}</td>
          <td><span className={'badge ' + (b.receiptStatus === 'RECEIVED' ? 'ok' : b.receiptStatus === 'PENDING' ? 'warn' : '')}>{label(b.receiptStatus)}</span></td>
          <td><Link to={`/bills/${b.id}`}><button className="btn-sm">Open</button></Link></td></tr>)}</tbody></table></div>
    <div className="pager"><button className="btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>Prev</button>Page {page + 1} of {pages}
      <button className="btn-sm" disabled={page + 1 >= pages} onClick={() => setPage(page + 1)}>Next</button></div>
    {cf && <div className="modal-bg"><form className="modal wide" onSubmit={create}><h3>Create Bill</h3>
      <label>Tender<select value={cf.tenderId} onChange={e => setCf({ ...cf, tenderId: e.target.value, supplyIds: [] })}><option value="">-- select --</option>{tenders.map(t => <option key={t.id} value={t.id}>{t.tenderNo} - {t.hostelName}</option>)}</select></label>
      <label>Bill date<input type="date" value={cf.billDate} onChange={e => setCf({ ...cf, billDate: e.target.value })} /></label>
      <b>Unbilled supplies</b>
      {cf.tenderId && unbilled.length === 0 && <small>No unbilled supplies for this tender.</small>}
      {unbilled.map(s => <label key={s.id} className="check"><input type="checkbox" checked={cf.supplyIds.includes(s.id)} onChange={() => toggle(s.id)} />{s.supplyDate}: {s.items} (₹{s.total})</label>)}
      <div className="toolbar"><button type="submit">Create Bill</button><button type="button" className="btn-grey" onClick={() => setCf(null)}>Cancel</button></div>
    </form></div>}
    {mf && <div className="modal-bg"><form className="modal wide" onSubmit={monthly}><h3>Monthly Billing</h3>
      <small>Prepares one bill for each active tender from that month's unbilled supplies.</small>
      <label>Month<input type="month" value={mf.value} onChange={e => setMf({ value: e.target.value })} /></label>
      {result && <div><b>Created ({result.created.length}):</b> {result.created.join(', ') || 'none'}<br /><b>Skipped:</b> {result.skipped.join('; ') || 'none'}</div>}
      <div className="toolbar"><button type="submit">Prepare Bills</button><button type="button" className="btn-grey" onClick={() => setMf(null)}>Close</button></div>
    </form></div>}
  </div>);
}
