import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider, ProtectedRoute } from './auth/AuthContext';
import Layout from './components/Layout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import BusinessSettings from './pages/BusinessSettings';
import { Categories, Hostels, Products } from './pages/Masters';
import Tenders from './pages/Tenders';
import Rates from './pages/Rates';
import Supplies from './pages/Supplies';
import Bills from './pages/Bills';
import BillView from './pages/BillView';
import BatchPrint from './pages/BatchPrint';
import Reports from './pages/Reports';
import Users from './pages/Users';
import ChangePassword from './pages/ChangePassword';
export default function App() {
  return (<AuthProvider><BrowserRouter><Routes>
    <Route path="/login" element={<Login />} />
    <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
      <Route path="/" element={<Dashboard />} />
      <Route path="/products" element={<Products />} />
      <Route path="/categories" element={<Categories />} />
      <Route path="/hostels" element={<Hostels />} />
      <Route path="/tenders" element={<Tenders />} />
      <Route path="/rates" element={<Rates />} />
      <Route path="/supplies" element={<Supplies />} />
      <Route path="/bills" element={<Bills />} />
      <Route path="/bills/:id" element={<BillView />} />
      <Route path="/receipts" element={<Bills pendingOnly />} />
      <Route path="/batch-print" element={<BatchPrint />} />
      <Route path="/reports" element={<Reports />} />
      <Route path="/account" element={<ChangePassword />} />
      <Route path="/users" element={<ProtectedRoute role="ADMIN"><Users /></ProtectedRoute>} />
      <Route path="/settings/business" element={<ProtectedRoute role="ADMIN"><BusinessSettings /></ProtectedRoute>} />
    </Route>
  </Routes></BrowserRouter></AuthProvider>);
}
