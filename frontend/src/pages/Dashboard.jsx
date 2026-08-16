import { useEffect, useState } from 'react';
import { AlertCircle, FileText, UserRoundCheck, UsersRound } from 'lucide-react';
import axiosInstance from '../api/axiosInstance.js';

const defaultStats = {
  users: 0,
  applications: 0,
  applicants: 0,
  auditLogs: 0,
  notifications: 0
};

export default function Dashboard() {
  const [stats, setStats] = useState(defaultStats);
  const [error, setError] = useState('');

  useEffect(() => {
    axiosInstance.get('/api/admin/stats')
      .then((response) => setStats(response.data.data))
      .catch((err) => setError(err.response?.data?.message || 'Dashboard stats unavailable'));
  }, []);

  const tiles = [
    { label: 'Users', value: stats.users, icon: UsersRound },
    { label: 'Applicants', value: stats.applicants, icon: UserRoundCheck },
    { label: 'Applications', value: stats.applications, icon: FileText },
    { label: 'Notifications', value: stats.notifications, icon: AlertCircle }
  ];

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>Dashboard</h1>
        </div>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <div className="stat-grid">
        {tiles.map((tile) => {
          const Icon = tile.icon;
          return (
            <article className="stat-card" key={tile.label}>
              <Icon size={22} aria-hidden="true" />
              <span>{tile.label}</span>
              <strong>{tile.value}</strong>
            </article>
          );
        })}
      </div>
    </section>
  );
}
