import { createContext, useContext, useState } from 'react';
import { Navigate } from 'react-router-dom';
import api from '../api';
const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));
  const store = data => {
    localStorage.setItem('token', data.token);
    const u = { username: data.username, role: data.role };
    localStorage.setItem('user', JSON.stringify(u)); setUser(u);
  };
  const login = async (username, password) => store((await api.post('/auth/login', { username, password })).data);
  const googleLogin = async idToken => store((await api.post('/auth/google', { idToken })).data);
  const logout = () => { localStorage.clear(); setUser(null); };
  return <Ctx.Provider value={{ user, login, googleLogin, logout }}>{children}</Ctx.Provider>;
}
export function ProtectedRoute({ children, role }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (role && user.role !== role) return <Navigate to="/" replace />;
  return children;
}
