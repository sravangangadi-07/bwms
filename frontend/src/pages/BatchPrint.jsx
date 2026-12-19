import { useState } from 'react';
import api from '../api';
import PrintableBill from '../components/PrintableBill';
import { useToast } from '../components/Toast';
import '../bill.css';
export default function BatchPrint() {
  const [toast, show] = useToast();
  const [month, setMonth] = useState(''); const [status, setStatus] = useState(''); const [list, setList] = useState(null); const [biz, setBiz] = useState({});
  const load = async () => {
    if (!month) return show({ t: 'error', m: 'Select a month' });
    const [y, m] = month.split('-').map(Number);
    try {
      const [b, p] = await Promise.all([api.get('/bills/print', { params: { month: m, year: y, status } }), api.get('/business-profile')]);
      setList(b.data); setBiz(p.data);
    } catch { show({ t: 'error', m: 'Could not load bills' }); }
  };
  return (<div>{toast}
    <div className="no-print"><h2>Batch Print</h2>
      <div className="filters">
        <input type="month" value={month} onChange={e => setMonth(e.target.value)} />
        <select value={status} onChange={e => setStatus(e.target.value)}><option value="">All status</option><option value="PENDING">Pending</option><option value="RECEIVED">Received</option><option value="PARTIALLY_RECEIVED">Partially Received</option></select>
        <button onClick={load}>Load bills</button>
        {list && list.length > 0 && <button className="btn-grey" onClick={() => window.print()}>Print {list.length} bill(s), one per page</button>}
      </div>
      {list && list.length === 0 && <p>No bills match this month and status.</p>}
    </div>
    {list && list.map(b => <PrintableBill key={b.id} bill={b} biz={biz} />)}
  </div>);
}
