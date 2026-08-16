import { useEffect, useState } from 'react';
import { Eye, Plus } from 'lucide-react';
import { Link } from 'react-router-dom';
import axiosInstance from '../../api/axiosInstance.js';
import { useAuth } from '../../auth/AuthContext.jsx';

export default function AdmissionsList() {
  const { user } = useAuth();
  const [applications, setApplications] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const canCreate = user?.roles?.includes('ADMIN') || user?.roles?.includes('FACULTY');

  useEffect(() => {
    axiosInstance.get('/api/admissions/applications')
      .then((response) => setApplications(response.data.data))
      .catch((err) => setError(err.response?.data?.message || 'Admissions unavailable'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admissions</p>
          <h1>Applications</h1>
        </div>
        {canCreate ? (
          <Link className="primary-button" to="/admissions/new">
            <Plus size={18} aria-hidden="true" />
            New application
          </Link>
        ) : null}
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <div className="table-shell">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Applicant</th>
              <th>Program</th>
              <th>Status</th>
              <th>Merit score</th>
              <th aria-label="Actions"></th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="6">Loading applications</td></tr>
            ) : applications.length === 0 ? (
              <tr><td colSpan="6">No applications yet</td></tr>
            ) : applications.map((application) => (
              <tr key={application.id}>
                <td>{application.id}</td>
                <td>{application.applicantName}</td>
                <td>{application.programCode}</td>
                <td><span className="status-pill">{application.status}</span></td>
                <td>{application.meritScore}</td>
                <td>
                  <Link className="icon-link" to={`/admissions/${application.id}`} title="View application">
                    <Eye size={18} aria-hidden="true" />
                    <span>View</span>
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
