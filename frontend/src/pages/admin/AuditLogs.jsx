import { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import axiosInstance from '../../api/axiosInstance.js';

export default function AuditLogs() {
  const [logs, setLogs] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    axiosInstance.get('/api/admin/audit-logs')
      .then((response) => setLogs(response.data.data || []))
      .catch((err) => setError(err.response?.data?.message || 'Audit logs unavailable'));
  }, []);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>Audit logs</h1>
        </div>
        <a className="icon-text-button" href={`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/admin/audit-logs.csv`}>
          <Download size={18} aria-hidden="true" />
          CSV
        </a>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <div className="table-shell">
        <table>
          <thead>
            <tr><th>Actor</th><th>Action</th><th>Entity</th><th>When</th></tr>
          </thead>
          <tbody>
            {logs.length === 0 ? <tr><td colSpan="4">No audit logs yet</td></tr> : logs.map((log) => (
              <tr key={log.id}>
                <td>{log.actor}</td>
                <td>{log.action}</td>
                <td>{log.aggregateType} {log.aggregateId}</td>
                <td>{log.occurredAt}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
