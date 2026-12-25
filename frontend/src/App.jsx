import { useEffect, useState } from 'react';

const API = 'http://localhost:8080/api/applications';
const emptyForm = {
  company: '',
  role: '',
  appliedDate: new Date().toISOString().slice(0, 10),
  status: 'APPLIED',
  notes: ''
};

function App() {
  const [applications, setApplications] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');

  async function loadApplications() {
    try {
      const response = await fetch(API);
      if (!response.ok) throw new Error('Could not load applications.');
      setApplications(await response.json());
      setError('');
    } catch {
      setError('Cannot connect to the backend. Make sure Spring Boot is running on port 8080.');
    }
  }

  useEffect(() => { loadApplications(); }, []);

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    const url = editingId ? `${API}/${editingId}` : API;
    const method = editingId ? 'PUT' : 'POST';

    try {
      const response = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form)
      });
      if (!response.ok) throw new Error('Unable to save the application.');
      setForm(emptyForm);
      setEditingId(null);
      await loadApplications();
    } catch (err) {
      setError(err.message);
    }
  }

  function editApplication(application) {
    setEditingId(application.id);
    setForm({
      company: application.company,
      role: application.role,
      appliedDate: application.appliedDate,
      status: application.status,
      notes: application.notes || ''
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  async function deleteApplication(id) {
    if (!window.confirm('Delete this application?')) return;
    try {
      const response = await fetch(`${API}/${id}`, { method: 'DELETE' });
      if (!response.ok) throw new Error('Unable to delete the application.');
      await loadApplications();
    } catch (err) {
      setError(err.message);
    }
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(emptyForm);
  }

  const counts = {
    total: applications.length,
    applied: applications.filter(a => a.status === 'APPLIED').length,
    interview: applications.filter(a => a.status === 'INTERVIEW').length,
    offer: applications.filter(a => a.status === 'OFFER').length
  };

  return (
    <main className="container">
      <header className="header">
        <div>
          <p className="eyebrow">CAREER ORGANIZER</p>
          <h1>Job Application Tracker</h1>
          <p className="subtitle">Keep every opportunity organized in one place.</p>
        </div>
      </header>

      <section className="stats">
        <Stat label="Total applications" value={counts.total} />
        <Stat label="Applied" value={counts.applied} />
        <Stat label="Interviews" value={counts.interview} />
        <Stat label="Offers" value={counts.offer} />
      </section>

      <section className="panel">
        <h2>{editingId ? 'Edit application' : 'Add a new application'}</h2>
        <form onSubmit={handleSubmit} className="form">
          <label>Company name
            <input name="company" value={form.company} onChange={handleChange} required maxLength="150" placeholder="e.g. Google" />
          </label>
          <label>Job role
            <input name="role" value={form.role} onChange={handleChange} required maxLength="150" placeholder="e.g. Data Scientist Intern" />
          </label>
          <label>Applied date
            <input type="date" name="appliedDate" value={form.appliedDate} onChange={handleChange} required />
          </label>
          <label>Status
            <select name="status" value={form.status} onChange={handleChange}>
              <option value="APPLIED">Applied</option>
              <option value="INTERVIEW">Interview</option>
              <option value="REJECTED">Rejected</option>
              <option value="OFFER">Offer</option>
            </select>
          </label>
          <label className="full">Notes
            <textarea name="notes" value={form.notes} onChange={handleChange} rows="3" placeholder="Recruiter details, next steps, or reminders..." />
          </label>
          <div className="actions full">
            <button type="submit">{editingId ? 'Save changes' : 'Add application'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelEdit}>Cancel</button>}
          </div>
        </form>
      </section>

      {error && <p className="error">{error}</p>}

      <section className="panel">
        <div className="list-heading">
          <div><h2>Your applications</h2><p className="muted">A record of the opportunities you're pursuing.</p></div>
          <button className="secondary refresh" onClick={loadApplications}>Refresh</button>
        </div>
        {applications.length === 0 ? (
          <div className="empty">No applications yet. Add your first application above.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr>
                <th>Company / Role</th><th>Applied date</th><th>Status</th><th>Notes</th><th>Actions</th>
              </tr></thead>
              <tbody>
                {applications.map(application => (
                  <tr key={application.id}>
                    <td><strong>{application.company}</strong><span className="role">{application.role}</span></td>
                    <td>{application.appliedDate}</td>
                    <td><span className={`status ${application.status.toLowerCase()}`}>{application.status}</span></td>
                    <td className="notes">{application.notes || '—'}</td>
                    <td className="row-actions">
                      <button className="link-button" onClick={() => editApplication(application)}>Edit</button>
                      <button className="link-button danger" onClick={() => deleteApplication(application.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
      <footer>Job Application Tracker · Built with React, Spring Boot and MySQL</footer>
    </main>
  );
}

function Stat({ label, value }) {
  return <div className="stat"><span>{label}</span><strong>{value}</strong></div>;
}

export default App;
