import { useEffect, useMemo, useState } from 'react';
import { ArrowLeft, Send } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import axiosInstance from '../../api/axiosInstance.js';

const initialForm = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  dateOfBirth: '',
  programId: '',
  examName: 'Campus Entrance',
  score: '',
  rank: '',
  parentName: '',
  preferredHostel: false
};

export default function CreateApplication() {
  const navigate = useNavigate();
  const [form, setForm] = useState(initialForm);
  const [programs, setPrograms] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    axiosInstance.get('/api/admissions/programs')
      .then((response) => {
        const loadedPrograms = response.data.data || [];
        setPrograms(loadedPrograms);
        setForm((current) => ({
          ...current,
          programId: current.programId || loadedPrograms[0]?.id?.toString() || ''
        }));
      })
      .catch((err) => setError(err.response?.data?.message || 'Programs unavailable'));
  }, []);

  const selectedProgram = useMemo(
    () => programs.find((program) => program.id?.toString() === form.programId),
    [programs, form.programId]
  );

  function updateField(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      const response = await axiosInstance.post('/api/admissions/applications', {
        applicant: {
          firstName: form.firstName,
          lastName: form.lastName,
          email: form.email,
          phone: form.phone,
          dateOfBirth: form.dateOfBirth || null
        },
        programId: Number(form.programId),
        entranceScore: {
          examName: form.examName,
          score: Number(form.score),
          rank: form.rank ? Number(form.rank) : null
        },
        formData: {
          parentName: form.parentName,
          preferredHostel: form.preferredHostel
        }
      });
      navigate(`/admissions/${response.data.data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create application');
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admissions</p>
          <h1>New application</h1>
        </div>
        <Link className="icon-text-button" to="/admissions">
          <ArrowLeft size={18} aria-hidden="true" />
          Back
        </Link>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <form className="detail-section form-grid" onSubmit={handleSubmit}>
        <label>
          First name
          <input value={form.firstName} onChange={(event) => updateField('firstName', event.target.value)} required maxLength="80" />
        </label>
        <label>
          Last name
          <input value={form.lastName} onChange={(event) => updateField('lastName', event.target.value)} required maxLength="80" />
        </label>
        <label>
          Email
          <input value={form.email} onChange={(event) => updateField('email', event.target.value)} type="email" required maxLength="160" />
        </label>
        <label>
          Phone
          <input value={form.phone} onChange={(event) => updateField('phone', event.target.value)} maxLength="30" />
        </label>
        <label>
          Date of birth
          <input value={form.dateOfBirth} onChange={(event) => updateField('dateOfBirth', event.target.value)} type="date" />
        </label>
        <label>
          Program
          <select value={form.programId} onChange={(event) => updateField('programId', event.target.value)} required>
            {programs.map((program) => (
              <option value={program.id} key={program.id}>{program.code} - {program.name}</option>
            ))}
          </select>
        </label>
        <label>
          Entrance exam
          <input value={form.examName} onChange={(event) => updateField('examName', event.target.value)} required maxLength="80" />
        </label>
        <label>
          Score
          <input value={form.score} onChange={(event) => updateField('score', event.target.value)} type="number" min="0" step="0.01" required />
        </label>
        <label>
          Rank
          <input value={form.rank} onChange={(event) => updateField('rank', event.target.value)} type="number" min="1" />
        </label>
        <label>
          Parent name
          <input value={form.parentName} onChange={(event) => updateField('parentName', event.target.value)} />
        </label>
        <label className="checkbox-label">
          <input checked={form.preferredHostel} onChange={(event) => updateField('preferredHostel', event.target.checked)} type="checkbox" />
          Preferred hostel
        </label>
        <div className="form-summary">
          <strong>{selectedProgram?.name || 'Select a program'}</strong>
          <span>{selectedProgram ? `${selectedProgram.departmentName} · ${selectedProgram.durationSemesters} semesters` : 'Program details will appear here.'}</span>
        </div>
        <div className="form-actions">
          <button className="primary-button" type="submit" disabled={loading || !form.programId}>
            <Send size={18} aria-hidden="true" />
            {loading ? 'Submitting' : 'Submit application'}
          </button>
        </div>
      </form>
    </section>
  );
}
