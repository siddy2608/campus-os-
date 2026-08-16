import { ShieldAlert } from 'lucide-react';

export default function AccessDenied() {
  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Security</p>
          <h1>Access denied</h1>
        </div>
      </header>
      <div className="detail-section empty-state">
        <ShieldAlert size={28} aria-hidden="true" />
        <p>Your account does not have permission to open this area.</p>
      </div>
    </section>
  );
}
