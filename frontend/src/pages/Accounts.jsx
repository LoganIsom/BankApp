import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, fmt } from '../api'

export default function Accounts() {
  const [accounts, setAccounts] = useState([])
  const [customers, setCustomers] = useState({})
  const [loading,  setLoading]  = useState(true)
  const [error,    setError]    = useState(null)
  const navigate = useNavigate()

  useEffect(() => {
    Promise.all([api.getAccounts(), api.getCustomers()])
      .then(([accs, custs]) => {
        setAccounts(accs)
        // Build a map of customerId → customer name for the table
        const map = {}
        custs.forEach(c => { map[c.id] = c })
        setCustomers(map)
      })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const handleDelete = async (e, id, num) => {
    e.stopPropagation()
    if (!window.confirm(`Close account ${num}? This cannot be undone.`)) return
    try {
      await api.deleteAccount(id)
      setAccounts(prev => prev.filter(a => a.id !== id))
    } catch (err) { alert('Error: ' + err.message) }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Accounts</h2>
          <p>{accounts.length} account{accounts.length !== 1 ? 's' : ''} total</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-primary" onClick={() => navigate('/accounts/new')}>
            + New Account
          </button>
        </div>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}

      <div className="card">
        {loading ? (
          <div className="loading">⏳ Loading…</div>
        ) : accounts.length === 0 ? (
          <div className="empty">
            <div className="empty-icon">💳</div>
            <p>No accounts yet.</p>
            <button className="btn btn-primary mt-4" onClick={() => navigate('/accounts/new')}>
              Open first account
            </button>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Account #</th>
                  <th>Type</th>
                  <th>Balance</th>
                  <th>Customer</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {accounts.map(a => {
                  const owner = customers[a.customerId]
                  return (
                    <tr key={a.id}>
                      <td style={{ fontWeight: 600, fontFamily: 'monospace' }}>{a.accountNumber}</td>
                      <td>
                        <span className={`badge badge-${a.accountType?.toLowerCase()}`}>
                          {a.accountType}
                        </span>
                      </td>
                      <td className="amount amount-positive">{fmt(a.balance)}</td>
                      <td>
                        {owner ? (
                          <button className="btn btn-ghost btn-sm"
                            onClick={() => navigate(`/customers/${a.customerId}`)}>
                            {owner.name}
                          </button>
                        ) : (
                          <span className="text-muted">—</span>
                        )}
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                          <button className="btn btn-success btn-sm"
                            onClick={() => navigate(`/accounts/${a.id}/deposit`)}>Deposit</button>
                          <button className="btn btn-warning btn-sm"
                            onClick={() => navigate(`/accounts/${a.id}/withdraw`)}>Withdraw</button>
                          <button className="btn btn-ghost btn-sm"
                            onClick={() => navigate('/transfer')}>Transfer</button>
                          <button className="btn btn-danger btn-sm"
                            onClick={e => handleDelete(e, a.id, a.accountNumber)}>Close</button>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
