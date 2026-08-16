import { useEffect, useState } from 'react';
import { BedDouble, BriefcaseBusiness, ClipboardList, GraduationCap, ReceiptText } from 'lucide-react';
import axiosInstance from '../api/axiosInstance.js';

const moduleChecks = [
  { key: 'academics', label: 'Academics', icon: GraduationCap, endpoint: '/api/academics/programs' },
  { key: 'exams', label: 'Exams', icon: ClipboardList, endpoint: '/api/exams/status' },
  { key: 'fees', label: 'Fees', icon: ReceiptText, endpoint: '/api/fees/status' },
  { key: 'placements', label: 'Placements', icon: BriefcaseBusiness, endpoint: '/api/placements/status' },
  { key: 'hostel', label: 'Hostel', icon: BedDouble, endpoint: '/api/hostel/status' }
];

export default function Modules() {
  const [modules, setModules] = useState([]);

  useEffect(() => {
    Promise.all(moduleChecks.map((item) => (
      axiosInstance.get(item.endpoint)
        .then((response) => ({
          ...item,
          state: 'Online',
          detail: Array.isArray(response.data.data)
            ? `${response.data.data.length} academic programs configured`
            : response.data.data
        }))
        .catch((err) => ({
          ...item,
          state: 'Unavailable',
          detail: err.response?.data?.message || 'Module endpoint could not be reached'
        }))
    ))).then(setModules);
  }, []);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Operations</p>
          <h1>Modules</h1>
        </div>
      </header>
      <div className="module-grid">
        {(modules.length ? modules : moduleChecks).map((item) => {
          const Icon = item.icon;
          return (
            <article className="detail-section module-card" key={item.key}>
              <Icon size={22} aria-hidden="true" />
              <div>
                <h2>{item.label}</h2>
                <span className={item.state === 'Unavailable' ? 'status-pill danger' : 'status-pill'}>{item.state || 'Checking'}</span>
              </div>
              <p>{item.detail || 'Loading module status'}</p>
            </article>
          );
        })}
      </div>
    </section>
  );
}
