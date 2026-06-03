import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { api, fmt } from '../api'

export default function CreateAccount() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [customers, setCustomers] = useState([])
  const [form, setForm] = useState({
    customerId:  searchParams.get('customerId') || '',
    accountType: 'SAVINGS',
    balance:     '',
  })
  const [loading, setLoading] = useState(false)
  const [error,   setError]   = useState(null)

  useEffect(() => {
    api.getCustomers().then(setCustomers).catch(e => setError(e.message))
  }, [])

  const set = field => e => setForm(f => ({ ...f, [field]: e.target.value }))

  const handleSubmit = async e => {
    e.preventDefault()
    if (!form.customerId) { setError('Please select a customer.'); return }
    const balance = parseFloat(form.balance)
    if (isNaN(balance) || balance <= 0) { setError('Initial deposit must be a positive number.'); return }

    setLoading(true); setError(null)
    try {
      const account = await api.createAccount({ ...form, balance })
      navigate(`/customers/${form.customerId}`)
    } catch (err) { setError(err.message) }
    finally { setLoading(false) }
  }

  const selectedCustomer = customers.find(c => c.id === form.customerId)

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>New Account</h2>
          <p>Open a new bank account</p>
        </div>
        <button className="btn btn-ghost" onClick={() => navigate('/accounts')}>← Back</button>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}

      <div className="form-card">
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            <div className="form-group">
              <label className="form-label">Customer *</label>
              <select className="form-select" value={form.customerId} onChange={set('customerId')} required>
                <option value="">— Select a customer —</option>
                {customers.map(c => (
                  <option key={c.id} value={c.id}>{c.name} ({c.email})</option>
                ))}
              </select>
              {selectedCustomer && (
                <div className="form-hint">
                  Current balance across all accounts: {fmt(selectedCustomer.accounts?.reduce((s,a)=>s+a.balance,0)||0)}
                </div>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Account Type *</label>
              <select className="form-select" value={form.accountType} onChange={set('accountType')}>
                <option value="SAVINGS">Savings</option>
                <option value="CHECKING">Checking</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Initial Deposit *</label>
              <input
                className="form-input"
                type="number"
                min="0.01"
                step="0.01"
                placeholder="e.g. 500.00"
                value={form.balance}
                onChange={set('balance')}
                required
              />
              <div className="form-hint">Minimum initial deposit: $0.01</div>
            </div>

            <div className="form-actions">
              <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
                {loading ? 'Creating…' : 'Open Account'}
              </button>
              <button type="button" className="btn btn-ghost" onClick={() => navigate('/accounts')}>
                Cancel
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  )
}
