import { BookOpenCheck, Boxes, ClipboardList, FileBarChart, GraduationCap, LayoutDashboard, LogOut, UsersRound } from 'lucide-react';
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import Login from './auth/Login.jsx';
import ProtectedRoute from './auth/ProtectedRoute.jsx';
import Register from './auth/Register.jsx';
import { useAuth } from './auth/AuthContext.jsx';
import Dashboard from './pages/Dashboard.jsx';
import AccessDenied from './pages/AccessDenied.jsx';
import Modules from './pages/Modules.jsx';
import AuditLogs from './pages/admin/AuditLogs.jsx';
import Reports from './pages/admin/Reports.jsx';
import UserManagement from './pages/admin/UserManagement.jsx';
import AdmissionsList from './pages/admissions/AdmissionsList.jsx';
import ApplicationDetail from './pages/admissions/ApplicationDetail.jsx';
import CreateApplication from './pages/admissions/CreateApplication.jsx';

function Shell({ children }) {
  const { user, logout } = useAuth();
  const location = useLocation();
  const roles = user?.roles || [];

  const links = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, show: true },
    { to: '/admissions', label: 'Admissions', icon: BookOpenCheck, show: roles.includes('ADMIN') || roles.includes('FACULTY') || roles.includes('STUDENT') },
    { to: '/modules', label: 'Modules', icon: Boxes, show: true },
    { to: '/admin/audit-logs', label: 'Audit logs', icon: ClipboardList, show: roles.includes('ADMIN') },
    { to: '/admin/reports', label: 'Reports', icon: FileBarChart, show: roles.includes('ADMIN') || roles.includes('FACULTY') },
    { to: '/admin/users', label: 'Users', icon: UsersRound, show: roles.includes('ADMIN') }
  ].filter((item) => item.show);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link to="/dashboard" className="brand">
          <GraduationCap size={24} aria-hidden="true" />
          <span>CampusOS</span>
        </Link>
        <nav className="nav-list" aria-label="Primary navigation">
          {links.map((item) => {
            const Icon = item.icon;
            const active = location.pathname === item.to || location.pathname.startsWith(`${item.to}/`);
            return (
              <Link key={item.to} to={item.to} className={active ? 'nav-link active' : 'nav-link'}>
                <Icon size={18} aria-hidden="true" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>
        <div className="sidebar-footer">
          <div>
            <strong>{user?.fullName}</strong>
            <span>{roles.join(', ')}</span>
          </div>
          <button className="icon-text-button" onClick={logout} type="button">
            <LogOut size={18} aria-hidden="true" />
            Logout
          </button>
        </div>
      </aside>
      <main className="content">{children}</main>
    </div>
  );
}

function ProtectedShell({ children }) {
  return (
    <ProtectedRoute>
      <Shell>{children}</Shell>
    </ProtectedRoute>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/dashboard" element={<ProtectedShell><Dashboard /></ProtectedShell>} />
      <Route path="/access-denied" element={<ProtectedShell><AccessDenied /></ProtectedShell>} />
      <Route path="/admissions" element={<ProtectedShell><AdmissionsList /></ProtectedShell>} />
      <Route path="/admissions/new" element={<ProtectedShell><CreateApplication /></ProtectedShell>} />
      <Route path="/admissions/:id" element={<ProtectedShell><ApplicationDetail /></ProtectedShell>} />
      <Route path="/modules" element={<ProtectedShell><Modules /></ProtectedShell>} />
      <Route path="/admin/audit-logs" element={<ProtectedShell><AuditLogs /></ProtectedShell>} />
      <Route path="/admin/reports" element={<ProtectedShell><Reports /></ProtectedShell>} />
      <Route path="/admin/users" element={<ProtectedShell><UserManagement /></ProtectedShell>} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
