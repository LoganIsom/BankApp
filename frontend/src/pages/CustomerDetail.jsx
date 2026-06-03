import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { api, fmt } from '../api'

export default function CustomerDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [customer, setCustomer] = useState(null)
  const [editing,  setEditing]  = useState(false)
  const [form,     setForm]     = useState({ name: '', email: '' })
  const [loading,  setLoading]  = useState(true)
  const [saving,   setSaving]   = useState(false)
  const [error,    setError]    = useState(null)
  const [success,  setSuccess]  = useState(null)

  useEffect(() => {
    api.getCustomer(id)
      .then(c => { setCustomer(c); setForm({ name: c.name, email: c.email }) })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [id])

  const handleSave = async () => {
    setSaving(true); setError(null)
    try {
      const updated = await api.updateCustomer(id, form)
      setCustomer(updated); setEditing(false)
      setSuccess('Customer updated successfully.')
      setTimeout(() => setSuccess(null), 3000)
    } catch (e) { setError(e.message) }
    finally { setSaving(false) }
  }

  const handleDeleteAccount = async (accId, accNum) => {
    if (!window.confirm(`Close account ${accNum}?`)) return
    try {
      await api.deleteAccount(accId)
      const refreshed = await api.getCustomer(id)
      setCustomer(refreshed)
    } catch (e) { setError(e.message) }
  }

  if (loading) return <div className="loading">⏳ Loading customer…</div>
  if (error && !customer) return <div className="page"><div className="alert alert-error">⚠️ {error}</div></div>

  const total = customer.accounts?.reduce((s, a) => s + a.balance, 0) || 0

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>{customer.name}</h2>
          <p>{customer.email}</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-ghost" onClick={() => navigate('/customers')}>← Back</button>
          <button className="btn btn-outline" onClick={() => setEditing(!editing)}>
            {editing ? 'Cancel' : '✏️ Edit'}
          </button>
        </div>
      </div>

      {error   && <div className="alert alert-error">⚠️ {error}</div>}
      {success && <div className="alert alert-success">✓ {success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '340px 1fr', gap: 24, alignItems: 'start' }}>
        {/* Customer info */}
        <div>
          <div className="card">
            <div className="card-title">Customer Info</div>
            {editing ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
                <div className="form-group">
                  <label className="form-label">Full Name</label>
                  <input className="form-input" value={form.name}
                    onChange={e => setForm(f => ({ ...f, name: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label className="form-label">Email</label>
                  <input className="form-input" type="email" value={form.email}
                    onChange={e => setForm(f => ({ ...f, email: e.target.value }))} />
                </div>
                <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                  {saving ? 'Saving…' : 'Save Changes'}
                </button>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                <div>
                  <div className="text-muted">Full Name</div>
                  <div style={{ fontWeight: 600, marginTop: 2 }}>{customer.name}</div>
                </div>
                <div>
                  <div className="text-muted">Email</div>
                  <div style={{ fontWeight: 600, marginTop: 2 }}>{customer.email}</div>
                </div>
                <div>
                  <div className="text-muted">Customer ID</div>
                  <div style={{ fontFamily: 'monospace', fontSize: '0.75rem', marginTop: 2, color: '#64748b' }}>{customer.id}</div>
                </div>
                <hr className="divider" />
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <span className="text-muted">Total Balance</span>
                  <span className={`amount ${total > 0 ? 'amount-positive' : ''}`}>{fmt(total)}</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <span className="text-muted">Accounts</span>
                  <span style={{ fontWeight: 600 }}>{customer.accounts?.length ?? 0}</span>
                </div>
                {total > 10000 && (
                  <div className="alert alert-info" style={{ marginBottom: 0 }}>
                    ⭐ Premium customer
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Accounts */}
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
            <div className="card-title" style={{ marginBottom: 0 }}>Accounts ({customer.accounts?.length ?? 0})</div>
            <button className="btn btn-primary btn-sm"
              onClick={() => navigate(`/accounts/new?customerId=${id}`)}>
              + Add Account
            </button>
          </div>

          {!customer.accounts?.length ? (
            <div className="empty" style={{ padding: '30px 0' }}>
              <p>No accounts yet.</p>
              <button className="btn btn-outline btn-sm mt-4"
                onClick={() => navigate(`/accounts/new?customerId=${id}`)}>
                Open first account
              </button>
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Account #</th><th>Type</th><th>Balance</th><th>Actions</th></tr>
                </thead>
                <tbody>
                  {customer.accounts.map(a => (
                    <tr key={a.id}>
                      <td style={{ fontWeight: 600 }}>{a.accountNumber}</td>
                      <td>
                        <span className={`badge badge-${a.accountType?.toLowerCase()}`}>
                          {a.accountType}
                        </span>
                      </td>
                      <td className="amount amount-positive">{fmt(a.balance)}</td>
                      <td>
                        <div style={{ display: 'flex', gap: 6 }}>
                          <button className="btn btn-success btn-sm"
                            onClick={() => navigate(`/accounts/${a.id}/deposit`)}>Deposit</button>
                          <button className="btn btn-warning btn-sm"
                            onClick={() => navigate(`/accounts/${a.id}/withdraw`)}>Withdraw</button>
                          <button className="btn btn-danger btn-sm"
                            onClick={() => handleDeleteAccount(a.id, a.accountNumber)}>Close</button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
