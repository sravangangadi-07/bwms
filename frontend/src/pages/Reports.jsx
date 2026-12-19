import { useEffect, useState } from 'react';
import api from '../api';
import { useToast } from '../components/Toast';
import '../phase34.css';
import '../bill.css';
const R = {
  'supply-monthly': { label: 'Monthly supply report', needs: ['month'] },
  'supply-yearly': { label: 'Yearly supply report', needs: ['year'] },
  'bills-monthly': { label: 'Monthly bill report', needs: ['month'] },
  'bills-yearly': { label: 'Yearly bill report', needs: ['year'] },
  'hostel-statement': { label: 'Hostel-wise statement', needs: ['hostel', 'year'], optional: ['year'] },
  'tender-supply': { label: 'Tender-wise supply', needs: ['tender'] },
  'billed-vs-received': { label: 'Billed vs received quantity', needs: ['month'] },
};
export default function Reports() {
  const [toast, show] = useToast();
  const [type, setType] = useState('supply-monthly'); const [month, setMonth] = useState(''); const [year, setYear] = useState(String(new Date().getFullYear()));
  const [hostelId, setHostelId] = useState(''); const [tenderId, setTenderId] = useState('');
  const [hostels, setHostels] = useState([]); const [tenders, setTenders] = useState([]); const [data, setData] = useState(null);
  useEffect(() => {
    api.get('/hostels', { params: { size: 200 } }).then(r => setHostels(r.data.content));
    api.get('/tenders', { params: { size: 200 } }).then(r => setTenders(r.data.content));
  }, []);
  const cfg = R[type];
  const params = fmt => {
    const p = { format: fmt };
    if (cfg.needs.includes('month') && month) { const [y, m] = month.split('-'); p.month = Number(m); p.year = Number(y); }
    if (cfg.needs.includes('year') && year) p.year = Number(year);
    if (cfg.needs.includes('hostel')) p.hostelId = hostelId || undefined;
    if (cfg.needs.includes('tender')) p.tenderId = tenderId || undefined;
    return p;
  };
  const missing = () => (cfg.needs.includes('month') && !month) ? 'Select a month' : (cfg.needs.includes('hostel') && !hostelId) ? 'Select a hostel' : (cfg.needs.includes('tender') && !tenderId) ? 'Select a tender' : '';
  const view = async () => {
    const m = missing(); if (m) return show({ t: 'error', m });
    try { const r = await api.get(`/reports/${type}`, { params: params('json') }); setData(r.data); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Could not load report' }); }
  };
  const download = async fmt => {
    const m = missing(); if (m) return show({ t: 'error', m });
    try {
      const r = await api.get(`/reports/${type}`, { params: params(fmt), responseType: 'blob' });
      const u = URL.createObjectURL(r.data); const a = document.createElement('a');
      a.href = u; a.download = type + (fmt === 'pdf' ? '.pdf' : '.xlsx'); a.click(); URL.revokeObjectURL(u);
    } catch { show({ t: 'error', m: 'Download failed' }); }
  };
  return (<div>{toast}
    <div className="no-print"><h2>Reports</h2>
      <div className="filters">
        <select value={type} onChange={e => { setType(e.target.value); setData(null); }}>{Object.entries(R).map(([k, v]) => <option key={k} value={k}>{v.label}</option>)}</select>
        {cfg.needs.includes('month') && <input type="month" value={month} onChange={e => setMonth(e.target.value)} />}
        {cfg.needs.includes('year') && <input type="number" placeholder="Year" style={{ width: 90 }} value={year} onChange={e => setYear(e.target.value)} />}
        {cfg.needs.includes('hostel') && <select value={hostelId} onChange={e => setHostelId(e.target.value)}><option value="">-- hostel --</option>{hostels.map(h => <option key={h.id} value={h.id}>{h.name}</option>)}</select>}
        {cfg.needs.includes('tender') && <select value={tenderId} onChange={e => setTenderId(e.target.value)}><option value="">-- tender --</option>{tenders.map(t => <option key={t.id} value={t.id}>{t.tenderNo}</option>)}</select>}
        <button onClick={view}>View</button>
        {data && <><button className="btn-grey" onClick={() => window.print()}>Print</button>
          <button className="btn-grey" onClick={() => download('pdf')}>PDF</button><button className="btn-grey" onClick={() => download('excel')}>Excel</button></>}
      </div></div>
    {data && <div><h3>{data.title}</h3><div className="tablewrap"><table>
      <thead><tr>{data.headers.map(h => <th key={h}>{h}</th>)}</tr></thead>
      <tbody>{data.rows.length === 0 && <tr><td colSpan={data.headers.length}>No data for this selection</td></tr>}
        {data.rows.map((r, i) => <tr key={i}>{r.map((c, j) => <td key={j}>{c}</td>)}</tr>)}
        {data.totals && data.rows.length > 0 && <tr>{data.totals.map((c, j) => <th key={j}>{c}</th>)}</tr>}</tbody></table></div></div>}
  </div>);
}
