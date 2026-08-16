import { useEffect, useState } from 'react';
import axiosInstance from '../../api/axiosInstance.js';

export default function UserManagement() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    axiosInstance.get('/api/admin/users')
      .then((response) => setUsers(response.data.data || []))
      .catch((err) => setError(err.response?.data?.message || 'Users unavailable'));
  }, []);

  return (
    <section className="page-stack">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>User management</h1>
        </div>
      </header>
      {error ? <p className="error-banner">{error}</p> : null}
      <div className="table-shell">
        <table>
          <thead>
            <tr><th>Name</th><th>Email</th><th>Roles</th></tr>
          </thead>
          <tbody>
            {users.length === 0 ? <tr><td colSpan="3">No users found</td></tr> : users.map((user) => (
              <tr key={user.id}>
                <td>{user.fullName}</td>
                <td>{user.email}</td>
                <td>{user.roles?.join(', ')}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
