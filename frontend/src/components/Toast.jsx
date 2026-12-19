import { useEffect, useState } from 'react';
export function useToast() {
  const [m, setM] = useState(null);
  useEffect(() => { if (m) { const t = setTimeout(() => setM(null), m.long ? 9000 : 3500); return () => clearTimeout(t); } }, [m]);
  return [m && <div className={`toast ${m.t}`}>{m.m}</div>, setM];
}
