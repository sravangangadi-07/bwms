import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import api from '../api';
import PrintableBill from '../components/PrintableBill';
import { useToast } from '../components/Toast';
import '../bill.css';
const today = () => new Date().toISOString().slice(0, 10);
export default function BillView() {
  const { id } = useParams(); const [toast, show] = useToast();
  const [bill, setBill] = useState(null); const [biz, setBiz] = useState({}); const [rq, setRq] = useState({});
  const [meta, setMeta] = useState({ receivedDate: today(), receiverName: '', remarks: '' });
  const fill = b => {
    setBill(b); setRq(Object.fromEntries(b.items.map(i => [i.id, i.receivedQuantity ?? ''])));
    setMeta({ receivedDate: b.receivedDate || today(), receiverName: b.receiverName || '', remarks: b.receiptRemarks || '' });
  };
  useEffect(() => { api.get(`/bills/${id}`).then(r => fill(r.data)); api.get('/business-profile').then(r => setBiz(r.data)); }, [id]);
  const save = async e => {
    e.preventDefault();
    const items = bill.items.filter(i => rq[i.id] !== '').map(i => ({ billItemId: i.id, receivedQuantity: Number(rq[i.id]) }));
    if (items.length === 0) return show({ t: 'error', m: 'Enter at least one received quantity' });
    if (items.some(i => i.receivedQuantity < 0)) return show({ t: 'error', m: 'Quantity cannot be negative' });
    try { const { data } = await api.put(`/bills/${id}/receipt`, { ...meta, remarks: meta.remarks, items }); fill(data); show({ t: 'ok', m: 'Receipt saved. The original bill is unchanged.' }); }
    catch (x) { show({ t: 'error', m: x.response?.data?.message || 'Save failed' }); }
  };
  if (!bill) return <p>Loading...</p>;
  return (<div>{toast}
    <div className="no-print">
      <Link to="/bills">&larr; Back to bills</Link>
      <h2>{bill.billNo} <span className="badge">{bill.receiptStatus.replace('_', ' ')}</span></h2>
      <form onSubmit={save} className="card" style={{ maxWidth: 'none' }}>
        <h3 style={{ margin: 0 }}>Delivery / Receipt confirmation</h3>
        <div className="tablewrap"><table>
          <thead><tr><th>Item</th><th>Billed</th><th>Rate (₹)</th><th>Amount (₹)</th><th>Received</th><th>Difference</th></tr></thead>
          <tbody>{bill.items.map(i => { const r = rq[i.id]; const d = r === '' ? null : i.billedQuantity - Number(r);
            return (<tr key={i.id}><td>{i.productName}</td><td>{i.billedQuantity} {i.unit}</td><td>{i.rate}</td><td>{i.amount}</td>
              <td><input type="number" step="0.01" style={{ width: 100 }} value={r} onChange={e => setRq({ ...rq, [i.id]: e.target.value })} /></td>
              <td className={d ? 'diff' : ''}>{d === null ? '-' : d === 0 ? '0' : `${d} ${i.unit} short`}</td></tr>); })}</tbody></table></div>
        <div className="filters">
          <label>Received date<input type="date" value={meta.receivedDate} onChange={e => setMeta({ ...meta, receivedDate: e.target.value })} /></label>
          <label>Receiver / warden<input value={meta.receiverName} onChange={e => setMeta({ ...meta, receiverName: e.target.value })} /></label>
          <label style={{ flex: 1 }}>Remarks<input value={meta.remarks} onChange={e => setMeta({ ...meta, remarks: e.target.value })} /></label>
        </div>
        <small>The signed and stamped paper bill is the proof of receipt. Billed quantity and amount are never changed here.</small>
        <div className="toolbar"><button type="submit">Save receipt</button><button type="button" className="btn-grey" onClick={() => window.print()}>Print bill</button></div>
      </form>
      <h3>Print preview</h3>
    </div>
    <PrintableBill bill={bill} biz={biz} />
  </div>);
}
