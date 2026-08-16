import { useEffect, useState } from 'react';
import { ArrowLeft } from 'lucide-react';
import { Link, useParams } from 'react-router-dom';
import axiosInstance from '../../api/axiosInstance.js';

export default function ApplicationDetail() {
  const { id } = useParams();
  const [application, setApplication] = useState(null);
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      axiosInstance.get(`/api/admissions/applications/${id}`),
      axiosInstance.get(`/api/admissions/applications/${id}/form`)
    ])
      .then(([applicationResponse, formResponse]) => {
        setApplication(applicationResponse.data.data);
        setForm(formResponse.data.data);
      })
      .catch((err) => setError(err.response?.data?.message || 'Application unavailable'));
  }, [id]);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admissions</p>
          <h1>Application {id}</h1>
        </div>
        <Link className="icon-text-button" to="/admissions">
          <ArrowLeft size={18} aria-hidden="true" />
          Back
        </Link>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      {!application ? (
        <p>Loading application</p>
      ) : (
        <div className="detail-grid">
          <section className="detail-section">
            <h2>Applicant</h2>
            <dl>
              <dt>Name</dt><dd>{application.applicantName}</dd>
              <dt>Email</dt><dd>{application.applicantEmail}</dd>
              <dt>Status</dt><dd>{application.status}</dd>
              <dt>Merit score</dt><dd>{application.meritScore}</dd>
            </dl>
          </section>
          <section className="detail-section">
            <h2>Program</h2>
            <dl>
              <dt>Code</dt><dd>{application.programCode}</dd>
              <dt>Name</dt><dd>{application.programName}</dd>
              <dt>Department</dt><dd>{application.departmentCode}</dd>
              <dt>Entrance exam</dt><dd>{application.entranceExam || 'Pending'}</dd>
            </dl>
          </section>
          <section className="detail-section wide">
            <h2>Dynamic form data</h2>
            <pre>{JSON.stringify(form?.formData || {}, null, 2)}</pre>
          </section>
        </div>
      )}
    </section>
  );
}
