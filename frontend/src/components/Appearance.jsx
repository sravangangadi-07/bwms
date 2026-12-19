import { useEffect, useRef, useState } from 'react';
/** Appearance menu with Light and Dark options. Saves the choice in localStorage. */
export default function Appearance() {
  const [open, setOpen] = useState(false); const ref = useRef(null);
  const [theme, setTheme] = useState(() => document.documentElement.dataset.theme === 'dark' ? 'dark' : 'light');
  useEffect(() => {
    const away = e => { if (ref.current && !ref.current.contains(e.target)) setOpen(false); };
    const esc = e => { if (e.key === 'Escape') setOpen(false); };
    document.addEventListener('mousedown', away); document.addEventListener('keydown', esc);
    return () => { document.removeEventListener('mousedown', away); document.removeEventListener('keydown', esc); };
  }, []);
  const pick = t => { document.documentElement.dataset.theme = t; localStorage.setItem('theme', t); setTheme(t); setOpen(false); };
  return (
    <div className="appearance" ref={ref}>
      <button type="button" className="appearance-btn" aria-haspopup="menu" aria-expanded={open} onClick={() => setOpen(!open)}>Appearance &#9662;</button>
      {open && <div className="appearance-menu" role="menu">
        {[['light', '\u2600 Light'], ['dark', '\u263E Dark']].map(([t, label]) =>
          <button key={t} type="button" role="menuitemradio" aria-checked={theme === t} className={'am-item' + (theme === t ? ' sel' : '')} onClick={() => pick(t)}>{label}{theme === t && ' \u2713'}</button>)}
      </div>}
    </div>
  );
}
