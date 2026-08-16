import { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import axiosInstance from '../../api/axiosInstance.js';

export default function Reports() {
  const [report, setReport] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    axiosInstance.get('/api/reports/admissions')
      .then((response) => setReport(response.data.data))
      .catch((err) => setError(err.response?.data?.message || 'Reports unavailable'));
  }, []);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>Reports</h1>
        </div>
        <a className="icon-text-button" href={`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/reports/admissions?format=csv`}>
          <Download size={18} aria-hidden="true" />
          Admissions CSV
        </a>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <div className="stat-grid">
        <article className="stat-card">
          <span>Applications</span>
          <strong>{report?.applications ?? 0}</strong>
        </article>
      </div>
    </section>
  );
}
