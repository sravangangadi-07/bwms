import '../bill.css';
export default function PrintableBill({ bill, biz }) {
  return (<div className="print-bill">
    <div className="bill-head"><h2>{biz.name || '(Set business name in Business Settings)'}</h2>
      <div>{biz.address}</div><div>{biz.gstin && `GSTIN: ${biz.gstin}`} {biz.phone && ` | Phone: ${biz.phone}`}</div></div>
    <h3>BILL</h3>
    <div className="bill-meta"><span>Bill No: <b>{bill.billNo}</b></span><span>Date: {bill.billDate}</span></div>
    <div>Hostel: <b>{bill.hostelName}</b></div><div>Tender No: {bill.tenderNo}</div>
    <table><thead><tr><th>#</th><th>Item</th><th>Quantity</th><th>Rate (₹)</th><th>Amount (₹)</th></tr></thead>
      <tbody>{bill.items.map((i, n) => <tr key={i.id}><td>{n + 1}</td><td>{i.productName}</td><td>{i.billedQuantity} {i.unit}</td><td>{i.rate}</td><td>{i.amount}</td></tr>)}</tbody></table>
    <div style={{ textAlign: 'right' }}><b>Total: ₹ {bill.totalAmount}</b></div>
    <div className="sign-row"><div>Received the above goods<br /><br /><br />Warden signature and stamp</div><div>For {biz.name}<br /><br /><br />Authorised signatory</div></div>
  </div>);
}
