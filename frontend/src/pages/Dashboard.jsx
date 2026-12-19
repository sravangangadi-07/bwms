import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';
import '../phase34.css';
import '../dash.css';
export default function Dashboard() {
  const [d, setD] = useState(null); const [err, setErr] = useState('');
  useEffect(() => { api.get('/dashboard/summary').then(r => setD(r.data)).catch(() => setErr('Could not load dashboard')); }, []);
  if (err) return <p className="error">{err}</p>;
  if (!d) return <p>Loading...</p>;
  return (<div><h2>Dashboard</h2>
    <div className="cards">
      <div className="stat warn"><small>Pending receipts</small><b>{d.pendingCount}</b><small>₹ {d.pendingAmount}</small></div>
      <div className="stat blue"><small>Billed this month</small><b>₹ {d.monthBilled}</b><small>{d.monthBillCount} bill(s)</small></div>
      <div className="stat ok"><small>Supplied this month</small><b>₹ {d.monthSupplied}</b></div>
      <div className="stat"><small>Active tenders</small><b>{d.activeTenders}</b></div>
    </div>
    <div className="panel"><h3>Tenders nearing their quantity limit</h3>
      <div className="tablewrap"><table><thead><tr><th>Tender</th><th>Hostel</th><th>Product</th><th>Used</th></tr></thead>
        <tbody>{d.alerts.length === 0 && <tr><td colSpan="4">No tender is above 90% usage</td></tr>}
          {d.alerts.map((a, i) => <tr key={i}><td>{a.tenderNo}</td><td>{a.hostelName}</td><td>{a.product}</td><td><span className="badge warn">{a.percent}%</span></td></tr>)}</tbody></table></div></div>
    <div className="panel"><h3>Recent bills</h3>
      <div className="tablewrap"><table><thead><tr><th>Bill No</th><th>Date</th><th>Hostel</th><th>Total (₹)</th><th>Receipt</th></tr></thead>
        <tbody>{d.recentBills.length === 0 && <tr><td colSpan="5">No bills yet</td></tr>}
          {d.recentBills.map(b => <tr key={b.id}><td><Link to={`/bills/${b.id}`}>{b.billNo}</Link></td><td>{b.billDate}</td><td>{b.hostelName}</td><td>{b.totalAmount}</td><td>{b.receiptStatus.replace('_', ' ')}</td></tr>)}</tbody></table></div></div>
  </div>);
}
