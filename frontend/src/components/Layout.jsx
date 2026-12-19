import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import Appearance from './Appearance';
import '../layout.css';
const APP_NAME = 'BWMS'; // sidebar title: change this text to rename it

export default function Layout() {
  const { user, logout } = useAuth(); const loc = useLocation(); const [menuOpen, setMenuOpen] = useState(false);
  useEffect(() => { setMenuOpen(false); }, [loc.pathname]);
  useEffect(() => {
    const esc = e => { if (e.key === 'Escape') setMenuOpen(false); };
    window.addEventListener('keydown', esc); return () => window.removeEventListener('keydown', esc);
  }, []);
  // logout clears localStorage, so keep the chosen theme
  const doLogout = () => { const t = localStorage.getItem('theme'); logout(); if (t) localStorage.setItem('theme', t); };
  const links = [['/', 'Dashboard'], ['/products', 'Products'], ['/categories', 'Categories'], ['/hostels', 'Hostels'], ['/tenders', 'Tenders'], ['/rates', 'Rates'], ['/supplies', 'Supplies'], ['/bills', 'Bills'], ['/receipts', 'Receipts'], ['/batch-print', 'Batch Print'], ['/reports', 'Reports']];
  if (user.role === 'ADMIN') links.push(['/settings/business', 'Business Settings'], ['/users', 'Users']);
  links.push(['/account', 'Change Password']);
  return (
    <div className="shell">
      <nav className={'sidebar' + (menuOpen ? ' open' : '')}><h3>{APP_NAME}</h3>
        {links.map(([to, t]) => <NavLink key={to} to={to} end={to === '/'} onClick={() => setMenuOpen(false)} className={({ isActive }) => isActive ? 'active' : ''}>{t}</NavLink>)}
      </nav>
      {menuOpen && <div className="drawer-backdrop" onClick={() => setMenuOpen(false)} />}
      <div className="main">
        <div className="topbar">
          <button type="button" className="menu-btn" aria-label="Open menu" onClick={() => setMenuOpen(true)}>&#9776;</button>
          <div className="topbar-right">
            <Appearance />
            <span className="user-label">{user.username} ({user.role})</span>
            <button className="btn-sm" onClick={doLogout}>Logout</button>
          </div>
        </div>
        <div className="content"><Outlet /></div>
      </div>
    </div>
  );
}
