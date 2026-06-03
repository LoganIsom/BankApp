import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

export default function CreateCustomer() {
  const navigate = useNavigate()
  const [form,    setForm]    = useState({ name: '', email: '' })
  const [loading, setLoading] = useState(false)
  const [error,   setError]   = useState(null)

  const set = field => e => setForm(f => ({ ...f, [field]: e.target.value }))

  const handleSubmit = async e => {
    e.preventDefault()
    if (!form.name.trim() || !form.email.trim()) {
      setError('Name and email are required.'); return
    }
    setLoading(true); setError(null)
    try {
      const customer = await api.createCustomer(form)
      navigate(`/customers/${customer.id}`)
    } catch (err) { setError(err.message) }
    finally { setLoading(false) }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>New Customer</h2>
          <p>Create a new customer account</p>
        </div>
        <button className="btn btn-ghost" onClick={() => navigate('/customers')}>← Back</button>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}

      <div className="form-card">
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input
                className="form-input"
                placeholder="e.g. Jane Smith"
                value={form.name}
                onChange={set('name')}
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Email Address *</label>
              <input
                className="form-input"
                type="email"
                placeholder="e.g. jane.smith@email.com"
                value={form.email}
                onChange={set('email')}
                required
              />
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
                {loading ? 'Creating…' : 'Create Customer'}
              </button>
              <button type="button" className="btn btn-ghost" onClick={() => navigate('/customers')}>
                Cancel
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  )
}
